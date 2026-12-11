package Elevador.simulacao;

import Elevador.iteradores.FCFS;

// exemplo do enunciado: parado no 5, chegam os pedidos 8, 3, 1 e 7 (nessa ordem)
public class FcfsEnunciado extends Simulacao {

    @Override
    public String getTitulo() {
        return "FCFS: exemplo do enunciado";
    }

    @Override
    protected void roteiro() {
        irPara(5);
        algoritmo(new FCFS());
        mensagem("Chegam os pedidos 8, 3, 1 e 7: o FCFS atende na ordem de chegada");
        pedir(8, 3, 1, 7);
        mensagem("Esperado: 5 -> 8 -> 3 -> 1 -> 7 (16 andares). Passa pelo 7 sem parar");
        rodar();
    }
}
