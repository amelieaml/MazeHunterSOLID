import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

/**
 * Almacena estadísticas completas y autónomas de una partida del juego
 * @author Gabriela Cantos, Steizy Fornica, Amelie Moreno
 * @version 2.0 (Estadísticas autónomas sin dependencia de ConfiguracionLaberinto)
 */
public class Estadistica {
    private Instant tiempoInicio;
    private Instant tiempoFinal;
    private int filas;                       // Tamaño del laberinto
    private int columnas;                    // Tamaño del laberinto
    private String dificultad;               // "Fácil", "Media", "Difícil", "Avanzado"
    private int cristalesRecolectados;       // Cristales que el jugador recogió
    private int cristalesTotales;            // Cristales totales en el laberinto
    private int puntosDeVida;                // Vida final del jugador (0-100)
    private int trampasActivadas;            // Trampas que el jugador activó
    private int trampasTotales;              // Trampas totales en el laberinto
    private int vidasExtraRecolectadas;      // Vidas extra que el jugador recogió
    private int vidasExtraTotales;           // Vidas extra totales en el laberinto
    private int llaveSalidaRecolectadas;          // Llave de salida que le jugador recogio
    private int llaveBombaRecolectadas;          // Llave de bomba que le jugador recogio
    private Duration tiempoJugado;           // Tiempo real de juego
    private boolean victoria;                // true si ganó, false si perdió
    private String fechaPartida;             // Fecha formateada de la partida

    // Colores para consola
    private static final String RESET = "\u001B[0m";
    private static final String VERDE = "\u001B[32m";
    private static final String AZUL = "\u001B[34m";
    private static final String AMARILLO = "\u001B[33m";
    private static final String ROJO = "\u001B[31m";
    private static final String NARANJA = "\u001B[38;5;214m";
    private static final String MORADO = "\u001B[35m";
    private static final String CIAN = "\u001B[36m";
    private static final String NEGRITA = "\u001B[1m";
    private static final String ROSA = "\u001B[38;5;205m";

    /**
     * Constructor vacío para Jackson
     */
    public Estadistica() {
        this.fechaPartida = Instant.now().toString();
    }

    /**
     * Constructor completo - Todas las estadísticas en un solo objeto
     */
    public Estadistica(Instant tiempoInicial, Instant tiempoFinal,
                       int filas, int columnas, String dificultad,
                       int cristalesRecolectados, int cristalesTotales,
                       int puntosDeVida,
                       int trampasActivadas, int trampasTotales,
                       int vidasExtraRecolectadas, int vidasExtraTotales,
                       int llaveSalidaRecolectadas, int llaveBombaRecolectadas,
                       Duration tiempoJugado, boolean victoria) {

        this.tiempoInicio = tiempoInicial;
        this.tiempoFinal = tiempoFinal;
        this.filas = filas;
        this.columnas = columnas;
        this.dificultad = dificultad;
        this.cristalesRecolectados = cristalesRecolectados;
        this.cristalesTotales = cristalesTotales;
        this.puntosDeVida = puntosDeVida;
        this.trampasActivadas = trampasActivadas;
        this.trampasTotales = trampasTotales;
        this.vidasExtraRecolectadas = vidasExtraRecolectadas;
        this.vidasExtraTotales = vidasExtraTotales;
        this.llaveSalidaRecolectadas = llaveSalidaRecolectadas;
        this.llaveBombaRecolectadas = llaveBombaRecolectadas;
        this.tiempoJugado = tiempoJugado;
        this.victoria = victoria;
        this.fechaPartida = tiempoFinal != null ?
                tiempoFinal.toString() : Instant.now().toString();
    }

