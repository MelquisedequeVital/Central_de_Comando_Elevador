package Elevador.comandos;

import Elevador.Sentido;

// botão ↑/↓ que fica no pavimento, do lado de fora do elevador
public class ChamarElevador extends ComandoElevador {

    private final int andar;
    private final Sentido sentido;

    public ChamarElevador(int andar, Sentido sentido) {
        this.andar = andar;
        this.sentido = sentido;
    }

    @Override
    public void executar() {
        central.chamarElevador(andar, sentido);
    }
}
