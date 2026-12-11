package Elevador.UI;

// qualquer interface do elevador (console, Swing...) recebe as atualizações da central (UIObserver)
// e sabe se iniciar. Pra trocar a interface, basta criar outra classe que implementa Menu
public interface Menu extends UIObserver {

    void iniciar();
}
