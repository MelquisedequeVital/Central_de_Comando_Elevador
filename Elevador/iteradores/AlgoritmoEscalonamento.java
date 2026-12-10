package Elevador.iteradores;

import Elevador.estados.ElevadorContexto;

// base dos algoritmos (FCFS, SSTF, SCAN): guarda o contexto que eles consultam
// o contexto é entregue pela CentralElevador no setAlgoritmo(...)
public abstract class AlgoritmoEscalonamento implements SchedulingIterator {

    protected ElevadorContexto contexto;

    public void setContexto(ElevadorContexto contexto) {
        this.contexto = contexto;
    }

    // igual pra todos: tem próximo enquanto houver pedido pendente
    @Override
    public boolean temProx() {
        return contexto.temRequisicoes();
    }
}
