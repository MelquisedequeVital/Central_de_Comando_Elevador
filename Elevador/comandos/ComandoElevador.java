package Elevador.comandos;

import Elevador.CentralElevador;

public abstract class ComandoElevador {

    protected final CentralElevador central;

    protected ComandoElevador() {
        this.central = CentralElevador.getInstance();
    }

    public abstract void executar();
}
