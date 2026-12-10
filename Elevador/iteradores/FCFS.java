package Elevador.iteradores;

import Elevador.estados.ElevadorContexto;

public class FCFS implements SchedulingIterator {
    // não guarda cópia: lê sempre a lista "viva" do contexto,
    // assim um pedido feito no meio do caminho já entra na fila
    private final ElevadorContexto elevador;

    public FCFS(ElevadorContexto elevador) {
        this.elevador = elevador;
    }

    @Override
    public boolean temProx() {
        return elevador.temRequisicoes();
    }

    @Override
    public Integer prox() {
        // o primeiro que chegou; não remove, quem remove é o estado ao chegar no andar
        return elevador.getRequisicoes().get(0);
    }
}
