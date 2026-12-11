# Central de Comando de Elevador

Simulador em Java de um elevador controlado por uma central de comando, com algoritmos de escalonamento (FCFS, SSTF e SCAN), botão de emergência e andares restritos por cartão. Projeto multi-pattern da disciplina de Padrões de Projeto de Software.

| | |
|---|---|
| **Curso** | Sistemas para Internet |
| **Disciplina** | Padrões de Projeto de Software |
| **Período** | 5º |
| **Professor** | Alex Sandro da Cunha Rêgo |
| **Equipe** | Melquisedeque Vital, Cauê Trajano e Mariana Ludmilla |

---

## Sumário

1. [Como executar](#como-executar)
2. [Como usar a simulação](#como-usar-a-simulação)
3. [Descrição da solução](#descrição-da-solução)
4. [Padrões de projeto utilizados](#padrões-de-projeto-utilizados)
5. [Classes](#classes)
6. [Como cada requisito foi resolvido](#como-cada-requisito-foi-resolvido)
7. [Diagrama de classes](#diagrama-de-classes)

---

## Como executar

### Pré-requisito

- **JDK 11 ou superior** (testado com o JDK 25). Para conferir: `java -version` e `javac -version`.
- Nenhuma biblioteca externa, Maven ou Gradle: só o JDK.

### Windows (PowerShell), na pasta raiz do projeto

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java Elevador).FullName
java "-Dstdout.encoding=UTF-8" -cp out Elevador.Main
```

Para usar a versão de texto (console) no lugar da janela:

```powershell
java "-Dstdout.encoding=UTF-8" -cp out Elevador.Main console
```

### Linux / macOS / Git Bash, na pasta raiz do projeto

```bash
javac -encoding UTF-8 -d out $(find Elevador -name "*.java")
java -Dstdout.encoding=UTF-8 -cp out Elevador.Main            # janela (Swing)
java -Dstdout.encoding=UTF-8 -cp out Elevador.Main console    # console
```

O primeiro comando compila tudo para a pasta `out/`; o segundo abre a **janela (Swing)**. Com o argumento `console`, a mesma central roda no terminal. Se a máquina não tiver tela gráfica, o console é usado automaticamente.

> **Acentos aparecendo errado no Windows?** Rode `chcp 65001` no terminal antes do `java`. A opção `-Dstdout.encoding=UTF-8` já resolve na maioria dos casos.

### Pelo VS Code

Abra a pasta do projeto, abra `Elevador/Main.java` e clique em **Run** acima do método `main` (requer a extensão *Extension Pack for Java*).

---

## Como usar a simulação

Há duas interfaces para a mesma central: a **janela (Swing)**, que abre por padrão, e o **console**, com o argumento `console`. As duas usam os mesmos comandos, o mesmo controlador de movimento e as mesmas simulações.

Ao iniciar, a central cria um prédio com **térreo + 9 andares (0 a 9)**, usando o algoritmo **SSTF** (na janela, dá para trocar pela lista **Algoritmo** a qualquer momento). O elevador começa parado no térreo, com a porta aberta. O painel é redesenhado no mesmo lugar a cada andar, com uma pausa entre os passos, para dar a impressão do elevador andando:

```
+-----------------+
| 5  3↑  7↓       |      <- lista de requisições (↑/↓ = chamada no pavimento)
+-----------------+
| subindo  [ 3 ]  |      <- status e andar atual
+-----------------+
porta: fechada | algoritmo: SSTF
alarmes: nenhum
```

### Janela (Swing)

| Área | O que tem |
|---|---|
| **Prédio** (à esquerda) | Um andar por linha, do 9 ao térreo. A cabine aparece no poço do andar em que está, mostrando se a porta está aberta ou fechada (azul; vermelha na emergência). Cada andar tem os botões **↑/↓** do pavimento: o térreo não tem ↓ e o último andar não tem ↑. Andares e botões com pedido pendente ficam em laranja, como um botão aceso. |
| **Quadro** (no alto) | O mesmo painel do enunciado do console: lista de pedidos, status e andar, porta, algoritmo e alarmes. |
| **Cabine** | Botões dos andares, **Abrir porta**, **Fechar porta**, **Emergência** e **Liberar (técnico)**. Na emergência, só o Liberar fica ativo. |
| **Central** | Escolha do **algoritmo** (FCFS, SSTF, SCAN) com o elevador funcionando, **Passar cartão** (usuário e senha) e a lista de **simulações** com o botão **Rodar simulação**. Durante uma simulação, os controles ficam desligados até ela acabar. |
| **Avisos** (embaixo) | Recusas (andar restrito, porta em movimento, botão inexistente...) e as mensagens das simulações, com a hora. |

### Menu (console)

O elevador anda sozinho, um andar a cada 1,2 s. **Dá para digitar a qualquer momento, inclusive com o elevador em movimento.**

```
 Cabine: digite o(s) andar(es), ex.: 5 8 2 (0 a 9)
 Pavimento: andar + s (subir) ou d (descer), ex.: 3s 7d
 A) Abrir porta    F) Fechar porta    E) Botão de emergência
 C) Passar cartão    T) Simulações    S) Sair
