package Elevador.iteradores;

import java.util.List;

import Elevador.estados.ElevadorContexto;

public class SSTF implements SchedulingIterator {
    private final ElevadorContexto elevador;

    public SSTF(ElevadorContexto elevador) {
        this.elevador = elevador;
    }

    @Override
    public boolean temProx() {
        return elevador.temRequisicoes();
    }

    @Override
    public Integer prox() {
        // não remove, quem remove é o estado ao chegar no andar
        return maisProximo(elevador.getRequisicoes(), elevador.getAndarAtual());
    }

    // percorre os pedidos e devolve o que está mais perto do andar atual
    // em caso de empate (um acima e outro abaixo à mesma distância), prefere subir,
    // como no exemplo do enunciado (no 5, entre 3 e 7 ele vai pro 7)
    private Integer maisProximo(List<Integer> requisicoes, int andarAtual) {
        Integer melhor = requisicoes.get(0);

        for (Integer andar : requisicoes) {
            int distancia = Math.abs(andar - andarAtual);
            int menorDistancia = Math.abs(melhor - andarAtual);

            boolean maisPerto = distancia < menorDistancia;
            boolean empateMasAcima = distancia == menorDistancia && andar > melhor;

            if (maisPerto || empateMasAcima) {
                melhor = andar;
            }
        }
        return melhor;
    }
}
