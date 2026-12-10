package Elevador.estados;

public class Parado implements EstadoElevador {

    public void subir(ElevadorContexto elevador) {
        elevador.setEstado(new Subindo());
        System.out.println("Descendoooo");
    }

    public void descer(ElevadorContexto elevador) {
        elevador.setEstado(new Subindo());
        System.out.println("Subindooooo");
    }

    public void parar(ElevadorContexto elevador) {
        System.out.println("Permanece parado");
    }
}