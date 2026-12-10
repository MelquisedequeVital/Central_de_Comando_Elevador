package Elevador.estados;

import Elevador.CentralElevador;

public class Subindo implements EstadoElevador {

    public void subir(ElevadorContexto elevador) {
        elevador.setEstado(new Subindo());
        System.out.println("Nada acontece, ele já está subindo");
    }

    public void descer(ElevadorContexto elevador) {
        elevador.setEstado(new Subindo());
        System.out.println("Não pode descer enquanto está subindo");
    }

    public void parar(ElevadorContexto elevador) {
        System.out.println("Parando elevador.");
    }
}
