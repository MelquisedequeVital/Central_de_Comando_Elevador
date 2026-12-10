package Elevador.estados;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import Elevador.iteradores.SchedulingIterator;

public class ElevadorContexto {
    private static final int TERREO = 0;

    private EstadoElevador estado = new Parado();
    private SchedulingIterator algoritmo;

    private final int ultimoAndar;          // definido na criação, não muda depois
    private int andarAtual = TERREO;        // enunciado: começa parado no térreo
    private int destino = TERREO;           // andar para onde o elevador está indo agora
    private final List<Integer> requisicoes = new ArrayList<>();
    private boolean portaAberta = true;     // enunciado: parado = porta aberta

    // "sensor de carga" da cabine: mede o peso total, não sabe quem está dentro
    private final int capacidadeMaxima;     // em kg, definido na criação
    private int pesoAtual = 0;

    public ElevadorContexto(int ultimoAndar, int capacidadeMaxima) {
        if (ultimoAndar < 1) {
            throw new IllegalArgumentException("O prédio precisa ter pelo menos 1 andar além do térreo");
        }
        if (capacidadeMaxima <= 0) {
            throw new IllegalArgumentException("A capacidade máxima precisa ser maior que zero");
        }
        this.ultimoAndar = ultimoAndar;
        this.capacidadeMaxima = capacidadeMaxima;
    }

    // um "tique" do elevador: quem decide o que acontece é o estado atual
    public void irParaProximoAndar() {
        estado.irParaProximoAndar(this);
    }

    // ---------- algoritmo de escalonamento (iterador) ----------

    public void setAlgoritmo(SchedulingIterator algoritmo) {
        this.algoritmo = algoritmo;
    }

    // usado pelo estado Parado: pergunta ao iterador qual o próximo andar
    // devolve null se não tiver algoritmo ou nada pra atender
    public Integer proximaRequisicao() {
        if (algoritmo == null || !algoritmo.temProx()) {
            return null;
        }
        return algoritmo.prox();
    }

    // ---------- estado ----------

    public void setEstado(EstadoElevador novoEstado) {
        this.estado = novoEstado;
    }

    public EstadoElevador getEstado() {
        return estado;
    }

    public boolean estaParado() {
        return estado instanceof Parado;
    }

    // ---------- emergência ----------

    // para no andar atual e abre a porta pras pessoas saírem
    // os pedidos continuam na lista e são atendidos depois de destravar
    public void travar() {
        setEstado(new Emergencia());
        portaAberta = true;
    }

    // volta a ficar Parado: no próximo passo o Parado pergunta ao iterador pra onde ir
    public void destravar() {
        if (estaEmEmergencia()) {
            setEstado(new Parado());
        }
    }

    public boolean estaEmEmergencia() {
        return estado instanceof Emergencia;
    }

    // ---------- porta ----------

    // os estados abrem/fecham sozinhos; pelo botão, a porta só abre com o elevador parado
    public void abrirPorta() {
        if (estaParado()) {
            portaAberta = true;
        }
    }

    public void fecharPorta() {
        portaAberta = false;
    }

    public boolean isPortaAberta() {
        return portaAberta;
    }

    // ---------- peso (sensor de carga) ----------

    public void entrarPeso(int kg) {
        if (kg <= 0) {
            throw new IllegalArgumentException("Peso inválido: " + kg + " kg");
        }
        pesoAtual += kg;
    }

    public void sairPeso(int kg) {
        if (kg <= 0 || kg > pesoAtual) {
            throw new IllegalArgumentException(
                    "Não dá pra sair " + kg + " kg com " + pesoAtual + " kg na cabine");
        }
        pesoAtual -= kg;
    }

    // exatamente na capacidade ainda pode; só passar dela bloqueia
    public boolean excedeuPeso() {
        return pesoAtual > capacidadeMaxima;
    }

    public int getPesoAtual() {
        return pesoAtual;
    }

    public int getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    // ---------- andar ----------

    public int getAndarAtual() {
        return andarAtual;
    }

    public int getUltimoAndar() {
        return ultimoAndar;
    }

    // usados pelos estados Subindo/Descendo para andar um pavimento por vez
    public void subirUmAndar() {
        if (andarAtual >= ultimoAndar) {
            throw new IllegalStateException("O elevador já está no último andar");
        }
        andarAtual++;
    }

    public void descerUmAndar() {
        if (andarAtual <= TERREO) {
            throw new IllegalStateException("O elevador já está no térreo");
        }
        andarAtual--;
    }

    // ---------- destino ----------

    public int getDestino() {
        return destino;
    }

    public void setDestino(int destino) {
        validarAndar(destino);
        this.destino = destino;
    }

    public boolean chegouNoDestino() {
        return andarAtual == destino;
    }

    // ---------- requisições ----------

    public void adicionarRequisicao(int andar) {
        validarAndar(andar);
        if (!requisicoes.contains(andar)) { // apertar o mesmo botão duas vezes não duplica
            requisicoes.add(andar);
        }
    }

    public void removerRequisicao(int andar) {
        requisicoes.remove(Integer.valueOf(andar)); // Integer pra remover o valor, não a posição
    }

    // só leitura: os iteradores consultam, mas quem altera é o contexto
    public List<Integer> getRequisicoes() {
        return Collections.unmodifiableList(requisicoes);
    }

    public boolean temRequisicoes() {
        return !requisicoes.isEmpty();
    }

    private void validarAndar(int andar) {
        if (andar < TERREO || andar > ultimoAndar) {
            throw new IllegalArgumentException(
                    "Andar " + andar + " não existe (0 a " + ultimoAndar + ")");
        }
    }
}
