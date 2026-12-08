package Elevador.alarmes;

public class Alarme implements SistemaDeAlarme {
    private boolean ativo = false;
    
    @Override
    public void acionarAlarme() {
        this.ativo = true;
        
    }
    @Override
    public void desativarAlarme(){
        this.ativo = false;
    }
    @Override
    public boolean isAtivo(){
        return ativo;
    }
}
