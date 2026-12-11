package Elevador.simulacao;

import java.util.ArrayList;
import java.util.List;

import Elevador.CentralElevador;
import Elevador.Sentido;
import Elevador.UI.UIObserver;
import Elevador.comandos.AcionarAlarme;
import Elevador.comandos.ChamarElevador;
import Elevador.comandos.ComandoElevador;
import Elevador.comandos.DesativarAlarme;
import Elevador.comandos.IrParaOAndar;
import Elevador.comandos.PainelComando;
import Elevador.iteradores.AlgoritmoEscalonamento;
import Elevador.proxy.ProxyElevador;

// base de toda simulação: cada cenário só escreve o seu roteiro() usando as ações daqui
// (pedir, rodar, emergencia...), como se alguém estivesse apertando os botões
// os botões usam os mesmos comandos do menu, então passam pelo proxy de verdade
// não imprime nada: tudo vira mensagem pra tela (UIObserver)
public abstract class Simulacao {

    protected final CentralElevador central = CentralElevador.getInstance();
    private final ProxyElevador proxy = ProxyElevador.getInstance();
    private final PainelComando painel = new PainelComando();

    private UIObserver tela;
    private int pausaEntrePassosMs;

    // trajeto desde o último irPara/rodar, pra comparar com o enunciado
    private final List<Integer> trajeto = new ArrayList<>();
    private int andaresPercorridos;

    public abstract String getTitulo();

    // o que a simulação faz, passo a passo
    protected abstract void roteiro();

    // igual pra todas: prepara, roda o roteiro e avisa o fim
    public final void executar(UIObserver tela, int pausaEntrePassosMs) {
        this.tela = tela;
        this.pausaEntrePassosMs = pausaEntrePassosMs;

        // a central é única (Singleton): tira o elevador de uma emergência que tenha ficado
        if (central.getStatus().equals("Emergencia")) {
            central.desativarAlarme();
        }
        zerarTrajeto();

        mensagem("Simulação: " + getTitulo());
        try {
            roteiro();
            mensagem("Fim da simulação.");
        } catch (RuntimeException e) {
            mensagem("Simulação interrompida: " + e.getMessage());
        }
    }

    // ---------- ações usadas nos roteiros ----------

    protected void mensagem(String texto) {
        tela.mostrarMensagem(texto);
        esperar();
    }

    protected void algoritmo(AlgoritmoEscalonamento algoritmo) {
        central.setAlgoritmo(algoritmo);
        mensagem("Algoritmo: " + algoritmo.getClass().getSimpleName());
    }

    // preparação: leva o elevador a um andar, rápido e sem passar pelo proxy
    // (é o técnico posicionando o elevador, não um passageiro)
    protected void irPara(int andar) {
        central.adicionarRequisicao(andar);
        while (central.temPedidoParaAtender()) {
            central.irParaProximoAndar();
        }
        zerarTrajeto();
        mensagem("Preparando: elevador parado no andar " + andar);
    }

    // aperta os botões da cabine; pedido recusado vira aviso e a simulação continua
    protected void pedir(int... andares) {
        for (int andar : andares) {
            apertar(new IrParaOAndar(andar));
        }
        esperar();
    }

    // aperta o botão ↑ ou ↓ do lado de fora, no pavimento
    protected void chamar(int andar, Sentido sentido) {
        apertar(new ChamarElevador(andar, sentido));
        esperar();
    }

    // anda só alguns passos: serve pra fazer um pedido com o elevador no meio do caminho
    protected void andar(int passos) {
        for (int i = 0; i < passos && central.temPedidoParaAtender(); i++) {
            darUmPasso();
            esperar();
        }
    }

    // anda até atender tudo e mostra o trajeto feito
    protected void rodar() {
        while (central.temPedidoParaAtender()) {
            darUmPasso();
            esperar();
        }
        mensagem("Trajeto: " + textoDoTrajeto() + " (" + andaresPercorridos + " andares)");
        zerarTrajeto();
    }

    protected void emergencia() {
        apertar(new AcionarAlarme());
        esperar();
    }

    protected void liberar() {
        apertar(new DesativarAlarme());
        esperar();
    }

    protected void passarCartao(String usuario, String senha) {
        try {
            proxy.autenticar(usuario, senha);
            mensagem("Cartão aceito: " + usuario);
        } catch (RuntimeException e) {
            mensagem(e.getMessage());
        }
    }

    // ---------- apoio ----------

    private void apertar(ComandoElevador comando) {
        try {
            painel.setComando(comando);
            painel.apertarBotao();
        } catch (RuntimeException e) {
            tela.mostrarMensagem(e.getMessage()); // recusa esperada (ex.: andar restrito)
        }
    }

    // anda um passo e anota: andares percorridos e onde o elevador parou
    private void darUmPasso() {
        int andarAntes = central.getAndarAtual();
        boolean estavaParado = central.getStatus().equals("Parado");

        central.irParaProximoAndar();

        andaresPercorridos += Math.abs(central.getAndarAtual() - andarAntes);
        if (!estavaParado && central.getStatus().equals("Parado")) {
            trajeto.add(central.getAndarAtual()); // acabou de chegar num andar
        }
    }

    private void zerarTrajeto() {
        trajeto.clear();
        trajeto.add(central.getAndarAtual()); // ponto de partida
        andaresPercorridos = 0;
    }

    private String textoDoTrajeto() {
        List<String> andares = new ArrayList<>();
        for (Integer andar : trajeto) {
            andares.add(String.valueOf(andar));
        }
        return String.join(" -> ", andares);
    }

    private void esperar() {
        try {
            Thread.sleep(pausaEntrePassosMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
