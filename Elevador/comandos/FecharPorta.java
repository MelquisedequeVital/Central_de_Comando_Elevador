package Elevador.comandos;

public class FecharPorta implements ComandoElevador {
    public void executar() {
        fecharPorta();
    }

    public void fecharPorta() {
        System.out.println("Fechando porta");
    }
}
