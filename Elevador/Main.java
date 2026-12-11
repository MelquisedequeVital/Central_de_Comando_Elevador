package Elevador;

import java.awt.GraphicsEnvironment;

import Elevador.UI.Menu;
import Elevador.UI.MenuConsole;
import Elevador.UI.MenuSwing;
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

        // 5) interface: janela Swing ou console, sem mexer no resto (as duas implementam Menu)
        Menu ui = escolherInterface(args, movimento);
        central.addUIObserver(ui);
        ui.iniciar();
    }

    // padrão: janela Swing. Com o argumento "console" (ou sem tela gráfica, ex.: servidor), o console
    private static Menu escolherInterface(String[] args, ControladorDeMovimentoElevador movimento) {
        boolean pediuConsole = args.length > 0 && args[0].equalsIgnoreCase("console");
        if (pediuConsole || GraphicsEnvironment.isHeadless()) {
            return new MenuConsole(movimento);
        }
        return new MenuSwing(movimento);
    }
}
