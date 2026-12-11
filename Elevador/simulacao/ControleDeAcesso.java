package Elevador.simulacao;

import Elevador.iteradores.SCAN;

// o proxy na frente da central: o andar 9 (cobertura) só com cartão, e o cartão vale um pedido
public class ControleDeAcesso extends Simulacao {

    @Override
    public String getTitulo() {
        return "Controle de acesso: andar restrito com cartão (proxy)";
    }

    @Override
    protected void roteiro() {
        irPara(0);
        algoritmo(new SCAN());

        mensagem("Pedido para a cobertura (9) sem cartão");
        pedir(9);

        mensagem("Cartão com senha errada");
        passarCartao("joao", "0000");

        mensagem("Cartão certo: libera um pedido para andar restrito");
        passarCartao("joao", "1234");
        pedir(9);
        rodar();

        mensagem("Desce ao 4 e pede a cobertura de novo: o cartão já foi usado");
        pedir(4);
        rodar();
        pedir(9);

        mensagem("Andares comuns e o botão de emergência não pedem cartão");
        pedir(2);
        emergencia();
        liberar();
        rodar();
    }
}
