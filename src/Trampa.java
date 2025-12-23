public class Trampa extends Celda implements Comportamiento {
    private int porcentajePerdida;

    public Trampa() {
    }

    public Trampa(int porcentajeDanio) {
        super("T", true);
        this.porcentajePerdida = porcentajeDanio;
    }

    @Override
    public void comportamiento(Jugador jugador) {
        if (!isVisitada()) {
            setVisitada(true);
            int vidaActual = jugador.getPuntosDeVida();
            int vidaPerdida = (vidaActual * porcentajePerdida) / 100;
            jugador.setPuntosDeVida(vidaActual - vidaPerdida);
            jugador.setTrampasActivadas(jugador.getTrampasActivadas() + 1);
        }
    }
}