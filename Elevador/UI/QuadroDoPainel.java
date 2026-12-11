package Elevador.UI;

// monta o quadro do painel no formato do enunciado, a partir da "foto" (PainelInfo):
//   +-----------------+
//   | 5  8  6  2      |
//   +-----------------+
//   |  subindo  [ 3 ] |
//   +-----------------+
//   porta: fechada | algoritmo: SCAN
//   alarmes: nenhum
//
// só monta o texto, não imprime: o console e o Swing mostram o mesmo quadro, cada um do seu jeito
public final class QuadroDoPainel {

    private static final int LARGURA_MINIMA = 17;

    private QuadroDoPainel() {
        // só métodos estáticos
    }

    public static String desenhar(PainelInfo info) {
        String lista = "";
        for (String requisicao : info.getRequisicoes()) {
            lista += requisicao + "  ";
        }
        lista = " " + lista.trim();
        String status = " " + textoDoStatus(info.getStatus()) + "  [ " + info.getAndarAtual() + " ]";

        int largura = Math.max(LARGURA_MINIMA, Math.max(lista.length(), status.length()) + 2);
        String borda = "+" + "-".repeat(largura) + "+";

        return borda + "\n"
             + linhaDaCaixa(lista, largura) + "\n"
             + borda + "\n"
             + linhaDaCaixa(status, largura) + "\n"
             + borda + "\n"
             + "porta: " + (info.isPortaAberta() ? "aberta" : "fechada")
             + " | algoritmo: " + info.getAlgoritmo() + "\n"
             + "alarmes: " + (info.emAlarme() ? String.join(", ", info.getAlarmesAtivos()) : "nenhum");
    }

    public static String textoDoStatus(String status) {
        switch (status) {
            case "Subindo": return "subindo";
            case "Descendo": return "descendo";
            case "Emergencia": return "EMERGÊNCIA";
            default: return "Atual"; // parado: o enunciado mostra "Atual [ 5 ]"
        }
    }

    private static String linhaDaCaixa(String conteudo, int largura) {
        return "|" + conteudo + " ".repeat(largura - conteudo.length()) + "|";
    }
}
