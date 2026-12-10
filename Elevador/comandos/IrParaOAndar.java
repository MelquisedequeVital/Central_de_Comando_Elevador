package Elevador.comandos;

public class IrParaOAndar extends ComandoElevador {

    private int andar;

    public IrParaOAndar(int andar) {
        this.andar = andar;
    }

    @Override
    public void executar() {
        central.adicionarRequisicao(andar);
    }

    public int getAndar(){
        return andar;
    }
}
