package Elevador.alarmes;

public class TravaDeSeguranca implements SistemaDeAlarme {
    private boolean travada = false;

    @Override
    public void acionarAlarme() {
        this.travada = true;
    }

    @Override
    public void desativarAlarme() {
        this.travada = false;
    }

    @Override
    public boolean isAtivo() {
        return travada;
    }
}
