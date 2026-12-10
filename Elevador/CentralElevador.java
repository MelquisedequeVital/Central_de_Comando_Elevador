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

    private CentralElevador(int ultimoAndar, int capacidadeMaximaKg) {
        this.elevador = new ElevadorContexto(ultimoAndar, capacidadeMaximaKg);
    }

    // ---------- singleton ----------

    // chamado uma vez no início: andares e capacidade não mudam depois (enunciado)
    public static CentralElevador iniciar(int ultimoAndar, int capacidadeMaximaKg) {
        if (instancia != null) {
            throw new IllegalStateException("A central já foi iniciada");
        }
        instancia = new CentralElevador(ultimoAndar, capacidadeMaximaKg);
        return instancia;
    }

    public static CentralElevador getInstance() {
        if (instancia == null) {
            throw new IllegalStateException("Chame CentralElevador.iniciar(ultimoAndar, capacidadeMaximaKg) antes de usar a central");
        }
        return instancia;
    }

    // ---------- movimento ----------

    // um "tique" da simulação: o elevador anda (ou decide pra onde ir) e a UI é avisada
    public void irParaProximoAndar() {
        elevador.irParaProximoAndar();
        notificarUI();
    }

    // ainda tem algo pra fazer? (pedidos pendentes ou elevador em movimento)
    // travado em emergência ou parado com excesso de peso não conta: ele não vai andar
    public boolean temTrabalho() {
        if (elevador.estaEmEmergencia()) {
            return false;
        }
        if (elevador.estaParado() && elevador.excedeuPeso()) {
            return false; // não sai enquanto alguém não descer
        }
        return elevador.temRequisicoes() || !elevador.estaParado();
    }

    @Override
    public void adicionarRequisicao(int andar) {
        elevador.adicionarRequisicao(andar);
        notificarUI();
    }

    // ex.: central.setAlgoritmo(new SSTF())
    // a central entrega o contexto pro algoritmo, assim quem está de fora não precisa conhecê-lo
    public void setAlgoritmo(AlgoritmoEscalonamento algoritmo) {
        algoritmo.setContexto(elevador);
        elevador.setAlgoritmo(algoritmo);
    }

    // ---------- peso (mock do sensor de carga) ----------

    public void entrarPeso(int kg) {
        elevador.entrarPeso(kg);
        notificarUI();
    }

    public void sairPeso(int kg) {
        elevador.sairPeso(kg);
        notificarUI();
    }

    public boolean excedeuPeso() {
        return elevador.excedeuPeso();
    }

    public int getPesoAtual() {
        return elevador.getPesoAtual();
    }

    public int getCapacidadeMaxima() {
        return elevador.getCapacidadeMaxima();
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
        }
        notificarUI();
    }

    @Override
    public void desativarAlarme() {
        for (SistemaDeAlarme alarme : alarmes) {
            alarme.desativarAlarme();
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
                elevador.getRequisicoes(),
                elevador.isPortaAberta(),
                elevador.getPesoAtual(),
                elevador.getCapacidadeMaxima(),
                alarmesAtivos);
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
