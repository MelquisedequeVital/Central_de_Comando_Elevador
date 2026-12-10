package Elevador.chain;

import Elevador.CentralElevador;

// recusa novos pedidos enquanto o sensor de carga indicar excesso de peso
public class LimitePeso extends ElevadorChain {

    private final CentralElevador central;

    public LimitePeso(CentralElevador central) {
        this.central = central;
    }

    @Override
    protected void checar(int andar) {
        if (central.excedeuPeso()) {
            throw new RequisicaoNegadaException("Peso máximo excedido (" + central.getPesoAtual()
                    + " de " + central.getCapacidadeMaxima() + " kg): alguém precisa sair");
        }
    }
}
