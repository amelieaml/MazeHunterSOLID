import java.time.Duration;
import java.time.Instant;

/**
 * Clase dedicada exclusivamente a la gestión del tiempo de una partida.
 * Siguiendo el principio de responsabilidad única (SRP).
 *
 * @author Gabriela Cantos, Steizy Fornica, Amelie Moreno
 * @version 1.0
 */
public class TemporizadorPartida {
    private Instant tiempoInicio;
    private Instant tiempoFinal;
    private Duration tiempoAcumulado;
    private boolean tiempoActivo;

    /**
     * Constructor por defecto.
     */
    public TemporizadorPartida() {
        this.tiempoAcumulado = Duration.ZERO;
        this.tiempoActivo = false;
    }

    /**
     * Constructor para cargar desde JSON.
     */
    public TemporizadorPartida(Instant tiempoInicio, Instant tiempoFinal,
                               Duration tiempoAcumulado, boolean tiempoActivo) {
        this.tiempoInicio = tiempoInicio;
        this.tiempoFinal = tiempoFinal;
        this.tiempoAcumulado = tiempoAcumulado;
        this.tiempoActivo = tiempoActivo;
    }

    /**
     * Inicia el temporizador.
     */
    public void iniciar() {
        if (!tiempoActivo) {
            this.tiempoInicio = Instant.now();
            this.tiempoFinal = null;
            this.tiempoAcumulado = Duration.ZERO;
            this.tiempoActivo = true;
        }
    }

    /**
     * Pausa el temporizador.
     */
    public void pausar() {
        if (tiempoActivo && tiempoInicio != null) {
            Instant ahora = Instant.now();
            Duration tiempoTranscurrido = Duration.between(tiempoInicio, ahora);
            // Sumar al tiempo acumulado
            tiempoAcumulado = tiempoAcumulado.plus(tiempoTranscurrido);
            // Marcar como pausado
            tiempoInicio = null;
            tiempoFinal = ahora;
            tiempoActivo = false;
        }
    }

    /**
     * Reanuda el temporizador.
     */
    public void reanudar() {
        if (!tiempoActivo) {
            tiempoInicio = Instant.now();
            tiempoFinal = null;
            tiempoActivo = true;
       }
    }

    /**
     * Finaliza el temporizador y calcula el tiempo total.
     * @return Duración total acumulada
     */
    public Duration finalizar() {
        if (tiempoActivo && tiempoInicio != null) {
            Duration tiempoTranscurrido = Duration.between(tiempoInicio, Instant.now());
            tiempoAcumulado = tiempoAcumulado.plus(tiempoTranscurrido);
        }
        this.tiempoFinal = Instant.now();
        this.tiempoActivo = false;
        this.tiempoInicio = null;
        return tiempoAcumulado;
    }

    /**
     * Calcula el tiempo transcurrido hasta el momento actual.
     * @return Duración total transcurrida
     */
    public Duration obtenerTiempoTranscurrido() {
        if (!tiempoActivo || tiempoInicio == null) {
            // Si está pausado, devolver solo el tiempo acumulado
            return tiempoAcumulado;
        }

        // Si está activo: tiempo acumulado + tiempo desde el último reanudar
        Instant ahora = Instant.now();
        Duration tiempoEstaSesion = Duration.between(tiempoInicio, ahora);
        Duration total = tiempoAcumulado.plus(tiempoEstaSesion);
        return total;
    }

    /**
     * Verifica si el temporizador está activo.
     * @return true si está activo, false en caso contrario
     */
    public boolean isTiempoActivo() {
        return tiempoActivo;
    }

    // ==================== GETTERS Y SETTERS ====================

    public Instant getTiempoInicio() {
        return tiempoInicio;
    }

    public void setTiempoInicio(Instant tiempoInicio) {
        this.tiempoInicio = tiempoInicio;
    }

    public Instant getTiempoFinal() {
        return tiempoFinal;
    }

    public void setTiempoFinal(Instant tiempoFinal) {
        this.tiempoFinal = tiempoFinal;
    }

    public Duration getTiempoAcumulado() {
        return tiempoAcumulado;
    }

    public void setTiempoAcumulado(Duration tiempoAcumulado) {
        this.tiempoAcumulado = tiempoAcumulado;
    }

    public boolean isTiempoActivoBoolean() {
        return tiempoActivo;
    }

    public void setTiempoActivo(boolean tiempoActivo) {
        this.tiempoActivo = tiempoActivo;
    }
}