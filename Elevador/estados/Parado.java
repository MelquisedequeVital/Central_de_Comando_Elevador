package Elevador.estados;

public class Parado implements EstadoElevador {

    @Override
    public void irParaProximoAndar(ElevadorContexto elevador) {
        if (elevador.excedeuPeso()) {
            elevador.abrirPorta(); // como num elevador real: porta aberta e não sai até alguém descer
            return;
        }

        Integer proximo = elevador.proximaRequisicao(); // pergunta pro iterador
        if (proximo == null) {
            return; // nada pra atender, continua parado
        }

        elevador.setDestino(proximo);

        if (proximo > elevador.getAndarAtual()) {
            elevador.fecharPorta(); // enunciado: porta fecha ao iniciar o percurso
            elevador.setEstado(new Subindo());
        } else if (proximo < elevador.getAndarAtual()) {
            elevador.fecharPorta();
            elevador.setEstado(new Descendo());
        } else {
            elevador.removerRequisicao(proximo); // pediram o andar onde ele já está
            elevador.abrirPorta();
        }
    }
}
