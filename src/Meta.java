
public class Meta extends Celda implements Comportamiento {

    public Meta() {
        super("X", true);
    }

    @Override
    public void comportamiento(Jugador jugador) {
        if (!isVisitada()) {
            if (jugador.isObtuvoLlaveSalida()) {
                setVisitada(true);
                System.out.println("¡FELICIDADES! HAS LLEGADO A LA META CON LA LLAVE");
            } else {
                System.out.println("¡CUIDADO! ESTÁS EN LA META PERO NO TIENES LLAVE");
            }
        }
    }
}