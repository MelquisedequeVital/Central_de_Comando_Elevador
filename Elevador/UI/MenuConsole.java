package Elevador.UI;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import Elevador.CentralElevador;
import Elevador.comandos.AcionarAlarme;
import Elevador.comandos.ComandoElevador;
import Elevador.comandos.DesativarAlarme;
import Elevador.comandos.IrParaOAndar;
import Elevador.comandos.PainelComando;
import Elevador.proxy.ProxyElevador;

// interface de texto: é a ÚNICA classe que imprime no console
// precisa ser criada depois de CentralElevador.iniciar(...)
public class MenuConsole implements Menu {

    private static final int PAUSA_ENTRE_PASSOS_MS = 1200;

    private final CentralElevador central = CentralElevador.getInstance();
    private final ProxyElevador proxy = ProxyElevador.getInstance();
    private final PainelComando painel = new PainelComando();
    private final Scanner entrada = new Scanner(System.in);
    private final List<String> avisos = new ArrayList<>(); // ficam na tela até o usuário digitar de novo

    // ---------- como mostrar ----------

    // a cada andar: limpa a tela, desenha o painel no mesmo lugar e espera um pouco
    @Override
    public void atualizaInterface(PainelInfo info) {
        limparTela();
        System.out.println(desenharPainel(info));
        for (String aviso : avisos) {
            System.out.println("  [!] " + aviso);
        }
        esperar();
    }

    @Override
    public void mostrarMensagem(String mensagem) {
        avisos.add(mensagem);
        System.out.println("  [!] " + mensagem);
    }

    // ---------- como rodar ----------

    @Override
    public void iniciar() {
        central.notificarUI(); // mostra o painel inicial

        while (true) {
            mostrarOpcoes();
            String opcao = lerLinha("Opção: ");
            if (opcao == null || opcao.equals("0")) {
                break; // 0 ou fim da entrada: sai
            }
            if (emEmergencia()) {
                escolherNaEmergencia(opcao);
            } else {
                escolherNormal(opcao);
            }
        }
        System.out.println("Central encerrada.");
    }

    private void mostrarOpcoes() {
        System.out.println();
        if (emEmergencia()) {
            System.out.println(" Elevador travado em emergência.");
            System.out.println(" 1) Liberar elevador (técnico)    0) Sair");
        } else {
            System.out.println(" 1) Ir para andar(es)    2) Botão de emergência    3) Passar cartão    0) Sair");
        }
    }

    private void escolherNormal(String opcao) {
        switch (opcao) {
            case "1": pedirAndares(); break;
            case "2": apertar(new AcionarAlarme()); break;
            case "3": passarCartao(); break;
            default: mostrarMensagem("Opção inválida: " + opcao);
        }
    }

    private void escolherNaEmergencia(String opcao) {
        if (opcao.equals("1")) {
            apertar(new DesativarAlarme());
            executarAteParar(); // retoma os pedidos que ficaram pendentes
        } else {
            mostrarMensagem("Opção inválida: " + opcao);
        }
    }

    // aceita vários andares de uma vez, como na cabine: "5 8 2"
    private void pedirAndares() {
        String linha = lerLinha("Andar(es) (0 a " + central.getUltimoAndar() + ", separados por espaço): ");
        if (linha == null || linha.isEmpty()) {
            return;
        }
        for (String parte : linha.split("\\s+")) {
            try {
                apertar(new IrParaOAndar(Integer.parseInt(parte)));
            } catch (NumberFormatException e) {
                mostrarMensagem("\"" + parte + "\" não é um andar");
            }
        }
        executarAteParar();
    }

    // leitor de cartão: libera UM pedido a andar restrito
    private void passarCartao() {
        String usuario = lerLinha("Usuário: ");
        String senha = lerLinha("Senha: ");
        try {
            proxy.autenticar(usuario, senha);
            mostrarMensagem("Cartão aceito: escolha o andar restrito");
        } catch (RuntimeException e) {
            mostrarMensagem(e.getMessage());
        }
    }

    // todo botão passa por aqui
    // se o pedido for recusado (andar que não existe, andar restrito...), o motivo vira aviso na tela
    private void apertar(ComandoElevador comando) {
        try {
            painel.setComando(comando);
            painel.apertarBotao();
        } catch (RuntimeException e) {
            mostrarMensagem(e.getMessage());
        }
    }

    // anda andar por andar até atender todos os pedidos
    private void executarAteParar() {
        while (central.temPedidoParaAtender()) {
            central.irParaProximoAndar();
        }
    }

    private boolean emEmergencia() {
        return central.getStatus().equals("Emergencia");
    }

    // cada vez que o usuário digita, os avisos antigos somem
    private String lerLinha(String pergunta) {
        System.out.print(pergunta);
        avisos.clear();
        return entrada.hasNextLine() ? entrada.nextLine().trim() : null;
    }

    // ---------- tela ----------

    private void limparTela() {
        try {
            if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J"); // código ANSI: cursor no topo e limpa a tela
                System.out.flush();
            }
        } catch (Exception e) {
            System.out.println(); // não conseguiu limpar: só pula uma linha
        }
    }

    private void esperar() {
        try {
            Thread.sleep(PAUSA_ENTRE_PASSOS_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // formato do enunciado:
    //   +-----------------+
    //   | 5  8  6  2      |
    //   +-----------------+
    //   |  subindo  [ 3 ] |
    //   +-----------------+
    //   porta: fechada | alarmes: nenhum
    private String desenharPainel(PainelInfo info) {
        String lista = "";
        for (Integer andar : info.getRequisicoes()) {
            lista += andar + "  ";
        }
        lista = " " + lista.trim();
        String status = " " + textoDoStatus(info.getStatus()) + "  [ " + info.getAndarAtual() + " ]";

        int largura = Math.max(17, Math.max(lista.length(), status.length()) + 2);
        String borda = "+" + "-".repeat(largura) + "+";

        return borda + "\n"
             + linhaDaCaixa(lista, largura) + "\n"
             + borda + "\n"
             + linhaDaCaixa(status, largura) + "\n"
             + borda + "\n"
             + "porta: " + (info.isPortaAberta() ? "aberta" : "fechada")
             + " | alarmes: " + (info.emAlarme() ? String.join(", ", info.getAlarmesAtivos()) : "nenhum");
    }

    private String textoDoStatus(String status) {
        switch (status) {
            case "Subindo": return "subindo";
            case "Descendo": return "descendo";
            case "Emergencia": return "EMERGÊNCIA";
            default: return "Atual"; // parado: o enunciado mostra "Atual [ 5 ]"
        }
    }

    private String linhaDaCaixa(String conteudo, int largura) {
        return "|" + conteudo + " ".repeat(largura - conteudo.length()) + "|";
    }
}
