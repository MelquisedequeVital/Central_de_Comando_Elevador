package Elevador.comandos;

public class AcionarAlarme extends ComandoElevador {
    @Override
    public void executar() {
        central.notificarAlarme();
    }
}
