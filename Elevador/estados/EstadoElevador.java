package Elevador.estados;

public interface EstadoElevador {
    void subir(ElevadorContexto elevador);

    void descer(ElevadorContexto elevador);

    void parar(ElevadorContexto elevador);
}