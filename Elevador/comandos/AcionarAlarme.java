package Elevador.comandos;

import Elevador.CentralElevador;

public class AcionarAlarme implements ComandoElevador {
    public void executar() {
        CentralElevador.getInstance().notificarAlarme();
    }
}
