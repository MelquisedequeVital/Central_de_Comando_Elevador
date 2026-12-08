package Elevador.comandos;

public class PainelComando {
    private ComandoElevador comando;

    public PainelComando() {
        this.comando = new AbrirPorta();// teoricamente a pessoa ta fora ne
    }

    public void setComando(ComandoElevador novoComando) {
        this.comando = novoComando;
    }

    public void apertarBotao() {
        comando.executar();
    }
}
