package Elevador.UI;

import java.util.Collections;
import java.util.List;

// "foto" do elevador num instante, montada pela central e entregue à UI
// só leitura: a UI mostra os dados sem ter acesso à central nem ao contexto
public final class PainelInfo {

    private final int andarAtual;
    private final int ultimoAndar;
    private final String status;              // "Parado", "Subindo", "Descendo", "Emergencia"
    private final List<String> requisicoes;   // já no formato do painel: 8, 3↑, 7↓
    private final boolean portaAberta;
    private final List<String> alarmesAtivos; // nomes dos dispositivos ligados
    private final String algoritmo;           // "FCFS", "SSTF", "SCAN"

    public PainelInfo(int andarAtual, int ultimoAndar, String status, List<String> requisicoes,
            boolean portaAberta, List<String> alarmesAtivos, String algoritmo) {
        this.andarAtual = andarAtual;
        this.ultimoAndar = ultimoAndar;
        this.status = status;
        this.requisicoes = List.copyOf(requisicoes);     // cópia: a foto não muda depois
        this.portaAberta = portaAberta;
        this.alarmesAtivos = List.copyOf(alarmesAtivos);
        this.algoritmo = algoritmo;
    }

    public int getAndarAtual() { return andarAtual; }
    public int getUltimoAndar() { return ultimoAndar; }
    public String getStatus() { return status; }
    public List<String> getRequisicoes() { return Collections.unmodifiableList(requisicoes); }
    public boolean isPortaAberta() { return portaAberta; }
    public List<String> getAlarmesAtivos() { return Collections.unmodifiableList(alarmesAtivos); }
    public String getAlgoritmo() { return algoritmo; }
    public boolean emAlarme() { return !alarmesAtivos.isEmpty(); }
}
