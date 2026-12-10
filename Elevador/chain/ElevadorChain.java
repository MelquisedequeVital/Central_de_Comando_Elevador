package Elevador.chain;

// um elo da corrente de verificação: faz a sua checagem e, se passar, chama o próximo
// se algum elo recusar, lança RequisicaoNegadaException e a corrente para ali
public abstract class ElevadorChain {

    private ElevadorChain proximo;

    // devolve o próximo pra poder encadear: autenticacao.setProximo(peso).setProximo(...)
    public ElevadorChain setProximo(ElevadorChain proximo) {
        this.proximo = proximo;
        return proximo;
    }

    public void verificar(int andar) {
        checar(andar);
        if (proximo != null) {
            proximo.verificar(andar);
        }
    }

    // a checagem de cada elo
    protected abstract void checar(int andar);
}
