package Elevador.estados;

public class ElevadorContexto {
    private EstadoElevador estado = new Parado();

    public void subir() {
    };

    public void descer() {
    };

    public void parar() {
    };

    public void setEstado(EstadoElevador novoEstado) {
        this.estado = novoEstado;
    }
}
