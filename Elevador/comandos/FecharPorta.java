package Elevador.comandos;

import Elevador.CentralElevador;

    public class FecharPorta implements ComandoElevador {
        @Override
        public void executar() {
            CentralElevador.getInstance().fecharPorta();
        }

}
// mudei pq no padrão, os comandos nao devem executar a ação, só repassam pra central.