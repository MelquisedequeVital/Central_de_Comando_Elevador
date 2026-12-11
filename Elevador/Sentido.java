package Elevador;

// sentido escolhido por quem chama o elevador de fora, no botão do pavimento (↑ ou ↓)
public enum Sentido {
    SUBIR("↑"),
    DESCER("↓");

    private final String simbolo;

    Sentido(String simbolo) {
        this.simbolo = simbolo;
    }

    // como aparece no painel: 3↑, 7↓
    public String getSimbolo() {
        return simbolo;
    }
}
