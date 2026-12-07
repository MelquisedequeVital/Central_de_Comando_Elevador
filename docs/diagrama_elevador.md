# Diagrama de Classes - Elevador

```mermaid
classDiagram
direction TB

class ElevadorInterface {
  <<interface>>
  +abrirPorta()
}

class ProxyElevador {
  -qtdMaxima: int
  -qtdNoElevador: int
  +abrirPorta()
}

note for ProxyElevador "verifica se bateu a quantidade<br>máxima de pessoas para<br>permitir o abrir da porta"

class PainelComando {
  -comando: ComandoElevador
  +setComando()
  +apertarBotao()
}

class ComandoElevador {
  <<interface>>
  +executar(CentralComando)
}

class CentralElevador {
  -filaRequisicoes: Fila~ComandoElevador~
  -scheduling: SchedulingIterator
  -estado: EstadoElevador
  -alarmes: List~SistemaDeAlarme~
  +enfileirarRequisicao(andar: int)
  +setIteradorScheduling(SchedulingIterator)
  +irParaOAndar(andar: int)
  +abrirPorta()
  +fecharPorta()
  +addAlarme()
  +notificarAlarme()
}

class IrParaOAndar {
  -andar: int
  +IrParaOAndar(andar: int)
  +executar(CentalElevador)
}

class AbrirPorta {
  +AbrirPorta()
  +executar(CentalElevador)
}

class FecharPorta {
  +FecharPorta()
  +executar(CentalElevador)
}

class AcionarAlarme {
  +AcionarAlarme()
  +executar(CentalElevador)
}

class SchedulingIterator {
  <<interface>>
  +temProx()
  +prox()
}

class FCFS {
  +temProx()
  +prox()
}

class SCAN {
  +temProx()
  +prox()
}

class SSTF {
  +temProx()
  +prox()
}

class EstadoElevador {
  <<interface>>
  +irParaOAndar(CentralElevador)
}

class Parado {
  +irParaOAndar(CentralElevador)
}

class Subindo {
  +irParaOAndar(CentralElevador)
}

class Descendo {
  +irParaOAndar(CentralElevador)
}

class SistemaDeAlarme {
  <<interface>>
  +acionarAlerta()
}

class Alarme {
  +acionarAlerta()
}

class LampadaAlerta {
  +acionarAlerta()
}

class TravaDeSeguranca {
  +acionarAlerta()
}

ElevadorInterface <|.. ProxyElevador
ElevadorInterface <|.. CentralElevador

PainelComando --> ComandoElevador
ComandoElevador --> CentralElevador
CentralElevador <-- SchedulingIterator
CentralElevador <-- EstadoElevador
CentralElevador <-- SistemaDeAlarme

ComandoElevador <|.. IrParaOAndar
ComandoElevador <|.. AbrirPorta
ComandoElevador <|.. FecharPorta
ComandoElevador <|.. AcionarAlarme

SchedulingIterator <|.. FCFS
SchedulingIterator <|.. SCAN
SchedulingIterator <|.. SSTF

EstadoElevador <|.. Parado
EstadoElevador <|.. Subindo
EstadoElevador <|.. Descendo

SistemaDeAlarme <|.. Alarme
SistemaDeAlarme <|.. LampadaAlerta
SistemaDeAlarme <|.. TravaDeSeguranca
```
