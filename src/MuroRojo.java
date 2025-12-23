import java.util.Scanner;

public class MuroRojo extends Celda implements Comportamiento {
    public MuroRojo() {
        super("&", false);
    }

    private static final Scanner scanner = new Scanner(System.in);

    @Override
    public void comportamiento(Jugador jugador) {
        if (!isVisitada()) {
            if (jugador.isObtuvoLlaveBomba() && (jugador.getBombasRecolectadas() > 0)) {
                System.out.print("¿Desea usar una bomba para derrumbar el muro? (S/N): ");
                String confirmacion = scanner.nextLine().trim().toLowerCase();
                if (confirmacion.equals("s")) {
                    setVisitada(true);
                    setTransitable(true);
                    jugador.setBombasRecolectadas(jugador.getBombasRecolectadas() - 1);
                    setRepresentacion(".");
                    System.out.println("¡Se ha derrumbado el muro exitosamente!");
                    System.out.println("Bombas restantes: " + jugador.getBombasRecolectadas());
                } else {
                    System.out.println("El muro rojo sigue en pie.");
                }
            } else {
                if (!jugador.isObtuvoLlaveBomba()) {
                    System.out.println("¡CUIDADO! NO TIENES LA LLAVE QUE DESBLOQUEA LAS BOMBAS");
                }
                if (jugador.getBombasRecolectadas() <= 0) {
                    System.out.println("¡CUIDADO! NO TIENES BOMBAS");
                }
            }
        }
    }
}