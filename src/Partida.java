import java.time.Duration;
import java.time.Instant;

/**
 * Representa una partida del juego con su estado, temporizador y estadísticas.
 * Delega la gestión del tiempo a la clase TemporizadorPartida.
 *
 * @author Gabriela Cantos, Steizy Fornica, Amelie Moreno
 * @version 2.0 (Refactorizado para seguir SRP)
 */
public class Partida {
    private Laberinto laberinto;
    private Jugador jugador;
    private TemporizadorPartida temporizador;
    private Estadistica estadistica;
    private boolean partidaActiva;

    /**
     * Constructor por defecto que inicializa una partida inactiva.
     */
    public Partida() {
        this.temporizador = new TemporizadorPartida();
        this.partidaActiva = false;
    }

    /**
     * Constructor que inicializa una partida con parámetros específicos.
     */
    public Partida(Laberinto laberinto, Jugador jugador, Instant tiempoInicio,
                   Instant tiempoFinal, Estadistica estadistica) {
        this.laberinto = laberinto;
        this.jugador = jugador;
        this.estadistica = estadistica;

        // Configurar temporizador con los valores proporcionados
        Duration tiempoAcumulado = Duration.ZERO;
        if (tiempoInicio != null && tiempoFinal != null) {
            tiempoAcumulado = Duration.between(tiempoInicio, tiempoFinal);
        }

        this.temporizador = new TemporizadorPartida(
                tiempoInicio,
                tiempoFinal,
                tiempoAcumulado,
                tiempoInicio != null
        );
        this.partidaActiva = (tiempoInicio != null);
    }

    /**
     * Constructor simple para nueva partida.
     */
    public Partida(Laberinto laberinto, Jugador jugador) {
        this.laberinto = laberinto;
        this.jugador = jugador;
        this.temporizador = new TemporizadorPartida();
        this.partidaActiva = false;
    }

    // ==================== MÉTODOS DE PARTIDA ====================

    /**
     * Inicia la partida.
     */
    public void iniciarPartida() {
        if (!partidaActiva) {
            temporizador.iniciar();
            partidaActiva = true;
        }
    }

    /**
     * Pausa el tiempo de la partida.
     */
    public void pausarTiempo() {
        temporizador.pausar();
    }

    /**
     * Reanuda el tiempo de la partida.
     */
    public void reanudarTiempo() {
        temporizador.reanudar();
    }

    /**
     * Obtiene el tiempo transcurrido en la partida.
     * @return Duración del tiempo transcurrido
     */
    public Duration obtenerTiempoTranscurrido() {
        return temporizador.obtenerTiempoTranscurrido();
    }

    /**
     * Finaliza la partida.
     * @return Duración total de la partida
     */
    public Duration finalizarPartida() {
        if (partidaActiva) {
            Duration tiempoTotal = temporizador.finalizar();
            partidaActiva = false;
            return tiempoTotal;
        }
        return temporizador.getTiempoAcumulado();
    }

    /**
     * Verifica si la partida está activa.
     * @return true si la partida está activa, false en caso contrario
     */
    public boolean isPartidaActiva() {
        // Esto debería devolver true si la partida está en curso
        return partidaActiva ;
    }

    public boolean estaActiva() {
        return this.partidaActiva;
    }

    // ==================== GETTERS Y SETTERS ====================

    public Laberinto getLaberinto() {
        return laberinto;
    }

    public void setLaberinto(Laberinto laberinto) {
        this.laberinto = laberinto;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public void setJugador(Jugador jugador) {
        this.jugador = jugador;
    }

    public Estadistica getEstadistica() {
        return estadistica;
    }

    public void setEstadistica(Estadistica estadistica) {
        this.estadistica = estadistica;
    }

    public boolean getPartidaActiva() {
        return partidaActiva;
    }

    public void setPartidaActiva(boolean partidaActiva) {
        this.partidaActiva = partidaActiva;
    }

    // ==================== DELEGACIÓN A TEMPORIZADOR ====================

    public Instant getTiempoInicio() {
        return temporizador.getTiempoInicio();
    }

    public void setTiempoInicio(Instant tiempoInicio) {
        temporizador.setTiempoInicio(tiempoInicio);
        this.partidaActiva = (tiempoInicio != null && temporizador.isTiempoActivo());
    }

    public Instant getTiempoFinal() {
        return temporizador.getTiempoFinal();
    }

    public void setTiempoFinal(Instant tiempoFinal) {
        temporizador.setTiempoFinal(tiempoFinal);
    }

    public Duration getTiempoAcumulado() {
        return temporizador.getTiempoAcumulado();
    }

    public void setTiempoAcumulado(Duration tiempoAcumulado) {
        temporizador.setTiempoAcumulado(tiempoAcumulado);
    }

    public TemporizadorPartida getTemporizador() {
        return temporizador;
    }

    public void setTemporizador(TemporizadorPartida temporizador) {
        this.temporizador = temporizador;
    }
}