    /**
     * Muestra las estadísticas en consola con formato mejorado
     */
    public void mostrarEstadistica() {
        System.out.println(NEGRITA + AMARILLO + "╔══════════════════════════════════════════╗");
        System.out.println("║            ESTADÍSTICAS DE PARTIDA          ║");
        System.out.println("╠══════════════════════════════════════════╣" + RESET);

        // Fecha y resultado
        String fechaFormateada = formatearFecha();
        String resultado = victoria ?
                VERDE + "🏆 VICTORIA" + RESET :
                ROJO + "💀 DERROTA" + RESET;

        System.out.printf(AMARILLO + "║ " + RESET + "Fecha: %-35s " + AMARILLO + "║\n", CIAN + fechaFormateada + RESET);
        System.out.printf(AMARILLO + "║ " + RESET + "Resultado: %-31s " + AMARILLO + "║\n", resultado);

        // Dificultad con color según nivel
        String colorDificultad = obtenerColorDificultad();
        System.out.printf(AMARILLO + "║ " + RESET + "Dificultad: %-30s " + AMARILLO + "║\n",
                colorDificultad + this.dificultad + RESET);

        // Tiempo jugado
        String tiempoFormateado = formatearTiempo();
        System.out.printf(AMARILLO + "║ " + RESET + "Tiempo: %-34s " + AMARILLO + "║\n",
                AMARILLO + tiempoFormateado + RESET);

        // Tamaño del laberinto
        System.out.printf(AMARILLO + "║ " + RESET + "Tamaño: %-34s " + AMARILLO + "║\n",
                VERDE + this.filas + "x" + this.columnas + RESET);

        System.out.println(AMARILLO + "╠══════════════════════════════════════════╣" + RESET);

        // Progreso de cristales (con porcentaje)
        if (cristalesTotales > 0) {
            double porcentajeCristales = (cristalesRecolectados * 100.0) / cristalesTotales;
            String colorCristales = obtenerColorPorcentaje(porcentajeCristales);
            String textoCristales = String.format("%d/%d (%.1f%%)",
                    cristalesRecolectados, cristalesTotales, porcentajeCristales);
            System.out.printf(AMARILLO + "║ " + RESET + NEGRITA + "Cristales: " + RESET + "%-31s " + AMARILLO + "║\n",
                    colorCristales + textoCristales + RESET);
        }

        // Trampas activadas
        if (trampasTotales > 0) {
            double porcentajeTrampas = (trampasActivadas * 100.0) / trampasTotales;
            String colorTrampas = porcentajeTrampas == 0 ? VERDE :
                    porcentajeTrampas < 50 ? AMARILLO : ROJO;
            String textoTrampas = String.format("%d/%d (%.1f%%)",
                    trampasActivadas, trampasTotales, porcentajeTrampas);
            System.out.printf(AMARILLO + "║ " + RESET + NEGRITA + "Trampas: " + RESET + "%-33s " + AMARILLO + "║\n",
                    colorTrampas + textoTrampas + RESET);
        }

        // Vida final con barra de progreso
        String barraVida = generarBarraProgreso(puntosDeVida, 100);
        String colorVida = puntosDeVida > 70 ? VERDE :
                puntosDeVida > 40 ? AMARILLO :
                        puntosDeVida > 20 ? NARANJA : ROJO;
        System.out.printf(AMARILLO + "║ " + RESET + NEGRITA + "Vida final: " + RESET + "%-30s " + AMARILLO + "║\n",
                colorVida + puntosDeVida + "/100 " + barraVida + RESET);

        // Vidas extra (si hay datos)
        if (vidasExtraTotales > 0) {
            String textoVidas = String.format("%d/%d", vidasExtraRecolectadas, vidasExtraTotales);
            System.out.printf(AMARILLO + "║ " + RESET + NEGRITA + "Vidas extra: " + RESET + "%-29s " + AMARILLO + "║\n",
                    AZUL + textoVidas + RESET);
        }

        // Llaves (si hay datos)
        String estadoSalida = (llaveSalidaRecolectadas>0) ? (VERDE + "SÍ" + RESET) : (ROJO + "NO" + RESET);
        String estadoBomba = (llaveBombaRecolectadas>0) ? (VERDE + "SÍ" + RESET) : (ROJO + "NO" + RESET);
        String textoLlavesEstado = String.format("Salida: %s | Bomba: %s", estadoSalida, estadoBomba);

        System.out.printf(AMARILLO + "║ " + RESET + NEGRITA + "Llaves: " + RESET + "%-33s " + AMARILLO + "║\n",
                textoLlavesEstado);

        // Puntuación calculada
        int puntuacion = calcularPuntuacion();
        System.out.printf(AMARILLO + "║ " + RESET + NEGRITA + "Puntuación: " + RESET + "%-30s " + AMARILLO + "║\n",
                ROSA + puntuacion + " pts" + RESET);

        System.out.println(AMARILLO + NEGRITA + "╚══════════════════════════════════════════╝" + RESET);
        System.out.println();
    }

