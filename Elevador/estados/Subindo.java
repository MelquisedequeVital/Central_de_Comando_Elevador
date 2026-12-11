package Elevador.estados;

public class Subindo implements EstadoElevador {

    @Override
    public void irParaProximoAndar(ElevadorContexto elevador) {
        elevador.subirUmAndar();
        elevador.reavaliarDestino(); // pedido novo no caminho? para nele antes

        if (elevador.chegouNoDestino()) {
            elevador.removerRequisicao(elevador.getDestino());
            elevador.setEstado(new Parado());
            elevador.abrirPorta(); // enunciado: porta abre ao chegar no destino
        }
    }
}