>
```

| Entrada | O que faz |
|---|---|
| **Números** | Botões da **cabine**: pede um ou mais andares de uma vez, separados por espaço (ex.: `5 8 2`). |
| **Número + s / d** | Botões **↑/↓ do pavimento**: chama o elevador de fora, ex.: `3s` (no 3, quer subir) e `7d` (no 7, quer descer). No painel aparecem como `3↑` e `7↓`. O térreo não tem botão de descer e o último andar não tem botão de subir. Dá para misturar com a cabine: `8 3s 1 7d`. |
| **A** | Abre a porta. Só funciona com o elevador parado; em movimento aparece o aviso `A porta só abre com o elevador parado`. |
| **F** | Fecha a porta. Ao sair para o próximo pedido, a porta também fecha sozinha. |
| **E** | Aperta o botão de emergência: o alarme e a lâmpada acendem e a trava de segurança prende o elevador no andar, com a porta aberta. Cada dispositivo avisa na tela o que fez (`Alarme sonoro tocando`, `Lâmpada de alerta acesa`, `Trava de segurança acionada: elevador parado no andar 3 com a porta aberta`). |
| **C** | Passa o cartão de acesso (usuário e senha). Libera **um** pedido para um andar restrito. |
| **T** | Abre a lista de [simulações prontas](#simulações-prontas-opção-t) e roda a escolhida. |
| **S** | Encerra a central. |

Com o elevador em emergência, o menu muda para `L) Liberar elevador (técnico)`. Ao liberar, o elevador retoma sozinho os pedidos que ficaram pendentes.

> Se a tela for redesenhada enquanto você digita, o texto digitado some da tela mas continua guardado: é só terminar e apertar Enter.

### Dados de configuração (definidos no `Main`)

| Item | Valor |
|---|---|
| Andares | 0 a 9 |
| Algoritmo | SSTF (trocável na janela) |
| Andar restrito | 9 (cobertura) |
| Usuário do cartão | `joao` / senha `1234` |

### Roteiro de demonstração

1. **Atendimento normal:** digite `5 2 7`. O elevador vai atendendo conforme o SSTF, sempre o mais próximo (sobe 2 → 5 → 7), e para com a porta aberta em cada um.
2. **SCAN indo ao extremo (janela):** escolha **SCAN** na lista **Algoritmo** e peça o `0`. O SCAN começa subindo, então segue até o extremo (9) e só depois inverte e desce até o térreo, como no exemplo do enunciado. Com o SSTF, ele desceria direto. No console, a simulação 3 da opção **T** mostra o mesmo.
3. **Pedido no caminho, com o elevador andando:** no térreo, digite `6` e, enquanto ele sobe (no andar 1), digite `3`. O 3 entra na lista na hora e o elevador para nele antes de seguir para o 6.
4. **Chamadas nos pavimentos:** com o elevador no 5, digite `8 3s 1 7d`. O painel mostra `8  3↑  1  7↓`, igual ao exemplo do enunciado. Digite também `0d 9s`: os dois são recusados, porque o térreo não tem botão de descer e o 9 não tem botão de subir.
5. **Pedido inválido:** digite `15 x`. Aparecem os avisos `Andar 15 não existe (0 a 9)` e `"x" não é um andar nem uma opção`.
6. **Andar restrito sem cartão:** digite `9`. Aparece `O andar 9 é restrito: passe o cartão primeiro`.
7. **Cartão errado:** `C`, usuário `joao`, senha `0000`. Aparece `Usuário ou senha inválidos`.
8. **Cartão certo:** `C`, `joao` / `1234`; depois digite `9`. O elevador sobe até a cobertura. Pedindo `9` de novo depois de sair de lá, o cartão é exigido outra vez (vale para um pedido).
9. **Emergência no meio da viagem:** digite `0` e, enquanto ele desce, `E`. O elevador trava no andar em que está, o painel mostra `EMERGÊNCIA` e os alarmes ativos (`Alarme, LampadaAlerta, TravaDeSeguranca`), e os avisos de cada alarme aparecem na tela; o menu só oferece liberar. `L` (técnico) desliga os alarmes (cada um avisa que desligou) e o elevador retoma sozinho a descida até o 0.

### Simulações prontas (opção T)

Para não depender de digitar tudo na hora, a opção **T** roda cenários já escritos em código (pacote `simulacao`). Cada simulação posiciona o elevador, faz os pedidos pelos mesmos comandos do menu e, no fim, mostra o trajeto percorrido e o total de andares, junto com o resultado esperado para comparar.

| # | Simulação | O que mostra | Trajeto esperado |
|---|---|---|---|
| 1 | FCFS: exemplo do enunciado | Pedidos 8, 3↑, 1, 7↓ (cabine e pavimentos); atende na ordem de chegada e passa pelo 7 sem parar | 5 → 8 → 3 → 1 → 7 (16 andares) |
| 2 | SSTF: exemplo do enunciado | Sempre o mais próximo; no empate (3 e 7), prefere subir | 5 → 7 → 8 → 3 → 1 (10 andares) |
| 3 | SCAN: exemplo do enunciado | Segue até o extremo do prédio e só então inverte | 5 → 7 → 8 → 9 → 3 → 1 (12 andares) |
| 4 | SCAN nos extremos | Já estando no topo (ou no térreo), inverte na hora | 9 → 4 → 1 → 0 e depois 0 → 3 → 8 |
| 5 | Casos limite | Pedido no próprio andar só abre a porta; botão repetido entra uma vez; andares 10 e -1 são recusados; `0↓` e `9↑` não existem | 4 (0 andares) e 4 → 7 |
| 6 | Pedido com o elevador andando | O mesmo pedido feito no meio da viagem, nos 3 algoritmos | FCFS: 0 → 6 → 3; SSTF e SCAN: 0 → 3 → 6 |
| 7 | Troca de algoritmo em execução | Começa em FCFS e troca para SSTF com pedidos pendentes | 5 → 8 → 7 → 3 → 1 (10 andares) |
| 8 | Emergência no meio da viagem | Trava com os 3 alarmes; pedido feito na trava entra na lista, mas o elevador não anda; retoma ao liberar | 0 → 5 → 7 |
| 9 | Controle de acesso | 9 sem cartão e senha errada são recusados; cartão certo libera um pedido; emergência não exige cartão | 0 → 9, 9 → 4, 4 → 2 |

> Na simulação 9, se alguém tiver passado o cartão pela opção `C` e não tiver usado, o primeiro pedido ao 9 será aceito, pois o proxy guarda o cartão até ele ser usado.

---

## Descrição da solução

Um clique de botão percorre o sistema sempre pelo mesmo caminho:

```
MenuSwing    ──> PainelComando ──> ComandoElevador ──> ProxyElevador ──> CentralElevador ──> ElevadorContexto
ou MenuConsole   (invoker)         (IrParaOAndar...)   (andar restrito?)  (única central)     (estado + iterador)
                                                                               │
                                                                               └──> notifica a tela e os alarmes
