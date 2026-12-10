package Elevador.estados;

public interface EstadoElevador {
    // cada chamada é "um tique" do elevador: o estado decide o que fazer agora
    void irParaProximoAndar(ElevadorContexto elevador);
}
