public class Bomba extends Celda implements Comportamiento {
    public Bomba() {
        super("B", true);
    }

    @Override
    public void comportamiento(Jugador jugador) {
        if (!isVisitada()) {
            setVisitada(true);
            jugador.setBombasRecolectadas(jugador.getBombasRecolectadas() + 1);
        }
    }
}