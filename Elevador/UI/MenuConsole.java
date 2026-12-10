package Elevador.UI;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import Elevador.comandos.AcionarAlarme;
import Elevador.comandos.DesativarAlarme;
import Elevador.comandos.IrParaOAndar;

// interface de texto: é a ÚNICA classe que imprime no console
public class MenuConsole extends Menu {

    private static final int PAUSA_ENTRE_PASSOS_MS = 1200;

    private final Scanner entrada = new Scanner(System.in);
    private PainelInfo ultimoPainel;                         // pra redesenhar quando chega um aviso
    private final List<String> avisos = new ArrayList<>();   // ficam na tela até a próxima ação

    // ---------- UIObserver: como mostrar ----------

    // a tela é limpa e o painel desenhado de novo no mesmo lugar, com uma pausa,
    // pra dar a impressão do elevador andando
    @Override
    public void atualizaInterface(PainelInfo info) {
        ultimoPainel = info;
        redesenhar();
        pausar();
    }

    @Override
    public void mostrarMensagem(String mensagem) {
        avisos.add(mensagem);
        redesenhar();
    }

    private void redesenhar() {
        limparTela();
        if (ultimoPainel != null) {
            System.out.println(desenharPainel(ultimoPainel));
        }
        for (String aviso : avisos) {
            System.out.println("  [!] " + aviso);
        }
    }

    private void limparTela() {
        try {
            if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J"); // código ANSI: cursor no topo e limpa a tela
                System.out.flush();
            }
        } catch (IOException e) {
            System.out.println(); // não conseguiu limpar: segue imprimindo embaixo
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void pausar() {
        try {
            Thread.sleep(PAUSA_ENTRE_PASSOS_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ---------- Menu: como rodar ----------

    // o passageiro só vê o que um elevador real oferece: botões de andar e emergência
    // o resto (peso, cartão, algoritmo) é configurado fora do menu
    @Override
    public void iniciar() {
        central.notificarUI(); // mostra o estado inicial

        boolean rodando = true;
        while (rodando) {
            rodando = emEmergencia() ? menuEmergencia() : menuPassageiro();
        }
        System.out.println("Central encerrada.");
    }

    // devolve false quando é pra sair
    private boolean menuPassageiro() {
        System.out.println();
        System.out.println(" 1) Ir para andar(es)    2) Botão de emergência    0) Sair");
        String opcao = lerLinha("Opção: ");
        if (opcao == null) {
            return false; // fim da entrada
        }
        switch (opcao.trim()) {
            case "1": pedirAndares(); break;
            case "2": apertar(new AcionarAlarme()); break;
            case "0": return false;
            default: mostrarMensagem("Opção inválida: " + opcao);
        }
        return true;
    }

    // com o elevador travado, só o técnico consegue liberar
    private boolean menuEmergencia() {
        System.out.println();
        System.out.println(" Elevador travado em emergência.");
        System.out.println(" 1) Liberar elevador (técnico)    0) Sair");
        String opcao = lerLinha("Opção: ");
        if (opcao == null) {
            return false;
        }
        switch (opcao.trim()) {
            case "1":
                apertar(new DesativarAlarme());
                executarAteParar(); // retoma os pedidos que ficaram pendentes
                break;
            case "0": return false;
            default: mostrarMensagem("Opção inválida: " + opcao);
        }
        return true;
    }

    private boolean emEmergencia() {
        return central.getStatus().equals("Emergencia");
    }

    // aceita vários andares de uma vez, como na cabine: "5 8 2"
    // depois de apertar, o elevador anda até atender tudo
    private void pedirAndares() {
        String linha = lerLinha("Andar(es) (0 a " + central.getUltimoAndar() + ", separados por espaço): ");
        if (linha == null || linha.isBlank()) {
            return;
        }
        for (String parte : linha.trim().split("\\s+")) {
            try {
                apertar(new IrParaOAndar(Integer.parseInt(parte)));
            } catch (NumberFormatException e) {
                mostrarMensagem("\"" + parte + "\" não é um andar");
            }
        }
        executarAteParar();
    }

    // cada nova entrada do usuário é uma nova ação: os avisos da ação anterior somem
    private String lerLinha(String pergunta) {
        System.out.print(pergunta);
        String linha = entrada.hasNextLine() ? entrada.nextLine() : null;
        avisos.clear();
        return linha;
    }

    // ---------- desenho do painel (formato do enunciado) ----------
    //   +-----------------+
    //   | 5  8  6  2      |
    //   +-----------------+
    //   |  subindo  [ 3 ] |
    //   +-----------------+
    //   porta: fechada | carga: 150/600 kg | alarmes: nenhum

    private String desenharPainel(PainelInfo info) {
        String lista = juntar(info.getRequisicoes());
        String status = " " + textoDoStatus(info) + "  [ " + info.getAndarAtual() + " ]";
        int largura = Math.max(17, Math.max(lista.length(), status.length()) + 2);
        String borda = "+" + "-".repeat(largura) + "+";

        StringBuilder sb = new StringBuilder();
        sb.append(borda).append('\n');
        sb.append(linhaDaCaixa(" " + lista, largura)).append('\n');
        sb.append(borda).append('\n');
        sb.append(linhaDaCaixa(status, largura)).append('\n');
        sb.append(borda).append('\n');
        sb.append("porta: ").append(info.isPortaAberta() ? "aberta" : "fechada");
        sb.append(" | carga: ").append(info.getPesoAtual()).append('/').append(info.getCapacidadeMaxima()).append(" kg");
        if (info.excedeuPeso()) {
            sb.append(" (EXCESSO DE PESO)");
        }
        sb.append(" | alarmes: ").append(info.emAlarme() ? String.join(", ", info.getAlarmesAtivos()) : "nenhum");
        return sb.toString();
    }

    private String textoDoStatus(PainelInfo info) {
        switch (info.getStatus()) {
            case "Subindo": return "subindo";
            case "Descendo": return "descendo";
            case "Emergencia": return "EMERGÊNCIA";
            default: return "Atual"; // parado: o enunciado mostra "Atual [ 5 ]"
        }
    }

    private String linhaDaCaixa(String conteudo, int largura) {
        return "|" + conteudo + " ".repeat(largura - conteudo.length()) + "|";
    }

    private String juntar(List<Integer> andares) {
        StringBuilder sb = new StringBuilder();
        for (Integer andar : andares) {
            if (sb.length() > 0) {
                sb.append("  ");
            }
            sb.append(andar);
        }
        return sb.toString();
    }
}
