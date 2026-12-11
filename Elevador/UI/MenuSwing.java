package Elevador.UI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import Elevador.CentralElevador;
import Elevador.ControladorDeMovimentoElevador;
import Elevador.Sentido;
import Elevador.comandos.AbrirPorta;
import Elevador.comandos.AcionarAlarme;
import Elevador.comandos.ChamarElevador;
import Elevador.comandos.ComandoElevador;
import Elevador.comandos.DesativarAlarme;
import Elevador.comandos.FecharPorta;
import Elevador.comandos.IrParaOAndar;
import Elevador.comandos.PainelComando;
import Elevador.iteradores.AlgoritmoEscalonamento;
import Elevador.iteradores.FCFS;
import Elevador.iteradores.SCAN;
import Elevador.iteradores.SSTF;
import Elevador.proxy.ProxyElevador;
import Elevador.simulacao.Simulacao;
import Elevador.simulacao.Simulacoes;

// interface gráfica: usa a mesma central, os mesmos comandos e o mesmo controlador de movimento do console
//
// três "linhas de execução" (threads):
//   - a do Swing desenha a janela e recebe os cliques
//   - o controlador de movimento anda um andar a cada pausa
//   - a fila de ações aperta os botões na central, fora da thread do Swing
//     (apertar um botão espera o synchronized (central): se fosse na thread do Swing,
//      a janela congelaria durante uma simulação, que segura a central do começo ao fim)
// a central avisa de qualquer thread, por isso atualizaInterface e mostrarMensagem
// só repassam o trabalho pra thread do Swing (SwingUtilities.invokeLater)
public class MenuSwing implements Menu {

    private static final Font FONTE_QUADRO = new Font(Font.MONOSPACED, Font.BOLD, 16);
    private static final Font FONTE_AVISOS = new Font(Font.MONOSPACED, Font.PLAIN, 13);
    private static final Color COR_FUNDO_QUADRO = new Color(25, 25, 25);
    private static final Color COR_TEXTO_QUADRO = new Color(120, 230, 120);
    private static final Color COR_CABINE = new Color(30, 90, 170);
    private static final Color COR_POCO = new Color(225, 225, 225);
    private static final Color COR_PEDIDO = new Color(210, 110, 0);
    private static final Color COR_ALERTA = new Color(200, 30, 30);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final int COLUNAS_DA_CABINE = 3;

    private final ControladorDeMovimentoElevador movimento;
    private final CentralElevador central = CentralElevador.getInstance();
    private final ProxyElevador proxy = ProxyElevador.getInstance();
    private final PainelComando painel = new PainelComando();
    private final ExecutorService filaDeAcoes = Executors.newSingleThreadExecutor(tarefa -> {
        Thread thread = new Thread(tarefa, "acoes-da-tela");
        thread.setDaemon(true); // termina junto com o programa
        return thread;
    });

    private final List<Simulacao> simulacoes = Simulacoes.todas();
    private final Map<String, Supplier<AlgoritmoEscalonamento>> algoritmos = new LinkedHashMap<>();

    // ---------- componentes (só mexidos na thread do Swing) ----------

    private JFrame janela;
    private JTextArea quadro;
    private JTextArea avisos;
    private JComboBox<String> escolhaDoAlgoritmo;
    private JComboBox<String> escolhaDaSimulacao;
    private JButton botaoLiberar;
    private JLabel[] numerosDosAndares;  // índice = andar
    private JLabel[] pocoDoElevador;     // célula do poço em cada andar: a cabine aparece onde ela está
    private JButton[] botoesSubir;       // null no último andar (não tem ↑)
    private JButton[] botoesDescer;      // null no térreo (não tem ↓)
    private final List<JComponent> controlesNormais = new ArrayList<>(); // desligados na emergência e nas simulações

    private boolean emEmergencia;
    private boolean rodandoSimulacao;
    private boolean mostrandoPainel; // evita que o combo, ao ser atualizado pela tela, troque o algoritmo de novo

    public MenuSwing(ControladorDeMovimentoElevador movimento) {
        this.movimento = movimento;
        algoritmos.put("FCFS", FCFS::new);
        algoritmos.put("SSTF", SSTF::new);
        algoritmos.put("SCAN", SCAN::new);
    }

    // ---------- como rodar ----------

    @Override
    public void iniciar() {
        SwingUtilities.invokeLater(() -> {
            usarVisualDoSistema();
            montarJanela();
            janela.setVisible(true);
            executar(central::notificarUI); // mostra o painel inicial
            movimento.ligar();
        });
    }

    // ---------- avisos da central (chegam de qualquer thread) ----------

    @Override
    public void atualizaInterface(PainelInfo info) {
        SwingUtilities.invokeLater(() -> mostrarPainel(info));
    }

