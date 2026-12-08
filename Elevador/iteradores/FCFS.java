package Elevador.iteradores;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class FCFS implements SchedulingIterator {
    private final Queue<Integer> fila;
    // literalmente uma fila pro algoritmo de fila
    // se tiver problema eu faço com list mesmo
    
    public FCFS(List<Integer> requisicoes){
        this.fila = new LinkedList<>(requisicoes);
    }
    @Override
    public boolean temProx() {
        return !fila.isEmpty();
    }
    @Override
    public Integer prox() {
        return fila.poll();
    }
}

//só consegui implementar esse pq era o mais simples kk