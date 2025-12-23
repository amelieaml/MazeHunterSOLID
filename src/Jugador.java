/**
 * Clase que representa al jugador en el laberinto del juego.
 *
 * <p>El jugador es el personaje principal que se mueve por el laberinto,
 * interactúa con las celdas y recoge objetos. Implementa la interfaz
 *
 * <p><strong>Características del jugador:</strong></p>
 * <ul>
 *   <li>Sistema de puntos de vida</li>
 *   <li>Capacidad de recolectar cristales</li>
 *   <li>Manejo de llaves para acceder a áreas especiales</li>
 *   <li>Registro de trampas activadas</li>
 *   <li>Movimiento en cuatro direcciones</li>
 *   <li>Recolección de vidas extra</li>
 *   <li>Recolección de llaves</li>
 * </ul>
 *
 * @author Gabriela Cantos, Steizy Fornica, Amelie Moreno
 * @version 2.0
 * @see Laberinto
 * @see Celda
 * @see Posicion
 */
public class Jugador {
    private int puntosDeVida;
    private static final int maxVida = 100;
    private String representacion;
    private boolean obtuvoLlaveSalida;
    private boolean obtuvoLlaveBomba;

    private Posicion posicion;
    private int cristalesRecolectados;
    private int trampasActivadas;
    private int vidasExtraRecolectadas;
    private int llaveSalidaRecolectada;
    private int llaveBombaRecolectada;
    private int bombasRecolectadas;


    /**
     * Constructor por defecto que inicializa un jugador con valores predeterminados.
     *
     * <p>Configuración inicial:</p>
     * <ul>
     *   <li>Puntos de vida: 100</li>
     *   <li>Representación: "@"</li>
     *   <li>Llave: false</li>
     *   <li>Cristales: 0</li>
     *   <li>Trampas: 0</li>
     *   <li>Vidas extra: 0</li>
     *   <li>Llaves recogidas: 0</li>
     * </ul>
     */
    public Jugador() {
        this.puntosDeVida = 100;
        this.representacion = "@";
        this.obtuvoLlaveSalida = false;
        this.obtuvoLlaveBomba = false;
        this.cristalesRecolectados = 0;
        this.trampasActivadas = 0;
        this.vidasExtraRecolectadas = 0;
        this.llaveSalidaRecolectada = 0;
        this.llaveBombaRecolectada=0;
        this.bombasRecolectadas = 0;
    }

    /**
     * Constructor que inicializa un jugador en una posición específica.
     *
     * @param posicion Posición inicial del jugador en el laberinto
     */
    public Jugador(Posicion posicion) {
        this();
        this.posicion = posicion;
    }

    /**
     * Verifica si el jugador sigue con vida.
     *
     * <p>Un jugador se considera vivo si sus puntos de vida son mayores a 0.</p>
     *
     * @return true si el jugador tiene puntos de vida mayores a 0, false en caso contrario
     */
    public boolean sigueVivo() {
        return this.puntosDeVida > 0;
    }

    /**
     * Añade puntos de vida al jugador.
     *
     * @param puntos Cantidad de puntos de vida a añadir
     */
    public void addVida(int puntos) {
        this.puntosDeVida = Math.min(maxVida, this.puntosDeVida + puntos);
    }

    /**
     * Quita puntos de vida al jugador.
     *
     * @param puntos Cantidad de puntos de vida a quitar
     */
    public void quitarVida(int puntos) {
        this.puntosDeVida = Math.max(0, this.puntosDeVida - puntos);
    }



    /**
     * Obtiene la cantidad de vidas extra recolectadas.
     *
     * @return Número de vidas extra recolectadas
     */
    public int getVidasExtraRecolectadas() {
        return vidasExtraRecolectadas;
    }

    /**
     * Establece la cantidad de vidas extra recolectadas.
     *
     * @param vidasExtraRecolectadas Número de vidas extra recolectadas
     */
    public void setVidasExtraRecolectadas(int vidasExtraRecolectadas) {
        this.vidasExtraRecolectadas = vidasExtraRecolectadas;
    }

    /**
     * Obtiene la cantidad de llaves recolectadas.
     *
     * @return Número de llaves recolectadas
     */
    public int getLlaveSalidaRecolectada() {
        return llaveSalidaRecolectada;
    }

    public int getLlaveBombaRecolectada() {
        return llaveBombaRecolectada;
    }


    public void setLlaveSalidaRecolectada(int llaveSalidaRecolectada) {
        this.llaveSalidaRecolectada = llaveSalidaRecolectada;
        this.obtuvoLlaveSalida = (llaveSalidaRecolectada > 0);

    }

    public void setLlaveBombaRecolectada(int llaveBombaRecolectada) {
        this.llaveBombaRecolectada = llaveBombaRecolectada;
        this.obtuvoLlaveBomba = (llaveBombaRecolectada > 0);

    }

    /**
     * Obtiene la vida máxima del jugador.
     *
     * @return Vida máxima (100)
     */
    public static int getMaxVida() {
        return maxVida;
    }

    /**
     * Representación en cadena del jugador.
     *
     * @return Cadena con la información del jugador
     */
    @Override
    public String toString() {
        return String.format("Jugador[Vida: %d/%d, Cristales: %d, Trampas: %d, LlaveSalida: %s, LlaveBomba: %s]",
                puntosDeVida, maxVida, cristalesRecolectados, trampasActivadas,
                obtuvoLlaveSalida ? "SÍ" : "NO",
                obtuvoLlaveBomba ? "SÍ" : "NO");
    }

    /**
     * Getters and Setters
     */
    public int getPuntosDeVida() {
        return puntosDeVida;
    }

    public void setPuntosDeVida(int puntosDeVida) {
        this.puntosDeVida = Math.min(maxVida, Math.max(0, puntosDeVida));
    }

    public String getRepresentacion() {
        return representacion;
    }

    public void setRepresentacion(String representacion) {
        this.representacion = representacion;
    }

    public boolean isObtuvoLlaveSalida() {
        return obtuvoLlaveSalida;
    }

    public boolean isObtuvoLlaveBomba() {
        return obtuvoLlaveBomba;
    }

    public void setObtuvoLlaveSalida(boolean obtuvoLlaveSalida) {
        this.obtuvoLlaveSalida = obtuvoLlaveSalida;
        if (obtuvoLlaveSalida && llaveSalidaRecolectada == 0) {
            llaveSalidaRecolectada = 1;
        }
    }

    public void setObtuvoLlaveBomba(boolean obtuvoLlaveBomba) {
        this.obtuvoLlaveBomba = obtuvoLlaveBomba;
        if (obtuvoLlaveBomba && llaveBombaRecolectada == 0) {
            llaveBombaRecolectada = 1;
        }
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public void setPosicion(Posicion posicion) {
        this.posicion = posicion;
    }

    public int getCristalesRecolectados() {
        return cristalesRecolectados;
    }

    public void setCristalesRecolectados(int cristalesRecolectados) {
        this.cristalesRecolectados = Math.max(0, cristalesRecolectados);
    }

    public int getTrampasActivadas() {
        return trampasActivadas;
    }

    public void setTrampasActivadas(int trampasActivadas) {
        this.trampasActivadas = Math.max(0, trampasActivadas);
    }

    public int getBombasRecolectadas() {
        return bombasRecolectadas;
    }

    public void setBombasRecolectadas(int bombasRecolectadas) {
        this.bombasRecolectadas = bombasRecolectadas;
    }
}