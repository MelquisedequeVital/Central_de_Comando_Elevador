package Elevador.comandos;
import Elevador.CentralElevador;

public class AbrirPorta implements ComandoElevador {
    @Override
    public void executar() {
        CentralElevador.getInstance().abrirPorta();
    }
}
