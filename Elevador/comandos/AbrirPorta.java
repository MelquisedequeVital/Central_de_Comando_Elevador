package Elevador.comandos;

public class AbrirPorta implements ComandoElevador {
    public void executar() {
        abrirPorta();
    }

    public void abrirPorta() {
        System.out.println("Abrindo porta");
    }
}
