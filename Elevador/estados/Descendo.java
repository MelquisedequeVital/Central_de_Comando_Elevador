package Elevador.estados;

import Elevador.CentralElevador;

public class Descendo implements EstadoElevador {

    public void subir(ElevadorContexto elevador) {
        elevador.setEstado(new Subindo());
        System.out.println("Elevador não pode subir enquanto está descendo.");
    }

    public void descer(ElevadorContexto elevador) {
        elevador.setEstado(new Subindo());
        System.out.println("Elevador já está descendo, nada acontece.");
    }

    public void parar(ElevadorContexto elevador) {
        System.out.println("Parando elevador");
    }
}