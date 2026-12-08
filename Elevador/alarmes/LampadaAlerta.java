package Elevador.alarmes;

public class LampadaAlerta implements SistemaDeAlarme {
    private boolean acesa = false;

    @Override
    public void acionarAlarme() {
        this.acesa = true;
    }

    @Override
    public void desativarAlarme() {
        this.acesa = false;
    }

    @Override
    public boolean isAtivo() {
        return acesa;
    }
}

