package Elevador;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import Elevador.UI.UIObserver;
import Elevador.alarmes.SistemaDeAlarme;
import Elevador.comandos.ComandoElevador;
import Elevador.iteradores.SchedulingIterator;

public class CentralElevador implements ElevadorInterface {

    Queue<ComandoElevador> filaRequisicoes = new LinkedList<>();
    private List<UIObserver> uiObservadores = new ArrayList<>();
    private List<SistemaDeAlarme> alarmes = new ArrayList<>();
    private boolean portaEstaAberta = false;

    private SchedulingIterator scheduling;

    private static CentralElevador instancia;

    private CentralElevador() {

    }

    public static CentralElevador getInstance() {
        if(instancia == null){
            instancia = new CentralElevador();
        }
        return instancia;
    }

    public void enfileirarRequisicao(ComandoElevador requisicao) {
        this.filaRequisicoes.add(requisicao);

    }

    public void setIteratorScheduling(SchedulingIterator iterador) {
        this.scheduling = iterador;
    }

    public void abrirPorta() {

        this.portaEstaAberta = true;

    }

    public void fecharPorta() {
        this.portaEstaAberta = false;
    }

    public void addAlarme(SistemaDeAlarme alarme){
        this.alarmes.add(alarme);

    }

    public void notificarAlarme() {

        for(SistemaDeAlarme obs: alarmes){
            obs.acionarAlarme();
        }
    }

    public void addUIObserver() {

    }

    public void notificarUI() {

    }
}
