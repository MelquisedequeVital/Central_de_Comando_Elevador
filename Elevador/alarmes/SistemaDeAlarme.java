package Elevador.alarmes;

public interface SistemaDeAlarme {
    public void acionarAlarme();
    public void desativarAlarme();
    public boolean isAtivo();
}
//adicionei esses dois métodos para que dê pra ativar/desativar alarme sem fazer print