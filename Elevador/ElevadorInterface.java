package Elevador;

// o que os comandos podem pedir ao elevador
// implementada pela CentralElevador (real) e pelo ProxyElevador (que controla o acesso)
public interface ElevadorInterface {
    public void adicionarRequisicao(int andar);                // botão da cabine
    public void chamarElevador(int andar, Sentido sentido);    // botão ↑/↓ do pavimento
    public void abrirPorta();
    public void fecharPorta();
    public void notificarAlarme();
    public void desativarAlarme();
}