    /**
     * Calcula una puntuación basada en las estadísticas
     */
    public int calcularPuntuacion() {
        int puntuacion = 0;

        // Base por victoria
        if (victoria) {
            puntuacion += 1000;
        }

        // Cristales (máx 500 puntos)
        if (cristalesTotales > 0) {
            double porcentajeCristales = (cristalesRecolectados * 100.0) / cristalesTotales;
            puntuacion += (int)(porcentajeCristales * 5); // 5 puntos por % de cristales
        }

        // Vida restante (máx 500 puntos)
        puntuacion += puntosDeVida * 5; // 5 puntos por punto de vida

        // Penalización por trampas (máx -300 puntos)
        if (trampasTotales > 0) {
            double porcentajeTrampas = (trampasActivadas * 100.0) / trampasTotales;
            puntuacion -= (int)(porcentajeTrampas * 3); // -3 puntos por % de trampas
        }

        // Bonus por tiempo rápido
        if (tiempoJugado != null) {
            long segundos = tiempoJugado.getSeconds();
            if (segundos < 300) { // Menos de 5 minutos
                puntuacion += 200;
            } else if (segundos < 600) { // Menos de 10 minutos
                puntuacion += 100;
            }
        }

        // Multiplicador por dificultad
        double multiplicador = switch(dificultad != null ? dificultad : "Fácil") {
            case "Fácil" -> 1.0;
            case "Media" -> 1.5;
            case "Difícil" -> 2.0;
            case "Avanzado" -> 3.0;
            default -> 1.0;
        };

        return Math.max(0, (int)(puntuacion * multiplicador));
    }

    /**
     * Genera una barra de progreso ASCII
     */
    private String generarBarraProgreso(int valor, int maximo) {
        int longitudBarra = 10;
        int progreso = (int)((valor * longitudBarra) / (double)maximo);
        progreso = Math.max(0, Math.min(progreso, longitudBarra));

        StringBuilder barra = new StringBuilder();
        barra.append("[");
        for (int i = 0; i < longitudBarra; i++) {
            if (i < progreso) {
                barra.append("█");
            } else {
                barra.append("░");
            }
        }
        barra.append("]");
        return barra.toString();
    }

    /**
     * Formatea el tiempo jugado
     */
    private String formatearTiempo() {
        if (tiempoJugado != null) {
            long horas = tiempoJugado.toHours();
            long minutos = tiempoJugado.toMinutes() % 60;
            long segundos = tiempoJugado.getSeconds() % 60;

            if (horas > 0) {
                return String.format("%02d:%02d:%02d", horas, minutos, segundos);
            } else {
                return String.format("%02d:%02d", minutos, segundos);
            }
        } else if (tiempoInicio != null && tiempoFinal != null) {
            Duration duracion = Duration.between(tiempoInicio, tiempoFinal);
            long horas = duracion.toHours();
            long minutos = duracion.toMinutes() % 60;
            long segundos = duracion.getSeconds() % 60;

            if (horas > 0) {
                return String.format("%02d:%02d:%02d", horas, minutos, segundos);
            } else {
                return String.format("%02d:%02d", minutos, segundos);
            }
        }
        return "00:00";
    }

    /**
     * Formatea la fecha de la partida
     */
    private String formatearFecha() {
        try {
            Instant instante = tiempoFinal != null ? tiempoFinal :
                    tiempoInicio != null ? tiempoInicio :
                            Instant.parse(fechaPartida);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            return formatter.format(instante.atZone(java.time.ZoneId.systemDefault()));
        } catch (Exception e) {
            return "Fecha desconocida";
        }
    }

