package Elevador.simulacao;

import Elevador.Sentido;
import Elevador.iteradores.SSTF;

// exemplo do enunciado: parado no 5, chegam os pedidos 1, 8, 3↑ e 7↓
public class SstfEnunciado extends Simulacao {

    @Override
    public String getTitulo() {
        return "SSTF: exemplo do enunciado (com empate)";
    }

    @Override
    protected void roteiro() {
        irPara(5);
        algoritmo(new SSTF());
        mensagem("Chegam 1 e 8 (cabine), 3↑ e 7↓ (pavimentos): o SSTF sempre vai ao mais próximo");
        pedir(1, 8);
        chamar(3, Sentido.SUBIR);
        chamar(7, Sentido.DESCER);
        mensagem("Do 5, o 3 e o 7 estão à mesma distância (2): no empate, ele prefere subir");
        mensagem("Esperado: 5 -> 7 -> 8 -> 3 -> 1 (10 andares)");
        rodar();
    }
}