```

1. A tela (**MenuSwing**, num clique, ou **MenuConsole**, pelo que o usuário digita) cria um **comando** (`IrParaOAndar(5)`, `ChamarElevador(3, SUBIR)`, `AcionarAlarme`...), que é disparado pelo **PainelComando**.
2. O comando fala com a central através do **ProxyElevador**, que recusa pedidos a andares restritos sem cartão (lançando `RequisicaoNegadaException`). Porta e alarme passam direto.
3. A **CentralElevador** (única no sistema) guarda o pedido na lista do **ElevadorContexto**.
4. Um **controlador de movimento** (`ControladorDeMovimentoElevador`, uma thread em segundo plano, separada da tela para servir a qualquer interface) dá um passo da simulação a cada 1,2 s (`irParaProximoAndar()`), enquanto a tela continua recebendo cliques ou o que é digitado. As duas usam `synchronized (central)`, então apertar um botão e dar um passo nunca acontecem ao mesmo tempo. Quem decide o que acontece em cada passo é o **estado atual** do elevador:
   - **Parado**: pergunta ao **algoritmo de escalonamento** qual é o próximo andar, fecha a porta e passa para *Subindo* ou *Descendo*.
   - **Subindo / Descendo**: anda um andar e pergunta de novo ao algoritmo (`reavaliarDestino()`); se ele apontar um andar **no caminho**, o elevador para lá antes. Ao chegar ao destino, remove o pedido da lista, volta a *Parado* e abre a porta.
   - **Emergencia**: não se move até o técnico liberar.
5. Os algoritmos (**FCFS, SSTF, SCAN**) só **leem** a lista viva de pedidos; quem remove é o estado ao chegar. Assim, um pedido feito com o elevador andando entra na conta já no andar seguinte.
6. A cada mudança, a central monta um **PainelInfo** (uma "foto" só de leitura do elevador) e avisa os observadores da tela. No botão de emergência, avisa também os observadores de alarme: cada um reage (sirene, lâmpada, trava) e devolve uma frase dizendo o que fez (`getAvisoAcionado()`), que a central repassa à tela com `mostrarMensagem`. Assim nenhum alarme precisa conhecer a tela.

### Mapa de estados

```mermaid
stateDiagram-v2
    direction LR
    state "Em funcionamento" as Normal {
        [*] --> Parado
        Parado --> Subindo : pedido acima
        Parado --> Descendo : pedido abaixo
        Subindo --> Parado : chegou
        Descendo --> Parado : chegou
    }
    Normal --> Emergencia : botão de emergência
    Emergencia --> Normal : técnico libera
