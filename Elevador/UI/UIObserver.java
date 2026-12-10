package Elevador.UI;

// contrato de qualquer interface do elevador (console, Swing, ...)
// a central só conhece esta interface, nunca a implementação concreta
public interface UIObserver {

    // chamado pela central sempre que algo muda (andar, estado, porta, peso, alarmes...)
    void atualizaInterface(PainelInfo info);

    // avisos pro usuário: pedido negado, senha errada, andar inválido...
    void mostrarMensagem(String mensagem);
}
