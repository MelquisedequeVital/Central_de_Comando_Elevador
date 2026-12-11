package Elevador.estados;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import Elevador.Sentido;
import Elevador.iteradores.SchedulingIterator;

public class ElevadorContexto {
    private static final int TERREO = 0;

    private EstadoElevador estado = new Parado();
    private SchedulingIterator algoritmo;

    private final int ultimoAndar;          // definido na criação, não muda depois
    private int andarAtual = TERREO;        // enunciado: começa parado no térreo
    private int destino = TERREO;           // andar para onde o elevador está indo agora
    private final List<Integer> requisicoes = new ArrayList<>();
    // chamadas feitas nos pavimentos (botões ↑/↓): andar -> sentidos pedidos
    // o andar também entra em requisicoes; o sentido serve pro painel mostrar 3↑, 7↓
    private final Map<Integer, Set<Sentido>> chamadas = new HashMap<>();
    private boolean portaAberta = true;     // enunciado: parado = porta aberta

    public ElevadorContexto(int ultimoAndar) {
        if (ultimoAndar < 1) {
            throw new IllegalArgumentException("O prédio precisa ter pelo menos 1 andar além do térreo");
        }
        this.ultimoAndar = ultimoAndar;
    }

    // um "tique" do elevador: quem decide o que acontece é o estado atual
    public void irParaProximoAndar() {
        estado.irParaProximoAndar(this);
    }

    // ---------- algoritmo de escalonamento (iterador) ----------

    public void setAlgoritmo(SchedulingIterator algoritmo) {
        this.algoritmo = algoritmo;
    }

    // pro painel mostrar qual algoritmo está em uso
    public String getNomeAlgoritmo() {
        return algoritmo == null ? "nenhum" : algoritmo.getClass().getSimpleName();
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
        if (!estaParado()) {
            throw new IllegalStateException("A porta só abre com o elevador parado");
        }
        portaAberta = true;
    }

    public void fecharPorta() {
        portaAberta = false;
    }

    public boolean isPortaAberta() {
        return portaAberta;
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

    // usado por Subindo/Descendo a cada andar: pergunta de novo ao iterador
    // se ele agora aponta pra um andar NO CAMINHO (entre o atual e o destino), o elevador para lá antes
    // andares fora do caminho são ignorados: o elevador nunca muda de sentido andando
    public void reavaliarDestino() {
        Integer proximo = proximaRequisicao();
        if (proximo != null && estaNoCaminho(proximo)) {
            destino = proximo;
        }
    }

    private boolean estaNoCaminho(int andar) {
        return andar >= Math.min(andarAtual, destino) && andar <= Math.max(andarAtual, destino);
    }

    // ---------- requisições ----------

    public void adicionarRequisicao(int andar) {
        validarAndar(andar);
        if (!requisicoes.contains(andar)) { // apertar o mesmo botão duas vezes não duplica
            requisicoes.add(andar);
        }
    }

    // botão ↑/↓ do pavimento: o andar entra na lista como qualquer pedido e o sentido fica anotado
    // o térreo não tem botão de descer e o último andar não tem botão de subir
    public void adicionarChamada(int andar, Sentido sentido) {
        validarAndar(andar);
        if (sentido == Sentido.SUBIR && andar == ultimoAndar) {
            throw new IllegalArgumentException("O andar " + andar + " é o último: não tem botão de subir");
        }
        if (sentido == Sentido.DESCER && andar == TERREO) {
            throw new IllegalArgumentException("O térreo não tem botão de descer");
        }
        adicionarRequisicao(andar);
        chamadas.computeIfAbsent(andar, a -> EnumSet.noneOf(Sentido.class)).add(sentido);
    }

    // ao chegar no andar, atende todo mundo que está lá: cabine e chamadas ↑/↓
    public void removerRequisicao(int andar) {
        requisicoes.remove(Integer.valueOf(andar)); // Integer pra remover o valor, não a posição
        chamadas.remove(andar);
    }

    // sentidos chamados no pavimento (vazio se o pedido veio só da cabine)
    public Set<Sentido> getSentidosChamados(int andar) {
        Set<Sentido> sentidos = chamadas.get(andar);
        return sentidos == null ? Collections.emptySet() : Collections.unmodifiableSet(sentidos);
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
