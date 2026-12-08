package Elevador.comandos;

public class AcionarAlarme implements ComandoElevador {
    public void executar() {
        acionarAlarme();
    }

    public void acionarAlarme() {
        System.out.println("Acionando alarme");
    }
}
