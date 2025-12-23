/**
 * Enum que representa las direcciones de movimiento posibles en el juego.
 * Agrupa la tecla, el cambio en posición y la lógica de movimiento.
 *
 * @author Gabriela Cantos, Steizy Fornica, Amelie Moreno
 * @version 1.0
 */
public enum DireccionMovimiento {
    ARRIBA("w", -1, 0),
    ABAJO("s", 1, 0),
    DERECHA("d", 0, 1),
    IZQUIERDA("a", 0, -1);

    private final String tecla;
    private final int deltaX;
    private final int deltaY;

    /**
     * Constructor privado del enum.
     *
     * @param tecla Tecla que activa esta dirección
     * @param deltaX Cambio en la coordenada X
     * @param deltaY Cambio en la coordenada Y
     */
    DireccionMovimiento(String tecla, int deltaX, int deltaY) {
        this.tecla = tecla;
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    /**
     * Busca una dirección por su tecla.
     *
     * @param tecla Tecla a buscar (ej: "w", "a", "s", "d")
     * @return La dirección correspondiente, o null si no existe
     */
    public static DireccionMovimiento desdeTecla(String tecla) {
        for (DireccionMovimiento direccion : values()) {
            if (direccion.tecla.equals(tecla)) {
                return direccion;
            }
        }
        return null;
    }

    /**
     * Intenta mover al jugador en esta dirección.
     *
     * @param jugador El jugador a mover
     * @param laberinto El laberinto donde se realiza el movimiento
     * @return true si el movimiento fue exitoso, false si fue bloqueado
     */
    public boolean intentarMover(Jugador jugador, Laberinto laberinto) {
        int nuevaX = jugador.getPosicion().getX() + deltaX;
        int nuevaY = jugador.getPosicion().getY() + deltaY;

        Celda celda = laberinto.getCelda(nuevaX, nuevaY);

        if (celda == null) {
            System.out.println(" Posición fuera de los límites del laberinto");
            return false;
        }

        celda.interactuar(jugador);

        if (celda.isTransitable()) {
            jugador.getPosicion().setX(nuevaX);
            jugador.getPosicion().setY(nuevaY);
            return true;
        } else {
            System.out.println(" No puede mover porque la celda no es transitable");
            return false;
        }
    }
}
