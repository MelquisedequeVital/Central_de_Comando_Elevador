package Elevador.simulacao;

import Elevador.iteradores.SCAN;

// o SCAN só inverte o sentido quando chega no extremo do prédio (último andar ou térreo)
public class ScanNosExtremos extends Simulacao {

    @Override
    public String getTitulo() {
        return "SCAN nos extremos: inverte no último andar e no térreo";
    }

    @Override
    protected void roteiro() {
        irPara(9);
        algoritmo(new SCAN());
        mensagem("No último andar, subindo, chegam pedidos só abaixo: 4, 1 e 0");
        pedir(4, 1, 0);
        mensagem("Já está no extremo: inverte na hora e desce. Esperado: 9 -> 4 -> 1 -> 0 (9 andares)");
        rodar();

        mensagem("Agora no térreo, descendo, chegam pedidos acima: 3 e 8");
        pedir(3, 8);
        mensagem("Extremo de baixo: inverte e sobe. Esperado: 0 -> 3 -> 8 (8 andares)");
        rodar();
    }
}
