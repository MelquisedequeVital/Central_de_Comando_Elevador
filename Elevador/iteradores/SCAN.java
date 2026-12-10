package Elevador.iteradores;

public class SCAN extends AlgoritmoEscalonamento {
    private static final int TERREO = 0;

    private boolean subindo = true; // sentido da varredura (começa subindo, como no enunciado)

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
