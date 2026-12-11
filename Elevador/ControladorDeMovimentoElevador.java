package Elevador;

// controla o movimento do elevador: uma thread em segundo plano que, se tiver pedido, anda um passo e espera
// fica fora da tela pra qualquer interface (console, Swing...) usar o mesmo controlador
//
// a tela também mexe na central (botões), em outra thread: por isso cada passo do controlador
// fica dentro de synchronized (central), e quem aperta botão deve fazer o mesmo
public class ControladorDeMovimentoElevador {

    private final CentralElevador central;
    private final int pausaEntrePassosMs;
    private Thread thread;

    public ControladorDeMovimentoElevador(CentralElevador central, int pausaEntrePassosMs) {
        if (pausaEntrePassosMs <= 0) {
            throw new IllegalArgumentException("A pausa entre os passos precisa ser maior que zero");
        }
        this.central = central;
        this.pausaEntrePassosMs = pausaEntrePassosMs;
    }

    // daemon = termina sozinho quando o programa principal acaba
    public synchronized void ligar() {
        if (thread != null) {
            throw new IllegalStateException("O controlador de movimento já está ligado");
        }
        thread = new Thread(this::funcionar, "controlador-de-movimento");
        thread.setDaemon(true);
        thread.start();
    }

    public synchronized void desligar() {
        if (thread != null) {
            thread.interrupt();
            thread = null;
        }
    }

    // as simulações usam a mesma pausa, pra andar no mesmo ritmo do elevador
    public int getPausaEntrePassosMs() {
        return pausaEntrePassosMs;
    }

    private void funcionar() {
        while (!Thread.currentThread().isInterrupted()) {
            synchronized (central) {
                if (central.temPedidoParaAtender()) {
                    central.irParaProximoAndar();
                }
            }
            esperar(); // fora do synchronized: enquanto o controlador espera, a tela pode apertar botões
        }
    }

    private void esperar() {
        try {
            Thread.sleep(pausaEntrePassosMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // desligar() acorda o controlador e encerra o laço
        }
    }
}
