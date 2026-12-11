package Elevador.comandos;

import Elevador.ElevadorInterface;
import Elevador.proxy.ProxyElevador;

public abstract class ComandoElevador {

    // os comandos falam com o proxy, que verifica o acesso (andar restrito) antes de repassar à central
    // como o proxy implementa a mesma interface, os comandos não percebem a diferença
    protected final ElevadorInterface central;

    protected ComandoElevador() {
        this.central = ProxyElevador.getInstance();
    }

    public abstract void executar();
}
