package Elevador.simulacao;

import Elevador.iteradores.SCAN;

// botão de emergência no meio da viagem: os três observadores reagem e a trava segura o elevador
public class EmergenciaNoCaminho extends Simulacao {

    @Override
    public String getTitulo() {
        return "Emergência no meio da viagem (alarmes e trava)";
    }

    @Override
    protected void roteiro() {
        irPara(0);
        algoritmo(new SCAN());
        mensagem("Pedido para o 7");
        pedir(7);
        andar(4); // decide e sobe 1, 2, 3

        mensagem("No andar 3, alguém aperta o botão de emergência");
        emergencia();
        mensagem("Alarme e lâmpada acendem; a trava prende o elevador no 3 com a porta aberta");

        mensagem("Durante a emergência pedem o 5: o pedido entra na lista, mas o elevador não anda");
        pedir(5);
        andar(3);

        mensagem("O técnico libera o elevador: os alarmes apagam e os pedidos são retomados");
        liberar();
        mensagem("Esperado: 0 -> 5 -> 7 (para no 5 no caminho)");
        rodar();
    }
}
