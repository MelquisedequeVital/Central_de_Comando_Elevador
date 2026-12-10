package Elevador;

// o que os comandos podem pedir ao elevador
// implementada pela CentralElevador (real) e pelo ProxyElevador (que controla o acesso)
public interface ElevadorInterface {
    public void adicionarRequisicao(int andar);
    public void abrirPorta();
    public void fecharPorta();
    public void notificarAlarme();
    public void desativarAlarme();
}
