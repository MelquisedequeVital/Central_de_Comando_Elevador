package Elevador.iteradores;

public class SCAN extends AlgoritmoEscalonamento {
    private static final int TERREO = 0;

    private boolean subindo = true; // sentido da varredura (começa subindo, como no enunciado)

    // pode ser chamado a cada andar (o elevador reavalia o destino andando),
    // por isso o sentido só vira quando o elevador REALMENTE chega no extremo
    @Override
    public Integer prox() {
        Integer proximo = proximoNoSentido();
        if (proximo != null) {
            return proximo; // ainda tem pedido no caminho
        }

        int extremo = extremoDoSentido();
        if (!estaNoAndar(extremo)) {
            return extremo; // acabaram os pedidos nesse sentido: segue até o fim do prédio
        }

        inverterSentido(); // chegou no fim: vira e pega o pedido mais perto do outro lado
        return proximoNoSentido();
    }

    // pedido mais perto na direção em que o elevador está indo, ou null se não tiver nenhum
    private Integer proximoNoSentido() {
        Integer melhor = null;

        for (Integer andar : contexto.getRequisicoes()) {
            if (estaNoCaminho(andar) && (melhor == null || distancia(andar) < distancia(melhor))) {
                melhor = andar;
            }
        }
        return melhor;
    }

    private boolean estaNoCaminho(int andar) {
        int andarAtual = contexto.getAndarAtual();
        return subindo ? andar >= andarAtual : andar <= andarAtual;
    }

    private int distancia(int andar) {
        return Math.abs(andar - contexto.getAndarAtual());
    }

    private int extremoDoSentido() {
        return subindo ? contexto.getUltimoAndar() : TERREO;
    }

    private void inverterSentido() {
        subindo = !subindo;
    }

    private boolean estaNoAndar(int andar) {
        return contexto.getAndarAtual() == andar;
    }
}
