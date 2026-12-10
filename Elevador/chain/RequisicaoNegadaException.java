package Elevador.chain;

// lançada quando algum elo da corrente recusa a requisição
// a mensagem explica o motivo, pra UI mostrar pro usuário
public class RequisicaoNegadaException extends RuntimeException {

    public RequisicaoNegadaException(String motivo) {
        super(motivo);
    }
}
