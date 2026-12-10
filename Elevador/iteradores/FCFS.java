package Elevador.iteradores;

public class FCFS extends AlgoritmoEscalonamento {
    // não guarda cópia: lê sempre a lista "viva" do contexto,
    // assim um pedido feito no meio do caminho já entra na fila

    @Override
    public Integer prox() {
        // o primeiro que chegou; não remove, quem remove é o estado ao chegar no andar
        return contexto.getRequisicoes().get(0);
    }
}
