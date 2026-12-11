package Elevador;

import Elevador.UI.Menu;
import Elevador.UI.MenuConsole;
import Elevador.alarmes.Alarme;
import Elevador.alarmes.LampadaAlerta;
import Elevador.alarmes.TravaDeSeguranca;
import Elevador.iteradores.SCAN;
import Elevador.iteradores.SSTF;
import Elevador.proxy.ProxyElevador;

public class Main {

    public static void main(String[] args) {
        // 1) central primeiro: todo o resto depende dela
        CentralElevador central = CentralElevador.iniciar(9); // térreo + 9 andares
        central.setAlgoritmo(new SSTF());

        // 2) observadores do botão de emergência
        central.addAlarme(new Alarme());
        central.addAlarme(new LampadaAlerta());
        central.addAlarme(new TravaDeSeguranca());

        // 3) controle de acesso (mock do leitor de cartão)
        ProxyElevador proxy = ProxyElevador.getInstance();
        proxy.cadastrarUsuario("joao", "1234");
        proxy.restringirAndar(9); // cobertura

        // 4) controlador de movimento: anda um andar a cada 1,2 s enquanto houver pedido
        ControladorDeMovimentoElevador movimento = new ControladorDeMovimentoElevador(central, 1200);

        // 5) interface: trocar aqui por outra implementação de Menu (ex.: Swing) sem mexer no resto
        Menu ui = new MenuConsole(movimento);
        central.addUIObserver(ui);
        ui.iniciar();
    }
}
