public class VidaExtra extends Celda implements Comportamiento {
    private int porcentajeGanado;

    public VidaExtra(int porcentajoDanio) {
        super("+", true);
        this.porcentajeGanado = porcentajoDanio;
    }
    public VidaExtra() {

    }


    @Override
    public void comportamiento(Jugador jugador) {
        if (!isVisitada()) {
            setVisitada(true);
            if (jugador.getPuntosDeVida() < 100) {
                int vidaActual = jugador.getPuntosDeVida();
                int vidaGanada = (vidaActual * porcentajeGanado) / 100;
                jugador.setPuntosDeVida(vidaActual + vidaGanada);
                jugador.setVidasExtraRecolectadas(jugador.getVidasExtraRecolectadas() + 1);

            }
        }
    }
}