    @Override
    public void mostrarMensagem(String mensagem) {
        SwingUtilities.invokeLater(() -> {
            avisos.append("[" + LocalTime.now().format(HORA) + "] " + mensagem + "\n");
            avisos.setCaretPosition(avisos.getDocument().getLength()); // rola pro último aviso
        });
    }

    // ---------- montagem da janela ----------

    private void montarJanela() {
        janela = new JFrame("Central de Comando de Elevador");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                movimento.desligar();
            }
        });

        JPanel conteudo = new JPanel(new BorderLayout(12, 12));
        conteudo.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        conteudo.add(montarPredio(), BorderLayout.WEST);
        conteudo.add(montarComandos(), BorderLayout.CENTER);
        conteudo.add(montarAvisos(), BorderLayout.SOUTH);

        janela.setContentPane(conteudo);
        janela.pack();
        janela.setLocationRelativeTo(null); // centraliza na tela
    }

    // um andar por linha, do último ao térreo: número, poço (onde a cabine aparece) e botões ↑/↓ do pavimento
    private JComponent montarPredio() {
        int ultimoAndar = central.getUltimoAndar();
        numerosDosAndares = new JLabel[ultimoAndar + 1];
        pocoDoElevador = new JLabel[ultimoAndar + 1];
        botoesSubir = new JButton[ultimoAndar + 1];
        botoesDescer = new JButton[ultimoAndar + 1];

        JPanel predio = new JPanel(new GridLayout(ultimoAndar + 1, 1, 0, 4));
        predio.setBorder(BorderFactory.createTitledBorder("Prédio: botões ↑/↓ dos pavimentos"));

        for (int andar = ultimoAndar; andar >= 0; andar--) {
            JPanel linha = new JPanel(new GridLayout(1, 4, 6, 0));

            numerosDosAndares[andar] = new JLabel(andar == 0 ? "Térreo (0)" : "Andar " + andar, SwingConstants.RIGHT);
            linha.add(numerosDosAndares[andar]);

            pocoDoElevador[andar] = new JLabel("", SwingConstants.CENTER);
            pocoDoElevador[andar].setOpaque(true);
            pocoDoElevador[andar].setBackground(COR_POCO);
            pocoDoElevador[andar].setPreferredSize(new Dimension(80, 28));
            pocoDoElevador[andar].setBorder(BorderFactory.createLineBorder(Color.GRAY));
            linha.add(pocoDoElevador[andar]);

            linha.add(andar < ultimoAndar ? criarBotaoDeChamada(andar, Sentido.SUBIR) : new JLabel());
            linha.add(andar > 0 ? criarBotaoDeChamada(andar, Sentido.DESCER) : new JLabel());

            predio.add(linha);
        }
        return predio;
    }

    private JButton criarBotaoDeChamada(int andar, Sentido sentido) {
        JButton botao = criarBotao(sentido.getSimbolo(), new ChamarElevador(andar, sentido));
        botao.setToolTipText((sentido == Sentido.SUBIR ? "Subir" : "Descer") + " a partir do andar " + andar);
        if (sentido == Sentido.SUBIR) {
            botoesSubir[andar] = botao;
        } else {
            botoesDescer[andar] = botao;
        }
        return botao;
    }

    // painel do enunciado em cima; embaixo, a cabine e os controles da central
    private JComponent montarComandos() {
        JPanel coluna = new JPanel();
        coluna.setLayout(new BoxLayout(coluna, BoxLayout.Y_AXIS));

        quadro = new JTextArea(7, 46);
        quadro.setEditable(false);
        quadro.setFont(FONTE_QUADRO);
        quadro.setBackground(COR_FUNDO_QUADRO);
        quadro.setForeground(COR_TEXTO_QUADRO);
        quadro.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        coluna.add(alinhado(quadro));
        coluna.add(Box.createVerticalStrut(10));
        coluna.add(alinhado(montarCabine()));
        coluna.add(Box.createVerticalStrut(10));
        coluna.add(alinhado(montarCentral()));
        return coluna;
    }

    // botões de dentro da cabine: andares, porta e emergência
    private JComponent montarCabine() {
        int ultimoAndar = central.getUltimoAndar();
        JPanel andares = new JPanel(new GridLayout(0, COLUNAS_DA_CABINE, 6, 6));
        for (int andar = ultimoAndar; andar >= 0; andar--) {
            andares.add(criarBotao(String.valueOf(andar), new IrParaOAndar(andar)));
        }

        JPanel porta = new JPanel(new GridLayout(1, 2, 6, 0));
        porta.add(criarBotao("Abrir porta", new AbrirPorta()));
        porta.add(criarBotao("Fechar porta", new FecharPorta()));

        JPanel emergencia = new JPanel(new GridLayout(1, 2, 6, 0));
        JButton botaoEmergencia = criarBotao("Emergência", new AcionarAlarme());
        botaoEmergencia.setForeground(COR_ALERTA);
        botaoEmergencia.setFont(botaoEmergencia.getFont().deriveFont(Font.BOLD));
        emergencia.add(botaoEmergencia);

        // o único botão que funciona na emergência: fica fora dos controles normais
        botaoLiberar = new JButton("Liberar (técnico)");
        botaoLiberar.addActionListener(e -> apertar(new DesativarAlarme()));
        botaoLiberar.setEnabled(false);
        emergencia.add(botaoLiberar);

        JPanel cabine = new JPanel(new BorderLayout(0, 6));
        cabine.setBorder(BorderFactory.createTitledBorder("Cabine"));
        cabine.add(andares, BorderLayout.NORTH);
        cabine.add(porta, BorderLayout.CENTER);
        cabine.add(emergencia, BorderLayout.SOUTH);
        return cabine;
    }

    // o que não é botão de elevador: algoritmo, cartão de acesso e simulações
    private JComponent montarCentral() {
        escolhaDoAlgoritmo = new JComboBox<>(algoritmos.keySet().toArray(new String[0]));
        escolhaDoAlgoritmo.addActionListener(e -> trocarAlgoritmo());
        controlesNormais.add(escolhaDoAlgoritmo);

        JButton botaoCartao = new JButton("Passar cartão");
        botaoCartao.addActionListener(e -> passarCartao());
        controlesNormais.add(botaoCartao);

        escolhaDaSimulacao = new JComboBox<>();
        for (int i = 0; i < simulacoes.size(); i++) {
            escolhaDaSimulacao.addItem((i + 1) + ") " + simulacoes.get(i).getTitulo());
        }
        controlesNormais.add(escolhaDaSimulacao);

        JButton botaoRodar = new JButton("Rodar simulação");
        botaoRodar.addActionListener(e -> rodarSimulacao());
        controlesNormais.add(botaoRodar);

        JPanel linhaDeCima = new JPanel(new GridLayout(1, 3, 6, 0));
        linhaDeCima.add(new JLabel("Algoritmo:", SwingConstants.RIGHT));
        linhaDeCima.add(escolhaDoAlgoritmo);
        linhaDeCima.add(botaoCartao);

        JPanel linhaDeBaixo = new JPanel(new BorderLayout(6, 0));
        linhaDeBaixo.add(escolhaDaSimulacao, BorderLayout.CENTER);
        linhaDeBaixo.add(botaoRodar, BorderLayout.EAST);

        JPanel painelCentral = new JPanel(new GridLayout(2, 1, 0, 6));
        painelCentral.setBorder(BorderFactory.createTitledBorder("Central"));
        painelCentral.add(linhaDeCima);
        painelCentral.add(linhaDeBaixo);
        return painelCentral;
    }

    private JComponent montarAvisos() {
        avisos = new JTextArea(7, 0);
        avisos.setEditable(false);
        avisos.setFont(FONTE_AVISOS);
        JScrollPane rolagem = new JScrollPane(avisos);
        rolagem.setBorder(BorderFactory.createTitledBorder("Avisos"));
        return rolagem;
    }

    // cada botão do elevador é um comando: o clique só aperta o botão no painel
    private JButton criarBotao(String texto, ComandoElevador comando) {
        JButton botao = new JButton(texto);
        botao.addActionListener(e -> apertar(comando));
        controlesNormais.add(botao);
        return botao;
    }

    private JComponent alinhado(JComponent componente) {
        componente.setAlignmentX(Component.LEFT_ALIGNMENT); // BoxLayout: todos alinhados à esquerda
        return componente;
    }

    // ---------- ações (saem da thread do Swing e vão pra fila) ----------

    private void apertar(ComandoElevador comando) {
        executar(() -> {
            painel.setComando(comando);
            painel.apertarBotao();
        });
    }

    // roda na fila de ações, segurando a central como o controlador de movimento
    // se o pedido for recusado (andar restrito, porta em movimento...), o motivo vira aviso
    private void executar(Runnable acao) {
        filaDeAcoes.execute(() -> {
            try {
                synchronized (central) {
                    acao.run();
                }
            } catch (RuntimeException e) {
                mostrarMensagem(e.getMessage());
            }
        });
    }

    private void trocarAlgoritmo() {
        if (mostrandoPainel) {
            return; // o combo só acompanhou a central (ex.: uma simulação trocou o algoritmo)
        }
        String nome = (String) escolhaDoAlgoritmo.getSelectedItem();
        executar(() -> {
            central.setAlgoritmo(algoritmos.get(nome).get());
            mostrarMensagem("Algoritmo trocado para " + nome);
        });
    }

    // leitor de cartão: libera UM pedido a andar restrito
    private void passarCartao() {
        JTextField usuario = new JTextField(12);
        JPasswordField senha = new JPasswordField(12);
        JPanel formulario = new JPanel(new GridLayout(2, 2, 6, 6));
        formulario.add(new JLabel("Usuário:"));
        formulario.add(usuario);
        formulario.add(new JLabel("Senha:"));
        formulario.add(senha);

        int resposta = JOptionPane.showConfirmDialog(janela, formulario, "Passar cartão",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resposta != JOptionPane.OK_OPTION) {
            return;
        }
        String nome = usuario.getText().trim();
        String senhaDigitada = new String(senha.getPassword());
        executar(() -> {
            proxy.autenticar(nome, senhaDigitada);
            mostrarMensagem("Cartão aceito: escolha o andar restrito");
        });
    }

    // a simulação segura a central do começo ao fim: os controles ficam desligados até ela acabar
    private void rodarSimulacao() {
        Simulacao simulacao = simulacoes.get(escolhaDaSimulacao.getSelectedIndex());
        rodandoSimulacao = true;
        atualizarControles();
        executar(() -> {
            try {
                simulacao.executar(this, movimento.getPausaEntrePassosMs());
            } finally {
                SwingUtilities.invokeLater(() -> {
                    rodandoSimulacao = false;
                    atualizarControles();
                });
            }
        });
    }

    // ---------- desenho (thread do Swing) ----------

    private void mostrarPainel(PainelInfo info) {
        if (janela == null) {
            return; // a janela ainda não foi montada
        }
        emEmergencia = info.getStatus().equals("Emergencia");
        quadro.setText(QuadroDoPainel.desenhar(info));
        quadro.setForeground(emEmergencia ? COR_ALERTA : COR_TEXTO_QUADRO);

        mostrarPredio(info);

        mostrandoPainel = true;
        escolhaDoAlgoritmo.setSelectedItem(info.getAlgoritmo());
        mostrandoPainel = false;

        atualizarControles();
    }

    // a cabine aparece no andar atual; andares e botões com pedido ficam destacados
    private void mostrarPredio(PainelInfo info) {
        Set<Integer> andaresPedidos = new HashSet<>();
        Set<Integer> chamadasSubir = new HashSet<>();
        Set<Integer> chamadasDescer = new HashSet<>();
        for (String requisicao : info.getRequisicoes()) { // "8", "3↑", "7↓"
            int andar = Integer.parseInt(requisicao.replaceAll("\\D", ""));
            andaresPedidos.add(andar);
            if (requisicao.contains(Sentido.SUBIR.getSimbolo())) {
                chamadasSubir.add(andar);
            }
            if (requisicao.contains(Sentido.DESCER.getSimbolo())) {
                chamadasDescer.add(andar);
            }
        }

        for (int andar = 0; andar < pocoDoElevador.length; andar++) {
            boolean cabineAqui = andar == info.getAndarAtual();
            pocoDoElevador[andar].setBackground(cabineAqui ? (emEmergencia ? COR_ALERTA : COR_CABINE) : COR_POCO);
            pocoDoElevador[andar].setForeground(Color.WHITE);
            pocoDoElevador[andar].setText(cabineAqui ? (info.isPortaAberta() ? "[ aberta ]" : "[fechada]") : "");

            destacar(numerosDosAndares[andar], andaresPedidos.contains(andar));
            destacar(botoesSubir[andar], chamadasSubir.contains(andar));
            destacar(botoesDescer[andar], chamadasDescer.contains(andar));
        }
    }

    // pedido pendente: texto laranja e em negrito, como o botão aceso de um elevador
    private void destacar(JComponent componente, boolean aceso) {
        if (componente == null) {
            return; // botão que não existe (↓ no térreo, ↑ no último andar)
        }
        componente.setForeground(aceso ? COR_PEDIDO : UIManager.getColor("Label.foreground"));
        componente.setFont(componente.getFont().deriveFont(aceso ? Font.BOLD : Font.PLAIN));
    }

    // na emergência só o "Liberar" funciona; durante a simulação, nada (o roteiro está no comando)
    private void atualizarControles() {
        boolean livre = !emEmergencia && !rodandoSimulacao;
        for (JComponent controle : controlesNormais) {
            controle.setEnabled(livre);
        }
        botaoLiberar.setEnabled(emEmergencia && !rodandoSimulacao);
    }

    private void usarVisualDoSistema() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // sem o visual do sistema, o Swing usa o padrão dele: a janela funciona igual
        }
    }
}
