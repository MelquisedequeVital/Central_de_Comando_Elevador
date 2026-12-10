package Elevador.comandos;

public class AbrirPorta extends ComandoElevador {
    @Override
    public void executar() {
        central.abrirPorta();
    }
}
