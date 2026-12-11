package Elevador.simulacao;

import java.util.List;

// a lista de simulações que as telas oferecem (opção T no console, lista no Swing)
// pra criar uma nova, basta uma classe que estende Simulacao e entrar aqui
public final class Simulacoes {

    private Simulacoes() {
        // só métodos estáticos
    }

    public static List<Simulacao> todas() {
        return List.of(
                new FcfsEnunciado(),
                new SstfEnunciado(),
                new ScanEnunciado(),
                new ScanNosExtremos(),
                new CasosLimite(),
                new PedidoNoCaminho(),
                new TrocaDeAlgoritmo(),
                new EmergenciaNoCaminho(),
                new ControleDeAcesso());
    }
}
