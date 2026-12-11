package Elevador.UI;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import Elevador.CentralElevador;
import Elevador.Sentido;
import Elevador.comandos.AbrirPorta;
import Elevador.comandos.AcionarAlarme;
import Elevador.comandos.ChamarElevador;
import Elevador.comandos.ComandoElevador;
import Elevador.comandos.DesativarAlarme;
import Elevador.comandos.FecharPorta;
import Elevador.comandos.IrParaOAndar;
import Elevador.comandos.PainelComando;
import Elevador.proxy.ProxyElevador;
import Elevador.simulacao.CasosLimite;
import Elevador.simulacao.ControleDeAcesso;
import Elevador.simulacao.EmergenciaNoCaminho;
import Elevador.simulacao.FcfsEnunciado;
import Elevador.simulacao.PedidoNoCaminho;
import Elevador.simulacao.ScanEnunciado;
import Elevador.simulacao.ScanNosExtremos;
import Elevador.simulacao.Simulacao;
import Elevador.simulacao.SstfEnunciado;
import Elevador.simulacao.TrocaDeAlgoritmo;

// interface de texto: é a ÚNICA classe que imprime no console
// precisa ser criada depois de CentralElevador.iniciar(...)
//
// duas "linhas de execução" (threads) trabalham ao mesmo tempo:
//   - o MOTOR anda um andar a cada PAUSA_ENTRE_PASSOS_MS
//   - a principal lê o teclado, então dá pra pedir andar com o elevador andando
// as duas mexem na mesma central, por isso tudo que mexe nela fica dentro de synchronized (central)
public class MenuConsole implements Menu {

    private static final int PAUSA_ENTRE_PASSOS_MS = 1200;
    private static final int MAXIMO_DE_AVISOS = 8;

    private final CentralElevador central = CentralElevador.getInstance();
    private final ProxyElevador proxy = ProxyElevador.getInstance();
    private final PainelComando painel = new PainelComando();
    private final Scanner entrada = new Scanner(System.in);

    // simulações da opção T: pra criar uma nova, basta uma classe que estende Simulacao e entrar aqui
    private final List<Simulacao> simulacoes = List.of(
            new FcfsEnunciado(),
            new SstfEnunciado(),
            new ScanEnunciado(),
            new ScanNosExtremos(),
            new CasosLimite(),
            new PedidoNoCaminho(),
            new TrocaDeAlgoritmo(),
            new EmergenciaNoCaminho(),
            new ControleDeAcesso());

    private PainelInfo ultimoPainel;                       // a tela é sempre redesenhada a partir dele
    private final List<String> avisos = new ArrayList<>(); // ficam na tela até o usuário digitar de novo
    private String perguntaAtual = "";                     // reimpressa a cada redesenho

    // ---------- como mostrar ----------

    @Override
    public synchronized void atualizaInterface(PainelInfo info) {
        ultimoPainel = info;
        desenharTela();
    }

    @Override
    public synchronized void mostrarMensagem(String mensagem) {
        avisos.add(mensagem);
        desenharTela();
    }

    // limpa e desenha tudo no mesmo lugar: painel, avisos, opções e a pergunta
    private synchronized void desenharTela() {
        limparTela();
        if (ultimoPainel != null) {
            System.out.println(desenharPainel(ultimoPainel));
        }
        // só os últimos avisos, pra simulação longa não empurrar o painel pra fora da tela
        for (String aviso : avisos.subList(Math.max(0, avisos.size() - MAXIMO_DE_AVISOS), avisos.size())) {
            System.out.println("  [!] " + aviso);
        }
        System.out.println();
        if (emEmergencia()) {
            System.out.println(" Elevador travado em emergência.");
            System.out.println(" L) Liberar elevador (técnico)    S) Sair");
        } else {
            System.out.println(" Cabine: digite o(s) andar(es), ex.: 5 8 2 (0 a " + central.getUltimoAndar() + ")");
            System.out.println(" Pavimento: andar + s (subir) ou d (descer), ex.: 3s 7d");
            System.out.println(" A) Abrir porta    F) Fechar porta    E) Botão de emergência");
            System.out.println(" C) Passar cartão    T) Simulações    S) Sair");
        }
        System.out.print(perguntaAtual);
        System.out.flush();
    }

    // ---------- como rodar ----------

    @Override
    public void iniciar() {
        central.notificarUI(); // mostra o painel inicial
        ligarMotor();

        while (true) {
            String linha = lerLinha("> ");
            if (linha == null || linha.equalsIgnoreCase("s")) {
                break; // S ou fim da entrada: sai
            }
            if (linha.isEmpty()) {
                continue;
            }
            if (emEmergencia()) {
                escolherNaEmergencia(linha);
            } else {
                escolherNormal(linha);
            }
        }
        System.out.println("Central encerrada.");
    }

    // o motor fica rodando em segundo plano: se tem pedido, anda um passo; depois espera
    // daemon = termina sozinho quando o programa principal acaba
    private void ligarMotor() {
        Thread motor = new Thread(() -> {
            while (true) {
                synchronized (central) {
                    if (central.temPedidoParaAtender()) {
                        central.irParaProximoAndar();
                    }
                }
                esperar(); // fora do synchronized: enquanto o motor espera, o teclado pode apertar botões
            }
        });
        motor.setDaemon(true);
        motor.start();
    }

    private void escolherNormal(String linha) {
        switch (linha.toLowerCase()) {
            case "a": apertar(new AbrirPorta()); break;
            case "f": apertar(new FecharPorta()); break;
            case "e": apertar(new AcionarAlarme()); break;
            case "c": passarCartao(); break;
            case "t": escolherSimulacao(); break;
            default: pedirAndares(linha);
        }
    }

