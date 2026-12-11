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

    @Override
    public String getAvisoAcionado() {
        return "Lâmpada de alerta acesa";
    }

    @Override
    public String getAvisoDesativado() {
        return "Lâmpada de alerta apagada";
    }
}

