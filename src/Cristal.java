public class Cristal extends Celda implements Comportamiento {
    public Cristal() {
        super("C", true);
    }

    @Override
    public void comportamiento(Jugador jugador) {
        if (!isVisitada()) {
            setVisitada(true);
            jugador.setCristalesRecolectados(jugador.getCristalesRecolectados() + 1);
        }
    }
}