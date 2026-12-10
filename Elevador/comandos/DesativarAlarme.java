package Elevador.comandos;

public class DesativarAlarme extends ComandoElevador {
    @Override
    public void executar() {
        central.desativarAlarme();
    }
}
