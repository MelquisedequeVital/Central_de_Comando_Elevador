package Elevador.chain;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

// mock de um leitor de cartão: andares restritos só podem ser pedidos depois de autenticar
// a autenticação vale pra UM pedido a andar restrito (como passar o cartão), depois é encerrada
public class AutenticacaoElevador extends ElevadorChain {

    private final Map<String, String> usuarios = new HashMap<>(); // nome -> senha
    private final Set<Integer> andaresRestritos = new HashSet<>();
    private String usuarioAutenticado; // null = ninguém passou o cartão

    // ---------- configuração ----------

    public void cadastrarUsuario(String nome, String senha) {
        usuarios.put(nome, senha);
    }

    public void restringirAndar(int andar) {
        andaresRestritos.add(andar);
    }

    // ---------- sessão ----------

    public void autenticar(String nome, String senha) {
        String senhaCadastrada = usuarios.get(nome);
        if (senhaCadastrada == null || !senhaCadastrada.equals(senha)) {
            throw new RequisicaoNegadaException("Usuário ou senha inválidos");
        }
        usuarioAutenticado = nome;
    }

    public void encerrarSessao() {
        usuarioAutenticado = null;
    }

    public boolean estaAutenticado() {
        return usuarioAutenticado != null;
    }

    public String getUsuarioAutenticado() {
        return usuarioAutenticado;
    }

    public boolean ehRestrito(int andar) {
        return andaresRestritos.contains(andar);
    }

    // ---------- elo da corrente ----------

    @Override
    protected void checar(int andar) {
        if (ehRestrito(andar) && !estaAutenticado()) {
            throw new RequisicaoNegadaException("O andar " + andar + " é restrito: autentique-se primeiro");
        }
    }
}
