public class Llave extends Celda implements Comportamiento {

    public Llave() {
        super("L", true);
    }

    @Override
    public void comportamiento(Jugador jugador) {
        if (!isVisitada()) {
            setVisitada(true);
            jugador.setObtuvoLlaveSalida(true);
            System.out.println(" HAS OBTENIDO LA LLAVE");
        }
    }
}