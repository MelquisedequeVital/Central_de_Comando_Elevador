package Elevador.proxy;

// lançada pelo proxy quando recusa um pedido (andar restrito sem cartão, senha errada)
// a mensagem explica o motivo, pra UI mostrar pro usuário
public class RequisicaoNegadaException extends RuntimeException {

    public RequisicaoNegadaException(String motivo) {
        super(motivo);
    }
}
