package Elevador.iteradores;

import Elevador.estados.ElevadorContexto;

public class SCAN implements SchedulingIterator {
    private static final int TERREO = 0;

    private final ElevadorContexto elevador;
    private boolean subindo = true; // sentido da varredura (começa subindo, como no enunciado)

    public SCAN(ElevadorContexto elevador) {
        this.elevador = elevador;
    }

    @Override
    public boolean temProx() {
        return elevador.temRequisicoes();
    }

    @Override
    public Integer prox() {
        Integer proximo = proximoNoSentido();
        if (proximo != null) {
            return proximo; // ainda tem pedido no caminho
        }
        return irAteOExtremoEInverter();
    }

    // acabaram os pedidos nesse sentido: vai até o fim do prédio e vira o sentido
    // se já estiver no extremo, vira o sentido e já devolve o próximo pedido do outro lado
    private Integer irAteOExtremoEInverter() {
        int extremo = extremoDoSentido();
        inverterSentido();

        if (estaNoAndar(extremo)) {
            return proximoNoSentido();
        }
        return extremo;
    }

    // pedido mais perto na direção em que o elevador está indo, ou null se não tiver nenhum
    private Integer proximoNoSentido() {
        Integer melhor = null;

        for (Integer andar : elevador.getRequisicoes()) {
            if (estaNoCaminho(andar) && (melhor == null || distancia(andar) < distancia(melhor))) {
                melhor = andar;
            }
        }
        return melhor;
    }

    private boolean estaNoCaminho(int andar) {
        int andarAtual = elevador.getAndarAtual();
        return subindo ? andar >= andarAtual : andar <= andarAtual;
    }

    private int distancia(int andar) {
        return Math.abs(andar - elevador.getAndarAtual());
    }

    private int extremoDoSentido() {
        return subindo ? elevador.getUltimoAndar() : TERREO;
    }

    private void inverterSentido() {
        subindo = !subindo;
    }

    private boolean estaNoAndar(int andar) {
        return elevador.getAndarAtual() == andar;
    }
}