    /**
     * Obtiene color según la dificultad
     */
    private String obtenerColorDificultad() {
        if (dificultad == null) return CIAN;
        return switch(dificultad) {
            case "Fácil" -> VERDE;
            case "Media" -> AMARILLO;
            case "Difícil" -> NARANJA;
            case "Avanzado" -> ROJO;
            default -> CIAN;
        };
    }

    /**
     * Obtiene color según porcentaje
     */
    private String obtenerColorPorcentaje(double porcentaje) {
        if (porcentaje >= 100) return VERDE;
        if (porcentaje >= 75) return CIAN;
        if (porcentaje >= 50) return AMARILLO;
        if (porcentaje >= 25) return NARANJA;
        return ROJO;
    }

    // ==================== GETTERS Y SETTERS ====================

    public Instant getTiempoInicio() { return tiempoInicio; }

    public void setTiempoInicio(Instant tiempoInicio) { this.tiempoInicio = tiempoInicio; }

    public Instant getTiempoFinal() { return tiempoFinal; }

    public void setTiempoFinal(Instant tiempoFinal) { this.tiempoFinal = tiempoFinal; }

    public int getFilas() { return filas; }

    public void setFilas(int filas) { this.filas = filas; }

    public int getColumnas() { return columnas; }

    public void setColumnas(int columnas) { this.columnas = columnas; }

    public String getDificultad() { return dificultad; }

    public void setDificultad(String dificultad) { this.dificultad = dificultad; }

    public int getCristalesRecolectados() { return cristalesRecolectados; }

    public void setCristalesRecolectados(int cristalesRecolectados) {
        this.cristalesRecolectados = cristalesRecolectados;
    }

    public int getCristalesTotales() { return cristalesTotales; }

    public void setCristalesTotales(int cristalesTotales) {
        this.cristalesTotales = cristalesTotales;
    }

    public int getPuntosDeVida() { return puntosDeVida; }

    public void setPuntosDeVida(int puntosDeVida) {
        this.puntosDeVida = puntosDeVida;
    }

    public int getTrampasActivadas() { return trampasActivadas; }

    public void setTrampasActivadas(int trampasActivadas) {
        this.trampasActivadas = trampasActivadas;
    }

    public int getTrampasTotales() { return trampasTotales; }

    public void setTrampasTotales(int trampasTotales) {
        this.trampasTotales = trampasTotales;
    }

    public int getVidasExtraRecolectadas() { return vidasExtraRecolectadas; }

    public void setVidasExtraRecolectadas(int vidasExtraRecolectadas) {
        this.vidasExtraRecolectadas = vidasExtraRecolectadas;
    }

    public int getVidasExtraTotales() { return vidasExtraTotales; }

    public void setVidasExtraTotales(int vidasExtraTotales) {
        this.vidasExtraTotales = vidasExtraTotales;
    }

    public int getLlaveSalidaRecolectadas() { return llaveSalidaRecolectadas; }

    public void setLlaveSalidaRecolectadas(int llaveSalidaRecolectadas) {
        this.llaveSalidaRecolectadas = llaveSalidaRecolectadas;
    }

    public int getLlaveBombaRecolectadas() { return llaveBombaRecolectadas; }

    public void setllaveBombaRecolectadas(int llaveBombaRecolectadas) {
        this.llaveBombaRecolectadas = llaveBombaRecolectadas;
    }

    public Duration getTiempoJugado() { return tiempoJugado; }

    public void setTiempoJugado(Duration tiempoJugado) {
        this.tiempoJugado = tiempoJugado;
    }

    public boolean isVictoria() { return victoria; }

    public void setVictoria(boolean victoria) { this.victoria = victoria; }

    public String getFechaPartida() { return fechaPartida; }

    public void setFechaPartida(String fechaPartida) {
        this.fechaPartida = fechaPartida;
    }

    @Override
    public String toString() {
        return String.format("Estadística [%s] %dx%d - %s - %s",
                dificultad != null ? dificultad : "Sin dificultad",
                filas, columnas,
                victoria ? "Victoria" : "Derrota",
                formatearTiempo());
    }
}