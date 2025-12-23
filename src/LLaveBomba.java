public class LLaveBomba extends Celda implements Comportamiento {

    public LLaveBomba() {
        super("LB", true);
    }

    @Override
    public void comportamiento(Jugador jugador) {
        if (!isVisitada()) {
            setVisitada(true);
            jugador.setObtuvoLlaveBomba(true);
            System.out.println(" HAS OBTENIDO LA LLAVE DE LA BOMBA");
        }
    }
}