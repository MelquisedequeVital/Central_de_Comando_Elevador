package Elevador.alarmes;

public interface SistemaDeAlarme {
    public void acionarAlarme();
    public void desativarAlarme();
    public boolean isAtivo();

    // o que aparece na tela quando o dispositivo liga e desliga
    // (o alarme não imprime nada: a central entrega o aviso pra tela)
    public String getAvisoAcionado();
    public String getAvisoDesativado();
}
//adicionei esses dois métodos para que dê pra ativar/desativar alarme sem fazer print