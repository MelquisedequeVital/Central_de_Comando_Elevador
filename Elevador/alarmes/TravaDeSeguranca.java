package Elevador.alarmes;

import Elevador.CentralElevador;

// único observador que muda o comportamento do elevador:
// ao ser acionado, trava o elevador (estado Emergencia); ao desativar, libera
public class TravaDeSeguranca implements SistemaDeAlarme {
    private boolean travada = false;

    @Override
    public void acionarAlarme() {
        this.travada = true;
        CentralElevador.getInstance().travarElevador();
    }

    @Override
    public void desativarAlarme() {
        this.travada = false;
        CentralElevador.getInstance().destravarElevador();
    }

    @Override
    public boolean isAtivo() {
        return travada;
    }
}
