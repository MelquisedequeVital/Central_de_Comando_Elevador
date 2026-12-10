package Elevador.proxy;

import Elevador.CentralElevador;
import Elevador.ElevadorInterface;
import Elevador.chain.AutenticacaoElevador;
import Elevador.chain.ElevadorChain;
import Elevador.chain.LimitePeso;

// fica na frente da CentralElevador: os comandos falam com o proxy achando que é a central
// pedidos de andar passam pela corrente (autenticação -> peso) antes de chegar na central real
// porta e alarme passam direto: emergência nunca pode depender de login ou peso
public class ProxyElevador implements ElevadorInterface {

    private static ProxyElevador instancia;

    private final CentralElevador central;
    private final AutenticacaoElevador autenticacao;
    private final ElevadorChain corrente;

    private ProxyElevador(CentralElevador central) {
        this.central = central;
        this.autenticacao = new AutenticacaoElevador();
        this.autenticacao.setProximo(new LimitePeso(central));
        this.corrente = autenticacao; // a corrente começa pela autenticação
    }

    public static ProxyElevador getInstance() {
        if (instancia == null) {
            instancia = new ProxyElevador(CentralElevador.getInstance());
        }
        return instancia;
    }

    // ---------- com verificação ----------

    // lança RequisicaoNegadaException se algum elo da corrente recusar
    @Override
    public void adicionarRequisicao(int andar) {
        corrente.verificar(andar);
        central.adicionarRequisicao(andar);

        if (autenticacao.ehRestrito(andar)) {
            autenticacao.encerrarSessao(); // o "cartão" vale pra um pedido só
        }
    }

    // ---------- passam direto ----------

    @Override
    public void abrirPorta() {
        central.abrirPorta();
    }

    @Override
    public void fecharPorta() {
        central.fecharPorta();
    }

    @Override
    public void notificarAlarme() {
        central.notificarAlarme();
    }

    @Override
    public void desativarAlarme() {
        central.desativarAlarme();
    }

    // ---------- autenticação (mock do leitor de cartão) ----------

    public void cadastrarUsuario(String nome, String senha) {
        autenticacao.cadastrarUsuario(nome, senha);
    }

    public void restringirAndar(int andar) {
        autenticacao.restringirAndar(andar);
    }

    public void autenticar(String nome, String senha) {
        autenticacao.autenticar(nome, senha);
    }

    public void encerrarSessao() {
        autenticacao.encerrarSessao();
    }

    public boolean estaAutenticado() {
        return autenticacao.estaAutenticado();
    }

    public String getUsuarioAutenticado() {
        return autenticacao.getUsuarioAutenticado();
    }
}
