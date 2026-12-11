package Elevador.simulacao;

import Elevador.iteradores.AlgoritmoEscalonamento;
import Elevador.iteradores.FCFS;
import Elevador.iteradores.SCAN;
import Elevador.iteradores.SSTF;

// o mesmo pedido feito com o elevador andando, nos três algoritmos:
// indo do térreo para o 6, alguém pede o 3 quando ele passa pelo 1
public class PedidoNoCaminho extends Simulacao {

    @Override
    public String getTitulo() {
        return "Pedido com o elevador andando (FCFS x SSTF x SCAN)";
    }

    @Override
    protected void roteiro() {
        testar(new FCFS(), "0 -> 6 -> 3 (o 6 chegou primeiro, então passa pelo 3)");
        testar(new SSTF(), "0 -> 3 -> 6 (para no 3, que está no caminho)");
        testar(new SCAN(), "0 -> 3 -> 6 (para no 3, que está no caminho)");
    }

    private void testar(AlgoritmoEscalonamento algoritmo, String esperado) {
        irPara(0);
        algoritmo(algoritmo);
        mensagem("Pedido para o 6");
        pedir(6);
        andar(2); // decide e sobe até o 1
        mensagem("No andar 1, alguém pede o 3");
        pedir(3);
        mensagem("Esperado: " + esperado);
        rodar();
    }
}
