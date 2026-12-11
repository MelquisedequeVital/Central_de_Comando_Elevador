package Elevador.simulacao;

import Elevador.Sentido;
import Elevador.iteradores.SCAN;

// pedidos "estranhos": o próprio andar, botão repetido e andar que não existe
public class CasosLimite extends Simulacao {

    @Override
    public String getTitulo() {
        return "Casos limite: mesmo andar, botão repetido, andar e botão inexistentes";
    }

    @Override
    protected void roteiro() {
        irPara(4);
        algoritmo(new SCAN());

        mensagem("Pedido para o andar onde o elevador já está: ele não anda, só abre a porta");
        pedir(4);
        rodar();

        mensagem("Botão do 7 apertado três vezes: entra uma vez só na lista");
        pedir(7, 7, 7);
        rodar();

        mensagem("Andares que não existem (10 e -1): o pedido é recusado com aviso");
        pedir(10, -1);
        mensagem("Térreo não tem botão de descer e o último andar não tem botão de subir");
        chamar(0, Sentido.DESCER);
        chamar(9, Sentido.SUBIR);
        mensagem("A lista continua vazia e o elevador fica parado no 7");
    }
}
