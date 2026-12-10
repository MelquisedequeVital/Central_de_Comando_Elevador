package Elevador.UI;

import Elevador.CentralElevador;
import Elevador.chain.RequisicaoNegadaException;
import Elevador.comandos.ComandoElevador;
import Elevador.comandos.PainelComando;
import Elevador.iteradores.AlgoritmoEscalonamento;
import Elevador.proxy.ProxyElevador;

// base de qualquer menu (console, Swing...): o que é igual em todos fica aqui
// cada menu concreto só decide COMO mostrar (atualizaInterface/mostrarMensagem) e COMO rodar (iniciar)
public abstract class Menu implements UIObserver {

    // segurança caso algo impeça o elevador de terminar (não deveria acontecer)
    private static final int LIMITE_DE_PASSOS = 500;

    protected final CentralElevador central;
    protected final ProxyElevador proxy;
    private final PainelComando painel;

    // precisa ser criado depois de CentralElevador.iniciar(...)
    protected Menu() {
        this.central = CentralElevador.getInstance();
        this.proxy = ProxyElevador.getInstance();
        this.painel = new PainelComando();
    }

    // cada menu decide como roda (loop de leitura no console, janela no Swing...)
    public abstract void iniciar();

    // ---------- ações (iguais pra qualquer menu) ----------

    // todo botão passa por aqui: se o pedido for negado, vira mensagem na tela
    protected void apertar(ComandoElevador comando) {
        try {
            painel.setComando(comando);
            painel.apertarBotao();
        } catch (RequisicaoNegadaException | IllegalArgumentException | IllegalStateException e) {
            mostrarMensagem(e.getMessage());
        }
    }

    protected void autenticar(String nome, String senha) {
        try {
            proxy.autenticar(nome, senha);
            mostrarMensagem("Cartão aceito: " + nome);
        } catch (RequisicaoNegadaException e) {
            mostrarMensagem(e.getMessage());
        }
    }

    protected void entrarPeso(int kg) {
        try {
            central.entrarPeso(kg);
        } catch (IllegalArgumentException e) {
            mostrarMensagem(e.getMessage());
        }
    }

    protected void sairPeso(int kg) {
        try {
            central.sairPeso(kg);
        } catch (IllegalArgumentException e) {
            mostrarMensagem(e.getMessage());
        }
    }

    protected void trocarAlgoritmo(AlgoritmoEscalonamento algoritmo) {
        central.setAlgoritmo(algoritmo);
        mostrarMensagem("Algoritmo de escalonamento: " + algoritmo.getClass().getSimpleName());
    }

    // ---------- relógio da simulação ----------

    protected void avancarUmPasso() {
        central.irParaProximoAndar();
    }

    protected void executarAteParar() {
        int passos = 0;
        while (central.temTrabalho() && passos < LIMITE_DE_PASSOS) {
            central.irParaProximoAndar();
            passos++;
        }
        if (passos == LIMITE_DE_PASSOS) {
            mostrarMensagem("Simulação interrompida após " + LIMITE_DE_PASSOS + " passos");
        }
    }
}
