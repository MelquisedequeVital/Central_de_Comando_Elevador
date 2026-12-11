package Elevador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import Elevador.UI.PainelInfo;
import Elevador.UI.UIObserver;
import Elevador.alarmes.SistemaDeAlarme;
import Elevador.estados.ElevadorContexto;
import Elevador.iteradores.AlgoritmoEscalonamento;

public class CentralElevador implements ElevadorInterface {

    private static CentralElevador instancia;

    private final ElevadorContexto elevador;
    private final List<UIObserver> uiObservadores = new ArrayList<>();
    private final List<SistemaDeAlarme> alarmes = new ArrayList<>();

    private CentralElevador(int ultimoAndar) {
        this.elevador = new ElevadorContexto(ultimoAndar);
    }

    // ---------- singleton ----------

    // chamado uma vez no início: a quantidade de andares não muda depois (enunciado)
    public static CentralElevador iniciar(int ultimoAndar) {
        if (instancia != null) {
            throw new IllegalStateException("A central já foi iniciada");
        }
        instancia = new CentralElevador(ultimoAndar);
        return instancia;
    }

    public static CentralElevador getInstance() {
        if (instancia == null) {
            throw new IllegalStateException("Chame CentralElevador.iniciar(ultimoAndar) antes de usar a central");
        }
        return instancia;
    }

    // ---------- movimento ----------

    // um "tique" da simulação: o elevador anda (ou decide pra onde ir) e a UI é avisada
    public void irParaProximoAndar() {
        elevador.irParaProximoAndar();
        notificarUI();
    }

    // existe algum pedido que o elevador consegue atender agora?
    // (o andar de destino só sai da lista quando ele chega, então "andando" = "tem pedido na lista")
    public boolean temPedidoParaAtender() {
        if (elevador.estaEmEmergencia()) {
            return false; // travado: não anda até o técnico liberar
        }
        return elevador.temRequisicoes();
    }

    @Override
    public void adicionarRequisicao(int andar) {
        elevador.adicionarRequisicao(andar);
        notificarUI();
    }

    @Override
    public void chamarElevador(int andar, Sentido sentido) {
        elevador.adicionarChamada(andar, sentido);
        notificarUI();
    }

    // ex.: central.setAlgoritmo(new SSTF())
    // a central entrega o contexto pro algoritmo, assim quem está de fora não precisa conhecê-lo
    public void setAlgoritmo(AlgoritmoEscalonamento algoritmo) {
        algoritmo.setContexto(elevador);
        elevador.setAlgoritmo(algoritmo);
        notificarUI(); // o painel mostra o algoritmo em uso
    }

    // ---------- porta ----------

    @Override
    public void abrirPorta() {
        elevador.abrirPorta();
        notificarUI();
    }

    @Override
    public void fecharPorta() {
        elevador.fecharPorta();
        notificarUI();
    }

    // ---------- alarmes ----------

    public void addAlarme(SistemaDeAlarme alarme) {
        this.alarmes.add(alarme);
    }

    // botão de emergência: avisa todos os observadores (alarme, lâmpada, trava)
    @Override
    public void notificarAlarme() {
        for (SistemaDeAlarme alarme : alarmes) {
            alarme.acionarAlarme();
            avisarUI(alarme.getAvisoAcionado());
        }
        notificarUI();
    }

    @Override
    public void desativarAlarme() {
        for (SistemaDeAlarme alarme : alarmes) {
            alarme.desativarAlarme();
            avisarUI(alarme.getAvisoDesativado());
        }
        notificarUI();
    }

    // chamados pela TravaDeSeguranca
    public void travarElevador() {
        elevador.travar();
    }

    public void destravarElevador() {
        elevador.destravar();
    }

    // pra UI mostrar quais dispositivos estão ligados
    public List<SistemaDeAlarme> getAlarmes() {
        return Collections.unmodifiableList(alarmes);
    }

    // ---------- UI (observer) ----------

    public void addUIObserver(UIObserver observador) {
        this.uiObservadores.add(observador);
    }

    // monta a "foto" do elevador e entrega pra todas as UIs registradas
    public void notificarUI() {
        PainelInfo info = criarPainelInfo();
        for (UIObserver observador : uiObservadores) {
            observador.atualizaInterface(info);
        }
    }

    // aviso de texto pra todas as UIs (ex.: cada alarme dizendo que ligou)
    private void avisarUI(String mensagem) {
        for (UIObserver observador : uiObservadores) {
            observador.mostrarMensagem(mensagem);
        }
    }

    private PainelInfo criarPainelInfo() {
        List<String> alarmesAtivos = new ArrayList<>();
        for (SistemaDeAlarme alarme : alarmes) {
            if (alarme.isAtivo()) {
                alarmesAtivos.add(alarme.getClass().getSimpleName());
            }
        }
        return new PainelInfo(
                elevador.getAndarAtual(),
                elevador.getUltimoAndar(),
                getStatus(),
                rotulosDasRequisicoes(),
                elevador.isPortaAberta(),
                alarmesAtivos,
                elevador.getNomeAlgoritmo());
    }

    // como cada pedido aparece no painel: "8" (cabine), "3↑" e "7↓" (chamadas nos pavimentos)
    private List<String> rotulosDasRequisicoes() {
        List<String> rotulos = new ArrayList<>();
        for (Integer andar : elevador.getRequisicoes()) {
            String rotulo = String.valueOf(andar);
            for (Sentido sentido : elevador.getSentidosChamados(andar)) {
                rotulo += sentido.getSimbolo();
            }
            rotulos.add(rotulo);
        }
        return rotulos;
    }

    // ---------- leitura (para a UI montar o painel) ----------

    public int getAndarAtual() {
        return elevador.getAndarAtual();
    }

    public int getUltimoAndar() {
        return elevador.getUltimoAndar();
    }

    public List<Integer> getRequisicoes() {
        return elevador.getRequisicoes();
    }

    public String getStatus() {
        return elevador.getEstado().getClass().getSimpleName(); // "Parado", "Subindo", "Descendo", "Emergencia"
    }

    public boolean isPortaAberta() {
        return elevador.isPortaAberta();
    }
}
