package Elevador.simulacao;

import Elevador.iteradores.FCFS;
import Elevador.iteradores.SSTF;

// o algoritmo é trocado com o programa rodando, sem mexer na central
public class TrocaDeAlgoritmo extends Simulacao {

    @Override
    public String getTitulo() {
        return "Troca de algoritmo em execução (FCFS -> SSTF)";
    }

    @Override
    protected void roteiro() {
        irPara(5);
        algoritmo(new FCFS());
        mensagem("Pedidos 8, 3, 1 e 7 com FCFS: o primeiro a chegar é o 8");
        pedir(8, 3, 1, 7);
        andar(4); // decide e sobe 6, 7, 8
        mensagem("Chegou no 8. Agora a central passa a usar SSTF, com os pedidos 3, 1 e 7 ainda na lista");
        algoritmo(new SSTF());
        mensagem("Do 8, o mais próximo é o 7. Esperado: 5 -> 8 -> 7 -> 3 -> 1 (10 andares)");
        rodar();
    }
}