    // o motor retoma sozinho os pedidos pendentes depois de liberar
    private void escolherNaEmergencia(String linha) {
        if (linha.equalsIgnoreCase("l")) {
            apertar(new DesativarAlarme());
        } else {
            mostrarMensagem("Opção inválida: " + linha);
        }
    }

    // aceita vários botões de uma vez, misturando cabine e pavimentos: "5 8 3s 7d"
    private void pedirAndares(String linha) {
        for (String parte : linha.split("\\s+")) {
            try {
                apertar(criarBotao(parte));
            } catch (NumberFormatException e) {
                mostrarMensagem("\"" + parte + "\" não é um andar nem uma opção");
            }
        }
    }

    // "5" = botão 5 da cabine; "3s" / "7d" = botão de subir no 3 / de descer no 7
    private ComandoElevador criarBotao(String parte) {
        String texto = parte.toLowerCase();
        if (texto.endsWith("s")) {
            return new ChamarElevador(Integer.parseInt(semUltimaLetra(texto)), Sentido.SUBIR);
        }
        if (texto.endsWith("d")) {
            return new ChamarElevador(Integer.parseInt(semUltimaLetra(texto)), Sentido.DESCER);
        }
        return new IrParaOAndar(Integer.parseInt(texto));
    }

    private String semUltimaLetra(String texto) {
        return texto.substring(0, texto.length() - 1);
    }

    // leitor de cartão: libera UM pedido a andar restrito
    private void passarCartao() {
        String usuario = lerLinha("Usuário: ");
        String senha = lerLinha("Senha: ");
        try {
            synchronized (central) {
                proxy.autenticar(usuario, senha);
            }
            mostrarMensagem("Cartão aceito: escolha o andar restrito");
        } catch (RuntimeException e) {
            mostrarMensagem(e.getMessage());
        }
    }

    // lista as simulações e roda a escolhida
    private void escolherSimulacao() {
        String lista = "\n Simulações:\n";
        for (int i = 0; i < simulacoes.size(); i++) {
            lista += "  " + (i + 1) + ") " + simulacoes.get(i).getTitulo() + "\n";
        }
        String escolha = lerLinha(lista + " Número da simulação (Enter volta): ");
        if (escolha == null || escolha.isEmpty()) {
            return;
        }

        try {
            Simulacao simulacao = simulacoes.get(Integer.parseInt(escolha) - 1);
            // o roteiro dita os passos: segura a central pra o motor não andar junto
            synchronized (central) {
                simulacao.executar(this, PAUSA_ENTRE_PASSOS_MS);
            }
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            mostrarMensagem("Simulação inválida: " + escolha);
        }
    }

    // todo botão passa por aqui
    // se o pedido for recusado (andar que não existe, andar restrito...), o motivo vira aviso na tela
    private void apertar(ComandoElevador comando) {
        try {
            synchronized (central) {
                painel.setComando(comando);
                painel.apertarBotao();
            }
        } catch (RuntimeException e) {
            mostrarMensagem(e.getMessage());
        }
    }

    private boolean emEmergencia() {
        return central.getStatus().equals("Emergencia");
    }

    // mostra a pergunta e espera o usuário digitar
    // a espera fica FORA do synchronized, senão o motor não conseguiria redesenhar a tela
    private String lerLinha(String pergunta) {
        synchronized (this) {
            perguntaAtual = pergunta;
            desenharTela();
        }
        String linha = entrada.hasNextLine() ? entrada.nextLine().trim() : null;
        synchronized (this) {
            avisos.clear(); // cada nova entrada é uma nova ação: os avisos antigos somem
            perguntaAtual = "";
        }
        return linha;
    }

    // ---------- tela ----------

    private void limparTela() {
        try {
            if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J"); // código ANSI: cursor no topo e limpa a tela
                System.out.flush();
            }
        } catch (Exception e) {
            System.out.println(); // não conseguiu limpar: só pula uma linha
        }
    }

    private void esperar() {
        try {
            Thread.sleep(PAUSA_ENTRE_PASSOS_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // formato do enunciado:
    //   +-----------------+
    //   | 5  8  6  2      |
    //   +-----------------+
    //   |  subindo  [ 3 ] |
    //   +-----------------+
    //   porta: fechada | alarmes: nenhum
    private String desenharPainel(PainelInfo info) {
        String lista = "";
        for (String requisicao : info.getRequisicoes()) {
            lista += requisicao + "  ";
        }
        lista = " " + lista.trim();
        String status = " " + textoDoStatus(info.getStatus()) + "  [ " + info.getAndarAtual() + " ]";

        int largura = Math.max(17, Math.max(lista.length(), status.length()) + 2);
        String borda = "+" + "-".repeat(largura) + "+";

        return borda + "\n"
             + linhaDaCaixa(lista, largura) + "\n"
             + borda + "\n"
             + linhaDaCaixa(status, largura) + "\n"
             + borda + "\n"
             + "porta: " + (info.isPortaAberta() ? "aberta" : "fechada")
             + " | alarmes: " + (info.emAlarme() ? String.join(", ", info.getAlarmesAtivos()) : "nenhum");
    }

    private String textoDoStatus(String status) {
        switch (status) {
            case "Subindo": return "subindo";
            case "Descendo": return "descendo";
            case "Emergencia": return "EMERGÊNCIA";
            default: return "Atual"; // parado: o enunciado mostra "Atual [ 5 ]"
        }
    }

    private String linhaDaCaixa(String conteudo, int largura) {
        return "|" + conteudo + " ".repeat(largura - conteudo.length()) + "|";
    }
}
