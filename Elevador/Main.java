package Elevador;

import Elevador.UI.Menu;
import Elevador.UI.MenuConsole;
import Elevador.alarmes.Alarme;
import Elevador.alarmes.LampadaAlerta;
import Elevador.alarmes.TravaDeSeguranca;
import Elevador.iteradores.SCAN;
import Elevador.proxy.ProxyElevador;

public class Main {

    public static void main(String[] args) {
        // 1) central primeiro: todo o resto depende dela
        CentralElevador central = CentralElevador.iniciar(10, 600); // térreo + 9 andares, 600 kg
        central.setAlgoritmo(new SCAN());

        // 2) observadores do botão de emergência
        central.addAlarme(new Alarme());
        central.addAlarme(new LampadaAlerta());
        central.addAlarme(new TravaDeSeguranca());

        // 3) controle de acesso (mock do leitor de cartão)
        ProxyElevador proxy = ProxyElevador.getInstance();
        proxy.cadastrarUsuario("joao", "1234");
        proxy.cadastrarUsuario("maria", "1234");
        proxy.restringirAndar(8); // andares residenciais e restritos a moradores
        proxy.restringirAndar(9);
        proxy.restringirAndar(10);

        // 4) interface: trocar aqui por outra implementação de Menu (ex.: Swing) sem
        // mexer no resto
        Menu ui = new MenuConsole();
        central.addUIObserver(ui);
        ui.iniciar();
    }
}
