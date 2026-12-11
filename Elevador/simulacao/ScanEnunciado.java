package Elevador.simulacao;

import Elevador.Sentido;
import Elevador.iteradores.SCAN;

// exemplo do enunciado: parado no 5, chegam os pedidos 1, 8, 3↑ e 7↓
public class ScanEnunciado extends Simulacao {

    @Override
    public String getTitulo() {
        return "SCAN: exemplo do enunciado";
    }

    @Override
    protected void roteiro() {
        irPara(5);
        algoritmo(new SCAN()); // depois do irPara: o SCAN começa subindo a partir do 5
        mensagem("Chegam 1 e 8 (cabine), 3↑ e 7↓ (pavimentos)");
        pedir(1, 8);
        chamar(3, Sentido.SUBIR);
        chamar(7, Sentido.DESCER);
        mensagem("Esperado: 5 -> 7 -> 8 -> 9 -> 3 -> 1 (12 andares)");
        rodar();
    }
}
