package Elevador.simulacao;

import Elevador.iteradores.SCAN;

// exemplo do enunciado: parado no 5, chegam os pedidos 8, 3, 1 e 7
public class ScanEnunciado extends Simulacao {

    @Override
    public String getTitulo() {
        return "SCAN: exemplo do enunciado";
    }

    @Override
    protected void roteiro() {
        irPara(5);
        algoritmo(new SCAN()); // depois do irPara: o SCAN começa subindo a partir do 5
        mensagem("Chegam os pedidos 8, 3, 1 e 7");
        pedir(8, 3, 1, 7);
        mensagem("Esperado: 5 -> 7 -> 8 -> 9 -> 3 -> 1 (12 andares)");
        rodar();
    }
}
