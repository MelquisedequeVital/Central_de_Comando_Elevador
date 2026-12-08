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

    private SchedulingIterator sheduling;

    private static CentralElevador instancia;

    private CentralElevador() {

    }

    public static CentralElevador getInstance() {
        if(instancia == null){
            instancia = new CentralElevador();
        }
        return instancia;
    }

    public void enfileirarRequisicao(Integer andar) {

    }

    public void setIteratorScheduling(SchedulingIterator iterador) {

    }

    public void abrirPorta() {

    }

    public void fecharPorta() {

    }

    public void addAlarme(SistemaDeAlarme alarme){

    }

    public void notificarAlarme() {

    }

    public void addUIObserver() {

    }

    public void notificarUI() {

    }
}
