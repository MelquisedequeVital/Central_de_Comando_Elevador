package Elevador.comandos;

public class IrParaOAndar extends ComandoElevador {

    private int andar;

    public IrParaOAndar(int andar) {
        this.andar = andar;
    }

    @Override
    public void executar() {
        central.enfileirarRequisicao(this);
    }

    public int getAndar(){
        return andar;
    }
}
