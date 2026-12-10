package Elevador.comandos;

public class FecharPorta extends ComandoElevador {
    @Override
    public void executar() {
        central.fecharPorta();
    }
}
// mudei pq no padrão, os comandos nao devem executar a ação, só repassam pra central.