```

| Estado | O que faz a cada passo do controlador |
|---|---|
| **Parado** | Pergunta ao algoritmo o próximo andar. Se está acima ou abaixo, fecha a porta e vira *Subindo* ou *Descendo*; se é o próprio andar, só abre a porta; sem pedido, espera. |
| **Subindo / Descendo** | Anda um andar e reavalia o destino (para antes se houver pedido no caminho). Ao chegar, tira o pedido da lista, volta a *Parado* e abre a porta. |
| **Emergencia** | Nada: o elevador não anda, a porta fica aberta e os pedidos continuam guardados. |

A entrada e a saída da **Emergencia** não dependem do passo: acontecem na hora em que o botão é apertado (a `TravaDeSeguranca` trava o elevador, de qualquer estado) e quando o técnico libera (o elevador volta a *Parado* e retoma os pedidos).

No Swing, os cliques não mexem na central direto da thread da janela: vão para uma fila de ações (uma thread própria), e a janela só é redesenhada pela thread do Swing (`SwingUtilities.invokeLater`). Assim a janela nunca congela, nem durante uma simulação.

A única classe que escreve no console é a `MenuConsole`. O resto do sistema comunica mensagens lançando exceções (que o menu transforma em avisos) ou notificando a tela pelo `PainelInfo`.

---

## Padrões de projeto utilizados

São **6 padrões**. Uma explicação mais detalhada, com trechos de código, está no artefato da equipe *Padrões do elevador*.

| Padrão | Onde | Para quê |
|---|---|---|
| **Command** | `comandos/`: `ComandoElevador` (abstrato), `IrParaOAndar`, `ChamarElevador`, `AbrirPorta`, `FecharPorta`, `AcionarAlarme`, `DesativarAlarme`; invoker `PainelComando` | Cada botão é um objeto com `executar()`. O painel aperta qualquer botão sem saber o que ele faz; um botão novo é só uma classe nova. |
| **Proxy** | `proxy/ProxyElevador` (implementa `ElevadorInterface`, como a central) | Controle de acesso: andares restritos só com cartão. Os comandos recebem o proxy e não percebem a diferença. É o padrão do **requisito novo**. |
| **Singleton** | `CentralElevador` (`iniciar` / `getInstance`) e `ProxyElevador` (`getInstance`) | Garante uma única central e um único proxy para comandos, menu e trava de segurança. |
| **State** | `estados/`: `ElevadorContexto`, `EstadoElevador`, `Parado`, `Subindo`, `Descendo`, `Emergencia` | O "próximo passo" do elevador muda conforme o estado, sem cadeias de `if`. As regras da porta ficam no estado certo. |
| **Iterator / Strategy** | `iteradores/`: `SchedulingIterator` (`temProx` / `prox`), `AlgoritmoEscalonamento` (abstrato), `FCFS`, `SSTF`, `SCAN` | Cada algoritmo percorre a lista de pedidos numa ordem diferente e pode ser trocado com `central.setAlgoritmo(...)` sem alterar a central. |
| **Observer** | `UI/UIObserver` (tela) e `alarmes/SistemaDeAlarme` (`Alarme`, `LampadaAlerta`, `TravaDeSeguranca`); sujeito: `CentralElevador` | A central avisa a tela a cada mudança e avisa os alarmes no botão de emergência, conhecendo só as interfaces. Cada alarme devolve uma frase dizendo o que fez e a central a repassa à tela. |

---

## Classes

### Pacote `Elevador`

| Classe | Papel |
|---|---|
| `Main` | Monta o cenário: inicia a central, escolhe o algoritmo, registra alarmes, cadastra o cartão e o andar restrito, cria o controlador de movimento e inicia o menu. |
| `Sentido` | Enum `SUBIR` / `DESCER` dos botões ↑/↓ dos pavimentos, com o símbolo mostrado no painel. |
| `ElevadorInterface` | Interface comum da central e do proxy: `adicionarRequisicao`, `chamarElevador`, `abrirPorta`, `fecharPorta`, `notificarAlarme`, `desativarAlarme`. |
| `ControladorDeMovimentoElevador` | Thread em segundo plano que faz o elevador andar: enquanto houver pedido, dá um passo e espera (1,2 s, definido no `Main`). Fica fora da tela, então o console e uma futura tela Swing usam o mesmo controlador. |
| `CentralElevador` | Singleton. Dá os passos da simulação, troca o algoritmo e notifica tela e alarmes. |

### `comandos` (Command)

| Classe | Papel |
|---|---|
| `ComandoElevador` | Classe abstrata: guarda a referência ao proxy e declara `executar()`. |
| `IrParaOAndar`, `ChamarElevador`, `AbrirPorta`, `FecharPorta`, `AcionarAlarme`, `DesativarAlarme` | Comandos concretos, cada um chama um método da central. `IrParaOAndar` é o botão da cabine; `ChamarElevador` é o botão ↑/↓ do pavimento. |
| `PainelComando` | Invoker: `setComando` e `apertarBotao`. |

### `proxy` (Proxy)

| Classe | Papel |
|---|---|
| `ProxyElevador` | Verifica andares restritos e o cartão antes de repassar o pedido da cabine à central. Chamadas ↑/↓ no pavimento passam direto (quem está na cobertura precisa poder descer). |
| `RequisicaoNegadaException` | Exceção com o motivo da recusa, que a tela mostra ao usuário. |

### `estados` (State)

| Classe | Papel |
|---|---|
| `ElevadorContexto` | Dados do elevador (andar atual, destino, porta, pedidos e o sentido das chamadas nos pavimentos) e o estado e algoritmo atuais. Valida andares e reavalia o destino a cada andar (`reavaliarDestino`). |
| `EstadoElevador` | Interface com `irParaProximoAndar(contexto)`. |
| `Parado`, `Subindo`, `Descendo`, `Emergencia` | Estados concretos. |

### `iteradores` (Iterator / Strategy)

| Classe | Papel |
|---|---|
| `SchedulingIterator` | Interface com `temProx()` e `prox()`. |
| `AlgoritmoEscalonamento` | Base abstrata: guarda o contexto e implementa `temProx()`. |
| `FCFS` | Primeiro pedido que chegou. |
| `SSTF` | Pedido mais próximo; no empate, prefere subir. |
| `SCAN` | Segue no sentido atual até o extremo do prédio e então inverte. |

### `alarmes` (Observer)

| Classe | Papel |
|---|---|
| `SistemaDeAlarme` | Interface dos observadores: `acionarAlarme`, `desativarAlarme`, `isAtivo` e os avisos `getAvisoAcionado` / `getAvisoDesativado`, que a central mostra na tela. |
| `Alarme`, `LampadaAlerta` | Ligam e desligam um indicador. |
| `TravaDeSeguranca` | Trava o elevador (estado `Emergencia`) e o libera. |

### `UI` (Observer)

| Classe | Papel |
|---|---|
| `UIObserver` | Interface da tela: `atualizaInterface(PainelInfo)` e `mostrarMensagem`. |
| `Menu` | Interface que estende `UIObserver` e acrescenta `iniciar()`. As duas telas implementam `Menu`; o `Main` escolhe qual usar. |
| `MenuSwing` | Janela gráfica: prédio com a cabine e os botões ↑/↓, quadro do painel, botões da cabine, escolha do algoritmo, cartão, simulações e avisos. Cada botão é um comando. Os cliques vão para uma fila de ações fora da thread do Swing. |
| `MenuConsole` | Interface de texto: lê os comandos, desenha o painel e mostra os avisos. Liga o `ControladorDeMovimentoElevador` ao iniciar e o desliga ao sair. É a única classe que imprime. |
| `PainelInfo` | "Foto" imutável do elevador entregue à tela (andar, status, pedidos, porta, alarmes e algoritmo). |
| `QuadroDoPainel` | Monta o texto do painel no formato do enunciado. O console e o Swing mostram o mesmo quadro. |

### `simulacao` (simulações prontas)

| Classe | Papel |
|---|---|
| `Simulacao` | Classe abstrata. `executar()` (final) define a sequência de toda simulação e chama `roteiro()`. Oferece ações prontas para os roteiros: `irPara`, `algoritmo`, `pedir`, `andar`, `rodar`, `emergencia`, `liberar`, `passarCartao`, e registra o trajeto percorrido. |
| `Simulacoes` | Lista das simulações oferecidas pelas duas telas. |
| `FcfsEnunciado`, `SstfEnunciado`, `ScanEnunciado` | Exemplos do enunciado para cada algoritmo. |
| `ScanNosExtremos`, `CasosLimite`, `PedidoNoCaminho`, `TrocaDeAlgoritmo` | Comportamento do escalonamento em situações especiais. |
| `EmergenciaNoCaminho`, `ControleDeAcesso` | Botão de emergência e andares restritos (proxy). |

---

## Como cada requisito foi resolvido

### Requisitos funcionais

| Requisito | Situação | Como foi resolvido |
|---|---|---|
| Um único elevador, número de andares parametrizável e fixo | ✅ | `CentralElevador.iniciar(ultimoAndar)` é um Singleton: criado uma vez e não muda depois. |
| Começa parado no térreo | ✅ | `ElevadorContexto` começa no andar 0, estado `Parado`, porta aberta. |
| Painel da cabine com vários andares | ✅ | O prompt aceita vários andares de uma vez (`5 8 2`), inclusive com o elevador andando; cada um vira um comando `IrParaOAndar`. |
| Botões de abrir e fechar porta | ✅ | Opções **A** e **F** do menu, que disparam os comandos `AbrirPorta` e `FecharPorta`. A porta só abre com o elevador parado; em movimento, o pedido é recusado com um aviso. A abertura e o fechamento automáticos continuam nos estados. |
| Parado: aguardando e com a porta aberta | ✅ | Estado `Parado`; quando não há pedidos, não faz nada. |
| Sobe ou desce conforme o andar e o pedido da vez | ✅ | `Parado` compara o próximo andar com o atual e passa para `Subindo` ou `Descendo`. |
| Porta fecha ao iniciar o percurso e abre ao chegar | ✅ | `Parado` fecha a porta ao trocar de estado; `Subindo`/`Descendo` abrem ao chegar ao destino. |
| Painel com status, andar e lista de requisições | ✅ | `QuadroDoPainel` monta o quadro no formato do enunciado a partir do `PainelInfo`; o console e a janela o mostram a cada passo. A janela também desenha o prédio com a cabine. |
| Botões de subir/descer nos andares | ✅ | Comando `ChamarElevador(andar, Sentido)`, digitado como `3s` / `7d`. O andar entra na mesma lista de pedidos e o sentido fica anotado no `ElevadorContexto`, para o painel mostrar `3↑` / `7↓` como no enunciado. Ao chegar no andar, cabine e chamadas daquele andar são atendidas juntas. Botões que não existem (`0↓`, último andar `↑`) são recusados. Como nos exemplos do enunciado, os algoritmos usam só o andar, e não o sentido. |
| SCAN como protocolo principal | ✅ | O `SCAN` está implementado e reproduz o exemplo do enunciado: 5 → 7 → 8 → 9 → 3 → 1 (12 andares). O `Main` inicia com `new SSTF()`, que o enunciado também permite, e o SCAN pode ser escolhido na lista **Algoritmo** da janela. |
| Algoritmos FCFS, SSTF e SCAN selecionáveis sem mudar a central | ✅ | `central.setAlgoritmo(new FCFS() / new SSTF() / new SCAN())`. Em tempo de execução, pela lista **Algoritmo** da janela, sem reiniciar e sem alterar a central. FCFS: 5 → 8 → 3 → 1 → 7 (16 andares). SSTF: 5 → 7 → 8 → 3 → 1 (10 andares). |
| Ao terminar, fica parado no andar onde está | ✅ | Com a lista vazia, `Parado` não se move. |
| **Requisito novo** com padrão ainda não usado | ✅ | **Andares restritos com cartão de acesso** (ex.: cobertura), resolvido com **Proxy**. Além disso, o **botão de emergência** com alarme, lâmpada e trava, resolvido com **Observer** + **State**. |

**Pedidos com o elevador em movimento:** a cada andar o elevador reavalia o destino. No SSTF e no SCAN, um andar pedido no caminho é atendido na passagem; no FCFS, não, porque o primeiro da fila continua sendo o destino (é o comportamento esperado do FCFS). O elevador nunca inverte o sentido no meio do percurso, e o SCAN só inverte ao chegar ao extremo do prédio.

### Requisitos não funcionais

| Requisito | Como foi atendido |
|---|---|
| SOLID | Cada classe tem uma responsabilidade (tela, comandos, acesso, estados, algoritmos). Novos comandos, estados, algoritmos, alarmes ou telas entram como classes novas, sem alterar as existentes (aberto/fechado). Comandos dependem de `ElevadorInterface`, a central de `UIObserver` e `SistemaDeAlarme`, o contexto de `SchedulingIterator`, sempre abstrações. |
| Encapsulamento | Atributos privados; a lista de pedidos sai como lista não modificável; a tela recebe um `PainelInfo` imutável e não acessa a central diretamente para desenhar. |
| Exceções | `RequisicaoNegadaException` (andar restrito, senha errada); `IllegalArgumentException` (andar fora do prédio, botão ↑/↓ que não existe); `IllegalStateException` (central não iniciada ou iniciada duas vezes, movimento além dos limites). O menu captura e mostra a mensagem, sem derrubar o programa. |
| Reuso | Classes base abstratas `ComandoElevador`, `AlgoritmoEscalonamento` e `Simulacao` concentram o código comum. |
| Baixo acoplamento | A central não conhece o console nem os alarmes concretos; os algoritmos não conhecem os estados. |
| Mínimo de 5 padrões | 6 padrões (ver tabela acima). |
| Sem `System.out.println` nos métodos do modelo | Só a `MenuConsole` imprime. As demais classes lançam exceções ou notificam a tela. |
| Cenário fácil de entender | Painel redesenhado no lugar, com pausa entre os andares, e avisos claros para cada recusa. |

### Requisitos de execução

| Requisito | Situação |
|---|---|
| E2: fácil de executar em outra máquina | ✅ Só precisa do JDK; dois comandos (ver [Como executar](#como-executar)). |
| E3: cenário de simulação organizado | ✅ 9 [simulações prontas](#simulações-prontas-opção-t) na lista da janela ou na opção **T** do console, além do [roteiro de demonstração](#roteiro-de-demonstração) manual. |

---

## Diagrama de classes

O diagrama de classes, indicando os padrões em cada pacote, está em [`docs/diagrama_elevador.svg`](docs/diagrama_elevador.svg).

---

## Estrutura de pastas

```
Elevador/
├── Main.java
├── CentralElevador.java
├── ElevadorInterface.java
├── ControladorDeMovimentoElevador.java
├── Sentido.java
├── comandos/     Command
├── proxy/        Proxy
├── estados/      State
├── iteradores/   Iterator / Strategy
├── alarmes/      Observer (alarmes)
├── UI/           Observer (tela)
└── simulacao/    simulações prontas (opção T / lista da janela)
docs/
└── diagrama_elevador.svg
```
