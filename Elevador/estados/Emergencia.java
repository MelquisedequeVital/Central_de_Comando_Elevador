package Elevador.estados;

// elevador travado pela TravaDeSeguranca: fica parado no andar atual até destravar
public class Emergencia implements EstadoElevador {

    @Override
    public void irParaProximoAndar(ElevadorContexto elevador) {
        // não faz nada: o elevador não se move durante a emergência
    }
}
