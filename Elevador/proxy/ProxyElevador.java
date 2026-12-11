package Elevador.proxy;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import Elevador.CentralElevador;
import Elevador.ElevadorInterface;
import Elevador.Sentido;

// fica na frente da CentralElevador: os comandos falam com o proxy achando que é a central
// o proxy controla o acesso: andares restritos só com cartão (mock: nome e senha)
// porta e alarme passam direto: emergência nunca pode depender de login
public class ProxyElevador implements ElevadorInterface {

    private static ProxyElevador instancia;

    private final CentralElevador central;
    private final Map<String, String> usuarios = new HashMap<>(); // nome -> senha
    private final Set<Integer> andaresRestritos = new HashSet<>();
    private boolean cartaoPassado = false; // vale pra UM pedido a andar restrito

    private ProxyElevador(CentralElevador central) {
        this.central = central;
    }

    public static ProxyElevador getInstance() {
        if (instancia == null) {
            instancia = new ProxyElevador(CentralElevador.getInstance());
        }
        return instancia;
    }

    // ---------- configuração ----------

    public void cadastrarUsuario(String nome, String senha) {
        usuarios.put(nome, senha);
    }

    public void restringirAndar(int andar) {
        andaresRestritos.add(andar);
    }

    // ---------- leitor de cartão ----------

    public void autenticar(String nome, String senha) {
        String senhaCadastrada = usuarios.get(nome);
        if (senhaCadastrada == null || !senhaCadastrada.equals(senha)) {
            throw new RequisicaoNegadaException("Usuário ou senha inválidos");
        }
        cartaoPassado = true;
    }

    // ---------- com verificação ----------

    @Override
    public void adicionarRequisicao(int andar) {
        boolean restrito = andaresRestritos.contains(andar);
        if (restrito && !cartaoPassado) {
            throw new RequisicaoNegadaException("O andar " + andar + " é restrito: passe o cartão primeiro");
        }
        central.adicionarRequisicao(andar);
        if (restrito) {
            cartaoPassado = false; // usou o cartão: o próximo andar restrito pede de novo
        }
    }

    // ---------- passam direto ----------

    // chamar o elevador até o andar não pede cartão: quem está na cobertura precisa poder descer
    // (o cartão controla quem ENTRA no andar restrito pela cabine, não quem sai dele)
    @Override
    public void chamarElevador(int andar, Sentido sentido) {
        central.chamarElevador(andar, sentido);
    }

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
}
