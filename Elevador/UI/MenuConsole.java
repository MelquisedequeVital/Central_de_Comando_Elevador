package Elevador.UI;

import java.util.List;
import java.util.Scanner;

import Elevador.comandos.AbrirPorta;
import Elevador.comandos.AcionarAlarme;
import Elevador.comandos.DesativarAlarme;
import Elevador.comandos.FecharPorta;
import Elevador.comandos.IrParaOAndar;
import Elevador.iteradores.FCFS;
import Elevador.iteradores.SCAN;
import Elevador.iteradores.SSTF;

// interface de texto: é a ÚNICA classe que imprime no console
public class MenuConsole extends Menu {

    private final Scanner entrada = new Scanner(System.in);

    // ---------- UIObserver: como mostrar ----------

    @Override
    public void atualizaInterface(PainelInfo info) {
        System.out.println(desenharPainel(info));
    }

    @Override
    public void mostrarMensagem(String mensagem) {
        System.out.println("  [!] " + mensagem);
    }

    // ---------- Menu: como rodar ----------

    @Override
    public void iniciar() {
        central.notificarUI(); // mostra o estado inicial

        boolean rodando = true;
        while (rodando) {
            mostrarOpcoes();
            String opcao = lerLinha("Opção: ");
            if (opcao == null) {
                break; // fim da entrada
            }
            rodando = executarOpcao(opcao.trim());
        }
        System.out.println("Central encerrada.");
    }

    private void mostrarOpcoes() {
        System.out.println();
        System.out.println(" 1) Pedir andar(es)          2) Avançar 1 passo        3) Executar até parar");
        System.out.println(" 4) Abrir porta              5) Fechar porta");
        System.out.println(" 6) Entrar peso (kg)         7) Sair peso (kg)         8) Passar cartão (login)");
        System.out.println(" 9) Botão de emergência     10) Desativar alarme      11) Trocar algoritmo");
        System.out.println(" 0) Sair");
    }

    // devolve false quando é pra sair
    private boolean executarOpcao(String opcao) {
        switch (opcao) {
            case "1": pedirAndares(); break;
            case "2": avancarUmPasso(); break;
            case "3": executarAteParar(); break;
            case "4": apertar(new AbrirPorta()); break;
            case "5": apertar(new FecharPorta()); break;
            case "6": lerKg().ifPresent(this::entrarPeso); break;
            case "7": lerKg().ifPresent(this::sairPeso); break;
            case "8": passarCartao(); break;
            case "9": apertar(new AcionarAlarme()); break;
            case "10": apertar(new DesativarAlarme()); break;
            case "11": escolherAlgoritmo(); break;
            case "0": return false;
            default: mostrarMensagem("Opção inválida: " + opcao);
        }
        return true;
    }

    // ---------- opções que pedem dados ----------

    // aceita vários andares de uma vez, como na cabine: "5 8 2"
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
    }

    private void passarCartao() {
        String nome = lerLinha("Usuário: ");
        String senha = lerLinha("Senha: ");
        if (nome != null && senha != null) {
            autenticar(nome.trim(), senha.trim());
        }
    }

    private void escolherAlgoritmo() {
        String opcao = lerLinha("Algoritmo (1=FCFS, 2=SSTF, 3=SCAN): ");
        if (opcao == null) {
            return;
        }
        switch (opcao.trim()) {
            case "1": trocarAlgoritmo(new FCFS()); break;
            case "2": trocarAlgoritmo(new SSTF()); break;
            case "3": trocarAlgoritmo(new SCAN()); break;
            default: mostrarMensagem("Algoritmo inválido: " + opcao);
        }
    }

    // ---------- leitura ----------

    private String lerLinha(String pergunta) {
        System.out.print(pergunta);
        return entrada.hasNextLine() ? entrada.nextLine() : null;
    }

    private java.util.Optional<Integer> lerKg() {
        String linha = lerLinha("Peso em kg: ");
        try {
            return java.util.Optional.of(Integer.parseInt(linha.trim()));
        } catch (NumberFormatException | NullPointerException e) {
            mostrarMensagem("Peso inválido");
            return java.util.Optional.empty();
        }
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
