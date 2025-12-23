import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Clase principal que gestiona el flujo completo del juego Maze Hunter.
 * Controla la inicialización del sistema, autenticación de usuarios,
 * gestión de partidas y la interfaz de usuario por consola.
 *
 * @author Gabriela Cantos, Steizy Fornica, Amelie Moreno
 * @version 2.0 (Refactorizado SOLID)
 */
public class Main {
    public static final String RESET = "\u001B[0m";
    public static final String VERDE = "\u001B[32m";
    public static final String VERDE_OSCURO = "\u001B[38;5;28m";
    public static final String AZUL = "\u001B[34m";
    public static final String AZUL_CLARO = "\u001B[36m";
    public static final String ROJO = "\u001B[31m";
    public static final String AMARILLO = "\u001B[33m";
    public static final String NARANJA = "\u001B[38;5;214m";
    public static final String MARRON = "\u001B[38;5;94m";
    public static final String GRIS = "\u001B[38;5;248m";
    public static final String MORADO = "\u001B[35m";
    public static final String NEGRITA = "\u001B[1m";
    public static final String CIAN = "\u001B[36m";

    private static final Scanner scanner = new Scanner(System.in);
    private static AdministradorUsuario administradorUsuario;
    private static GestorJSON gestorJSON;
    private static Usuario usuarioActual;

    // ⭐⭐ Sistema de dificultades SOLID ⭐⭐
    private static FabricaLaberinto fabricaLaberinto;

    /**
     * Convierte una duración en un formato de tiempo legible (HH:MM:SS)
     */
    private static String formatTiempo(Duration duracion) {
        long horas = duracion.toHours();
        long minutos = duracion.toMinutes() % 60;
        long segundos = duracion.getSeconds() % 60;
        return String.format("%02d:%02d:%02d", horas, minutos, segundos);
    }

    /**
     * Controla el flujo principal de juego durante una partida activa.
     */
    private static void jugarPartida() {
        System.out.println("DEBUG jugarPartida: Iniciando");

        if (usuarioActual == null) {
            System.out.println("ERROR: usuarioActual es null");
            return;
        }

        Partida partida = usuarioActual.getPartida();
        if (partida == null) {
            System.out.println("ERROR: partida es null");
            return;
        }

        Laberinto laberinto = partida.getLaberinto();
        if (laberinto == null) {
            System.out.println("ERROR: laberinto es null");
            return;
        }

        Jugador jugador = partida.getJugador();
        if (jugador == null) {
            System.out.println("ERROR: jugador es null");
            return;
        }

        Posicion posJugador = jugador.getPosicion();
        if (posJugador == null) {
            System.out.println("ERROR: posicion jugador es null");
            return;
        }

        System.out.println("DEBUG: Todo OK, comenzando juego...");

        System.out.println(AMARILLO + "\n╔════════════════════════════════╗");
        System.out.println("║       COMIENZA EL JUEGO        ║");
        System.out.println("╚════════════════════════════════╝" + RESET);

        System.out.println(">> Laberinto: " + laberinto.getFilas() + "x" + laberinto.getColumnas());
        System.out.println(">> Posición jugador: (" + jugador.getPosicion().getX() + "," + jugador.getPosicion().getY() + ")");
        System.out.println(">> Vida: " + jugador.getPuntosDeVida());

        // Verificar que la partida está activa
        if (!partida.isPartidaActiva()) {
            System.out.println(AZUL + ">> Activando partida..." + RESET);
            partida.iniciarPartida();
            partida.setPartidaActiva(true);
        }

        // BUCLE PRINCIPAL DEL JUEGO
        int contadorTurnos = 0;
        while (partida.isPartidaActiva() && jugador.sigueVivo()) {
            contadorTurnos++;
            System.out.println("\n=== TURNO #" + contadorTurnos + " ===");

            try {
                // Mostrar laberinto y estado
                System.out.println("DEBUG: Mostrando laberinto...");
                VisualizarLaberinto visualizador = new VisualizarLaberinto();
                visualizador.mostrarLaberinto(laberinto, jugador.getPosicion());

                mostrarEstadoJugador(jugador);

                Duration tiempoTranscurrido = partida.obtenerTiempoTranscurrido();
                System.out.println(AZUL_CLARO + "⏱️  Tiempo: " + AMARILLO + formatTiempo(tiempoTranscurrido) + RESET);

                // Leer movimiento
                System.out.print(AZUL + "Ingrese movimiento (W/A/S/D) o X para salir: " + RESET);
                String tecla = scanner.nextLine().trim().toLowerCase();

                // Manejar salida
                if (tecla.equals("x")) {
                    System.out.println(AMARILLO + "¿Está seguro de que quiere salir? (S/N): " + RESET);
                    String confirmacion = scanner.nextLine().trim().toLowerCase();
                    if (confirmacion.equals("s")) {
                        partida.pausarTiempo();
                        System.out.println(AZUL + ">> Tiempo pausado" + RESET);
                        guardarPartida();
                        return;
                    }
                    continue;
                }

                DireccionMovimiento direccion = DireccionMovimiento.desdeTecla(tecla);

                if (direccion != null) {
                    boolean movimientoExitoso = direccion.intentarMover(jugador, laberinto);

                    if (movimientoExitoso) {
                        // Verificar si llegó a la meta
                        Posicion posicionMeta = laberinto.getMeta();
                        if (posicionMeta != null) {
                            Celda meta = laberinto.getCelda(posicionMeta.getX(), posicionMeta.getY());

                            if (meta != null && meta.isVisitada()) {
                                finalizarPartida(true);
                                return;
                            }
                        }

                        guardarPartida();

                        // Verificar si el jugador murió
                        if (!jugador.sigueVivo()) {
                            finalizarPartida(false);
                            return;
                        }
                    } else {
                        System.out.println(ROJO + ">> Movimiento bloqueado" + RESET);
                    }
                } else {
                    System.out.println(ROJO + ">> Movimiento inválido. Use W,A,S,D o X para salir" + RESET);
                    continue;
                }
            } catch (Exception e) {
                System.out.println(ROJO + ">> Error durante el juego: " + e.getMessage() + RESET);
                e.printStackTrace();
                System.out.print(AMARILLO + "Presione Enter para continuar..." + RESET);
                scanner.nextLine();
                break;
            }
        }

        if (!partida.isPartidaActiva()) {
            System.out.println(ROJO + ">> ERROR: La partida no se activó correctamente" + RESET);
        }

        if (!jugador.sigueVivo()) {
            System.out.println(ROJO + ">> El jugador ha muerto" + RESET);
        }

        System.out.println("DEBUG: Fin de jugarPartida()");
    }

    /**
     * Muestra el estado actual del jugador
     */
    private static void mostrarEstadoJugador(Jugador jugador) {
        String colorVida = jugador.getPuntosDeVida() > 50 ? VERDE + NEGRITA :
                jugador.getPuntosDeVida() > 25 ? AMARILLO + NEGRITA : ROJO + NEGRITA;

        System.out.println(AZUL + NEGRITA + "\n┌─────────────────────────────┐" + RESET);
        System.out.println(AZUL + NEGRITA + "│     ESTADO DEL JUGADOR      │" + RESET);
        System.out.println(AZUL + NEGRITA + "├─────────────────────────────┤" + RESET);
        System.out.printf(AZUL + NEGRITA + "│ " + colorVida + "Vida: %-21s " + AZUL + NEGRITA + "│\n" + RESET, jugador.getPuntosDeVida() + "/100");
        System.out.printf(AZUL + NEGRITA + "│ " + AZUL_CLARO + NEGRITA + "Cristales: %-16s " + AZUL + NEGRITA + "│\n" + RESET, jugador.getCristalesRecolectados());
        System.out.printf(AZUL + NEGRITA + "│ " + GRIS + NEGRITA + "Llave Salida: %-25s " + AZUL + NEGRITA + "│\n" + RESET, (jugador.isObtuvoLlaveSalida() ? VERDE + "SÍ" : ROJO + "NO"));
        System.out.printf(AZUL + NEGRITA + "│ " + GRIS + NEGRITA + "Llave Bomba: %-25s " + AZUL + NEGRITA + "│\n" + RESET, (jugador.isObtuvoLlaveBomba() ? VERDE + "SÍ" : ROJO + "NO"));
        System.out.printf(AZUL + NEGRITA + "│ " + GRIS + NEGRITA + "Bombas: %-25s " + AZUL + NEGRITA + "│\n" + RESET, jugador.getBombasRecolectadas());
        System.out.printf(AZUL + NEGRITA + "│ " + ROJO + NEGRITA + "Trampas: %-18s " + AZUL + NEGRITA + "│\n" + RESET, jugador.getTrampasActivadas());
        System.out.println(AZUL + NEGRITA + "└─────────────────────────────┘" + RESET);
    }

    /**
     * Guarda el estado actual de la partida
     */
    private static void guardarPartida() {
        try {
            gestorJSON.guardarEstadoCompleto(usuarioActual);
        } catch (IOException e) {
            System.out.println(ROJO + ">> Error al guardar partida: " + e.getMessage() + RESET);
        }
    }

    /**
     * Finaliza la partida actual
     */
    private static void finalizarPartida(boolean victoria) {
        Partida partida = usuarioActual.getPartida();
        Jugador jugador = partida.getJugador();
        Laberinto laberinto = partida.getLaberinto();

        // Finalizar partida y obtener tiempo
        partida.pausarTiempo();
        Duration tiempoJugado = partida.finalizarPartida();
        partida.setPartidaActiva(false);
        if (victoria) {
            System.out.print(AMARILLO + "Presione Enter para continuar..." + RESET);
            scanner.nextLine();
            System.out.println(VERDE + "\n╔═══════════════════════════════╗");
            System.out.println("║    ¡FELICIDADES! HAS GANADO   ║");
            System.out.println("╚═══════════════════════════════╝" + RESET);
        } else {
            System.out.println(ROJO + "\n╔════════════════════════════════╗");
            System.out.println("║          GAME OVER             ║");
            System.out.println("║        Has perdido             ║");
            System.out.println("╚════════════════════════════════╝" + RESET);
        }

        // Obtener información del laberinto
        int tamanioLaberintoX = laberinto.getFilas();
        int tamanioLaberintoY = laberinto.getColumnas();
        String dificultad = laberinto.getDificultad();

        // Calcular elementos totales en el laberinto
        int cristalesTotales = laberinto.contarCeldasDeTipo(Cristal.class);
        int trampasTotales = laberinto.contarCeldasDeTipo(Trampa.class);
        int vidasExtraTotales = laberinto.contarCeldasDeTipo(VidaExtra.class);
        int llavesTotales = laberinto.contarCeldasDeTipo(Llave.class);

        // Obtener elementos recolectados por el jugador
        int cristalesRecolectados = jugador.getCristalesRecolectados();
        int vidasExtraRecolectadas = jugador.getVidasExtraRecolectadas();
        int llavesSalidaRecolectadas = jugador.getLlaveSalidaRecolectada();
        int llavesBombaRecolectadas = jugador.getLlaveBombaRecolectada();


        // Crear estadística completa
        Estadistica estadistica = new Estadistica(
                partida.getTiempoInicio(),
                partida.getTiempoFinal(),
                tamanioLaberintoX,
                tamanioLaberintoY,
                dificultad,
                cristalesRecolectados,
                cristalesTotales,
                jugador.getPuntosDeVida(),
                jugador.getTrampasActivadas(),
                trampasTotales,
                vidasExtraRecolectadas,
                vidasExtraTotales,
                llavesSalidaRecolectadas,
                llavesBombaRecolectadas,
                tiempoJugado,
                victoria
        );

        // Mostrar estadísticas
        estadistica.mostrarEstadistica();
        System.out.print(AMARILLO + "Presione Enter para continuar..." + RESET);
        scanner.nextLine();

        // Guardar estadística
        try {
            gestorJSON.guardarEstadistica(usuarioActual, estadistica);
        } catch (IOException e) {
            System.out.println(ROJO + ">> Error al guardar estadística: " + e.getMessage() + RESET);
        }

        // Limpiar partida actual
        usuarioActual.setPartida(null);
    }
    /**
     * Lee y valida un número entero
     */
    private static int leerEntero() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print(ROJO + ">> Ingrese un número válido: " + RESET);
            }
        }
    }

    /**
     * Muestra el menú de selección de dificultad
     */
    private static String seleccionarDificultad() {
        System.out.println(VERDE + "\n┌─────────────────────────────┐");
        System.out.println("│    SELECCIONAR DIFICULTAD    │");
        System.out.println("├─────────────────────────────┤" + RESET);

        String[] dificultades = FabricaEstrategias.getDificultadesDisponibles();
        for (int i = 0; i < dificultades.length; i++) {
            System.out.printf(AZUL + "│ " + NEGRITA + "%d. %-25s " + AZUL + "│\n" + RESET,
                    i + 1, dificultades[i]);
        }

        System.out.println(AZUL + "└─────────────────────────────┘" + RESET);
        System.out.print(NEGRITA + AMARILLO + "Seleccione una opción [" + VERDE + "1-" + dificultades.length + AMARILLO + "]: " + RESET);

        int opcion = leerEntero();
        if (opcion < 1 || opcion > dificultades.length) {
            System.out.println(ROJO + ">> Opción inválida, se usará Fácil por defecto" + RESET);
            return "Fácil";
        }

        return dificultades[opcion - 1];
    }

    /**
     * Crea un nuevo laberinto con dificultad seleccionada
     */
    private static Laberinto crearLaberintoConDificultad(String nombreDificultad) {
        try {
            System.out.println(VERDE + ">> Generando laberinto con dificultad: " + nombreDificultad + RESET);

            // Obtener estrategia para mostrar detalles
            EstrategiaElementos estrategia = FabricaEstrategias.crear(nombreDificultad);
            System.out.println("DEBUG: Estrategia: " + estrategia.getNombre());
            System.out.println("DEBUG: Porcentaje: " + estrategia.getPorcentajePerdidaVida() + "%");

            // Configurar la fábrica para la dificultad seleccionada
            ConstructorLaberinto constructor = new ConstructorLaberinto()
                    .conDificultad(nombreDificultad);

            FabricaLaberinto fabrica = constructor.construir();
            Laberinto laberinto = fabrica.crear();

            // Mostrar información del laberinto generado
            System.out.println(VERDE + ">> Laberinto generado exitosamente" + RESET);
            System.out.println(VERDE + ">> Tamaño: " + laberinto.getFilas() + "x" + laberinto.getColumnas());
            System.out.println(VERDE + ">> Dificultad: " + laberinto.getDificultad());
            System.out.println(VERDE + ">> Trampas: " + laberinto.getTrampas());
            System.out.println(VERDE + ">> Energía: " + laberinto.getEnergia());
            System.out.println(VERDE + ">> Cristales: " + laberinto.getCristales());
            System.out.println(VERDE + ">> Bombas: " + estrategia.getBomba());
            System.out.println(VERDE + ">> Muros Rojos: " + estrategia.getMuroRojo());
            System.out.println(VERDE + ">> Porcentaje efecto: " +
                    laberinto.getPorcentajePerdidaVida() + "%");

            return laberinto;

        } catch (Exception e) {
            System.out.println(ROJO + ">> Error al generar laberinto: " + e.getMessage() + RESET);
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Muestra y gestiona el menú principal del juego
     */
    private static void mostrarMenuJuego() {
        while (usuarioActual != null) {
            System.out.println(AZUL + "\n╔════════════════════════════════╗");
            System.out.println("║" + AZUL_CLARO + NEGRITA + "         MENÚ PRINCIPAL         " + RESET + AZUL + "║");
            System.out.println("╠════════════════════════════════╣" + RESET);
            System.out.println(AZUL + "║" + AZUL + NEGRITA + "  1. Jugar laberinto nuevo      " + AZUL + "║");
            System.out.println(AZUL + "║" + AZUL_CLARO + NEGRITA + "  2. Jugar laberinto guardado   " + AZUL + "║");
            System.out.println(AZUL + "║" + MORADO + NEGRITA + "  3. Ver estadísticas           " + AZUL + "║");
            System.out.println(AZUL + "║" + GRIS + NEGRITA + "  4. Cerrar sesión              " + AZUL + "║");
            System.out.println(AZUL + "╚════════════════════════════════╝" + RESET);
            System.out.print(NEGRITA + AMARILLO + "Seleccione una opción [" + VERDE + "1-4" + AMARILLO + "]: " + RESET);

            int opcion = leerEntero();

            switch (opcion) {
                case 1 -> {
                    System.out.println(VERDE + "\n┌─────────────────────────────┐");
                    System.out.println("│       NUEVO LABERINTO       │");
                    System.out.println("└─────────────────────────────┘" + RESET);

                    // Seleccionar dificultad
                    String dificultad = seleccionarDificultad();

                    // Crear laberinto
                    Laberinto laberinto = crearLaberintoConDificultad(dificultad);
                    if (laberinto == null) {
                        System.out.println(ROJO + ">> No se pudo crear el laberinto" + RESET);
                        continue;
                    }

                    // Crear jugador en posición inicial
                    Posicion posicionInicial = laberinto.getInicio();
                    Jugador jugador = new Jugador(posicionInicial);

                    // Crear partida
                    Partida partida = new Partida();
                    partida.setLaberinto(laberinto);
                    partida.setJugador(jugador);
                    partida.iniciarPartida();

                    usuarioActual.setPartida(partida);

                    System.out.println(VERDE + ">> Partida creada exitosamente" + RESET);

                    System.out.print(AMARILLO + "Presione Enter para comenzar a jugar..." + RESET);
                    scanner.nextLine();

                    jugarPartida();
                }

                case 2 -> {
                    System.out.println(AZUL + "\n┌─────────────────────────────┐");
                    System.out.println("│     LABERINTO GUARDADO      │");
                    System.out.println("└─────────────────────────────┘" + RESET);

                    try {
                        String correo = administradorUsuario.obtenerCorreoDescifrado(usuarioActual);
                        System.out.println(VERDE + ">> Buscando partida para: " + correo + RESET);

                        Usuario usuarioCargado = gestorJSON.cargarPartidaUsuario(correo);

                        if (usuarioCargado != null && usuarioCargado.getPartida() != null) {
                            System.out.println(VERDE + ">> Partida encontrada" + RESET);

                            usuarioActual = usuarioCargado;
                            Partida partida = usuarioActual.getPartida();

                            // Activar la partida
                            if (!partida.isPartidaActiva()) {
                                System.out.println(VERDE + ">> Activando partida..." + RESET);

                                partida.reanudarTiempo();
                                partida.setPartidaActiva(true);
                            }


                            System.out.println(VERDE + ">> Partida cargada exitosamente" + RESET);
                            System.out.print(AMARILLO + "Presione Enter para comenzar a jugar..." + RESET);
                            scanner.nextLine();

                            jugarPartida();

                        } else {
                            System.out.println(ROJO + ">> No hay partida guardada" + RESET);
                            System.out.print(AMARILLO + "Presione Enter para continuar..." + RESET);
                            scanner.nextLine();
                        }
                    } catch (Exception e) {
                        System.out.println(ROJO + ">> Error crítico al cargar partida: " + e.getMessage() + RESET);
                        System.out.print(AMARILLO + "Presione Enter para continuar..." + RESET);
                        scanner.nextLine();
                    }
                }

                case 3 -> {
                    ArrayList<Estadistica> estadisticas = usuarioActual.getEstadisticas();

                    if (estadisticas == null || estadisticas.isEmpty()) {
                        System.out.println(AMARILLO + "No hay estadísticas disponibles" + RESET);
                        continue;
                    }

                    System.out.println(NEGRITA + MORADO + "╔══════════════════════════════════════════════════════════════════════════════════════════════╗");
                    System.out.println("║                                  HISTORIAL DE ESTADÍSTICAS                                   ║");
                    System.out.println("╠══════╦══════════╦══════════════════╦══════════════════════╦════════════════╦═════════════════╣");
                    System.out.println("║" + CIAN + "  #   " + MORADO + "║" + CIAN + "  Tiempo  " + MORADO + "║" + CIAN + "      Tamaño      " + MORADO + "║" + CIAN + "       Cristales      " + MORADO + "║" + CIAN + "      Vida      " + MORADO + "║" + CIAN + "     Trampas     " + MORADO + "║");
                    System.out.println("╠══════╬══════════╬══════════════════╬══════════════════════╬════════════════╬═════════════════╣" + RESET);

                    for (int i = 0; i < estadisticas.size(); i++) {
                        Estadistica estadistica = estadisticas.get(i);

                        String mostrarTiempo = "N/A";
                        if (estadistica.getTiempoJugado() != null) {
                            Duration tiempo = estadistica.getTiempoJugado();
                            long horas = tiempo.toHours();
                            long minutos = tiempo.toMinutes() % 60;
                            long segundos = tiempo.getSeconds() % 60;
                            mostrarTiempo = String.format("%02d:%02d:%02d", horas, minutos, segundos);
                        } else if (estadistica.getTiempoInicio() != null && estadistica.getTiempoFinal() != null) {
                            Duration duracion = Duration.between(estadistica.getTiempoInicio(), estadistica.getTiempoFinal());
                            long horas = duracion.toHours();
                            long minutos = duracion.toMinutes() % 60;
                            long segundos = duracion.getSeconds() % 60;
                            mostrarTiempo = String.format("%02d:%02d:%02d", horas, minutos, segundos);
                        }

                        String colorVida = estadistica.getPuntosDeVida() > 50 ? VERDE :
                                estadistica.getPuntosDeVida() > 25 ? AMARILLO : ROJO;

                        System.out.printf(MORADO + "║" + RESET + "  %-2d  " + MORADO + "║ " + RESET + "%-8s " + MORADO + "║ " + RESET + "      %-2dx%-2d      " + MORADO + "║ " + AZUL + "         %-2d          " + MORADO + "║ " + colorVida + "    %-3d/100    " + MORADO + "║ " + ROJO + "        %-2d      " + MORADO + "║\n" + RESET,
                                i + 1,
                                mostrarTiempo,
                                estadistica.getFilas(),  // Cambiado de getTamanoDeMatrizX()
                                estadistica.getColumnas(), // Cambiado de getTamanoDeMatrizY()
                                estadistica.getCristalesRecolectados(),
                                estadistica.getPuntosDeVida(),
                                estadistica.getTrampasActivadas()
                        );

                        if (i < estadisticas.size() - 1) {
                            System.out.println(MORADO + "╠══════╬══════════╬══════════════════╬══════════════════════╬════════════════╬═════════════════╣" + RESET);
                        }
                    }

                    System.out.println(MORADO + "╚══════╩══════════╩══════════════════╩══════════════════════╩════════════════╩═════════════════╝" + RESET);
                    System.out.print(AMARILLO + "\nPresione Enter para continuar..." + RESET);
                    scanner.nextLine();
                }

                case 4 -> {
                    usuarioActual = null;
                    break;
                }

                default -> {
                    System.out.println(ROJO + ">> Opción inválida" + RESET);
                }
            }
        }
    }

    /**
     * Punto de entrada principal del programa Maze Hunter.
     */
    public static void main(String[] args) {
        try {
            // Inicializar con lista vacía
            ArrayList<Usuario> usuarios = new ArrayList<>();
            administradorUsuario = new AdministradorUsuario(usuarios);
            gestorJSON = new GestorJSON(administradorUsuario);

            // Crear archivo JSON si no existe
            gestorJSON.crearArchivoJson();

            // Cargar usuarios existentes
            usuarios = new ArrayList<>(gestorJSON.cargarTodosLosUsuarios());
            administradorUsuario.setUsuarios(usuarios);

            System.out.println(VERDE + ">> Sistema inicializado correctamente" + RESET);

            // Inicializar sistema de dificultades SOLID
            inicializarSistemaDificultades();

        } catch (Exception e) {
            System.out.println(ROJO + ">> Error al inicializar el sistema: " + e.getMessage() + RESET);
            e.printStackTrace();
        }

        int opcion = 0;
        while (opcion != 3) {
            mostrarLogo();

            System.out.println(RESET + "                     Elaborado por " +
                    "\n    Gabriela Cantos, Steizy Fornica y Amelie Moreno" + RESET);
            System.out.println(RESET + "          ╔════════════════════════════════╗" + RESET);
            System.out.printf(RESET + "          ║" + NEGRITA + AMARILLO + "   %-28s " + RESET + RESET + "║\n" + RESET, "1. REGISTRARSE");
            System.out.printf(RESET + "          ║" + NEGRITA + VERDE + "   %-28s " + RESET + RESET + "║\n" + RESET, "2. INICIAR SESIÓN");
            System.out.printf(RESET + "          ║" + NEGRITA + ROJO + "   %-28s " + RESET + RESET + "║\n" + RESET, "3. SALIR");
            System.out.println(RESET + "          ╚════════════════════════════════╝" + RESET);
            System.out.print(NEGRITA + AMARILLO + "Seleccione una opción [" + VERDE + "1-3" + AMARILLO + "]: " + RESET);

            opcion = leerEntero();

            switch (opcion) {
                case 1 -> registrarUsuario();
                case 2 -> iniciarSesion();
                case 3 -> {
                    System.out.println(MARRON + ">> ¡Hasta pronto!" + RESET);
                    return;
                }
                default -> System.out.println(ROJO + ">> Opción inválida" + RESET);
            }
        }
    }

    /**
     * Inicializa el sistema de dificultades SOLID
     */
    private static void inicializarSistemaDificultades() {
        try {
            // Configurar fábrica por defecto (se puede reconfigurar por usuario)
            ConstructorLaberinto constructor = new ConstructorLaberinto()
                    .conDificultad("Fácil"); // Dificultad por defecto

            fabricaLaberinto = constructor.construir();
            System.out.println(VERDE + ">> Sistema de dificultades inicializado" + RESET);

        } catch (Exception e) {
            System.out.println(ROJO + ">> Error al inicializar sistema de dificultades: " + e.getMessage() + RESET);
        }
    }

    /**
     * Muestra el logo del juego
     */
    private static void mostrarLogo() {
        System.out.println(GRIS + "╔══════════════════════════════════════════════════════╗" + RESET);
        System.out.println(AMARILLO + "          ███╗   ███╗" + NARANJA + " █████╗" + VERDE + " ███████╗" + VERDE_OSCURO + "███████╗" + RESET);
        System.out.println(AMARILLO + "          ████╗ ████║" + NARANJA + "██╔══██╗" + VERDE + "╚══███╔╝" + VERDE_OSCURO + "██╔════╝" + RESET);
        System.out.println(AMARILLO + "          ██╔████╔██║" + NARANJA + "███████║" + VERDE + "  ███╔╝ " + VERDE_OSCURO + "█████╗  " + RESET);
        System.out.println(AMARILLO + "          ██║╚██╔╝██║" + NARANJA + "██╔══██║" + VERDE + " ███╔╝  " + VERDE_OSCURO + "██╔══╝  " + RESET);
        System.out.println(AMARILLO + "          ██║ ╚═╝ ██║" + NARANJA + "██║  ██║" + VERDE + "███████╗" + VERDE_OSCURO + "███████╗" + RESET);
        System.out.println(AMARILLO + "          ╚═╝     ╚═╝" + NARANJA + "╚═╝  ╚═╝" + VERDE + "╚══════╝" + VERDE_OSCURO + "╚══════╝" + RESET);
        System.out.println(VERDE_OSCURO + "  ██╗  ██╗" + AMARILLO + "██╗   ██╗" + NARANJA + "███╗   ██╗" + VERDE + "████████╗" + AMARILLO + "███████╗" + NARANJA + "██████╗" + RESET);
        System.out.println(VERDE_OSCURO + "  ██║  ██║" + AMARILLO + "██║   ██║" + NARANJA + "████╗  ██║" + VERDE + "╚══██╔══╝" + AMARILLO + "██╔════╝" + NARANJA + "██╔══██╗" + RESET);
        System.out.println(VERDE_OSCURO + "  ███████║" + AMARILLO + "██║   ██║" + NARANJA + "██╔██╗ ██║" + VERDE + "   ██║   " + AMARILLO + "█████╗  " + NARANJA + "█████╔╝" + RESET);
        System.out.println(VERDE_OSCURO + "  ██╔══██║" + AMARILLO + "██║   ██║" + NARANJA + "██║╚██╗██║" + VERDE + "   ██║   " + AMARILLO + "██╔══╝  " + NARANJA + "██╔══██╗" + RESET);
        System.out.println(VERDE_OSCURO + "  ██║  ██║" + AMARILLO + "╚██████╔╝" + NARANJA + "██║ ╚████║" + VERDE + "   ██║   " + AMARILLO + "███████╗" + NARANJA + "██║  ██║" + RESET);
        System.out.println(VERDE_OSCURO + "  ╚═╝  ╚═╝" + AMARILLO + " ╚═════╝ " + NARANJA + "╚═╝  ╚═══╝" + VERDE + "   ╚═╝   " + AMARILLO + "╚══════╝" + NARANJA + "╚═╝  ╚═╝" + RESET);
        System.out.println(GRIS + "╚══════════════════════════════════════════════════════╝" + RESET);
    }

    /**
     * Registra un nuevo usuario
     */
    private static void registrarUsuario() {
        System.out.println(VERDE + "\n┌─────────────────────────────┐");
        System.out.println("│         REGISTRARSE         │");
        System.out.println("└─────────────────────────────┘" + RESET);

        System.out.print(AZUL + "Ingrese su correo electrónico: " + RESET);
        String correo = scanner.nextLine().trim();

        Usuario nuevoUsuario = administradorUsuario.buscarUsuario(correo.toLowerCase());
        if (nuevoUsuario != null) {
            System.out.println(ROJO + ">> Error: El correo ya está registrado" + RESET);
            System.out.print(AMARILLO + "¿Quieres recuperar la contraseña? (S/N): " + RESET);
            String confirmacion = scanner.nextLine().trim().toLowerCase();
            if (confirmacion.equals("s")) {
                administradorUsuario.recuperarContrasenia(correo);
            }
            return;
        }

        System.out.print(AZUL + "Ingrese su contraseña: " + RESET);
        String contrasenia = scanner.nextLine();

        System.out.print(AZUL + "Repita su contraseña: " + RESET);
        String confirmarContrasenia = scanner.nextLine();

        if (!contrasenia.equals(confirmarContrasenia)) {
            System.out.println(ROJO + ">> Las contraseñas no coinciden" + RESET);
            System.out.print(AMARILLO + "Presione Enter para continuar..." + RESET);
            scanner.nextLine();
            return;
        }

        nuevoUsuario = administradorUsuario.registrar(correo, contrasenia);
        if (nuevoUsuario != null) {
            try {
                gestorJSON.guardarEstadoCompleto(nuevoUsuario);
                System.out.println(VERDE + ">> Usuario registrado exitosamente" + RESET);
            } catch (IOException e) {
                System.out.println(ROJO + ">> Error al guardar usuario: " + e.getMessage() + RESET);
            }
        }
    }

    /**
     * Inicia sesión de usuario
     */
    private static void iniciarSesion() {
        System.out.println(AZUL + "\n┌─────────────────────────────┐");
        System.out.println("│       INICIAR SESIÓN        │");
        System.out.println("└─────────────────────────────┘" + RESET);

        System.out.print(AZUL + "Correo electrónico: " + RESET);
        String correo = scanner.nextLine().trim();

        System.out.print(AZUL + "Contraseña: " + RESET);
        System.out.print(AMARILLO + "\nPresione 1 para recuperar contraseña: \n" + RESET);
        String contrasenia = scanner.nextLine().trim();

        if(contrasenia.equals("1")) {
            administradorUsuario.recuperarContrasenia(correo);
            System.out.print(AMARILLO + "Presione Enter para continuar..." + RESET);
            scanner.nextLine();
            return;
        }

        if (administradorUsuario.validarUsuario(correo, contrasenia)) {
            usuarioActual = administradorUsuario.buscarUsuario(correo);
            System.out.println(VERDE + ">> ¡Bienvenido " + correo.toLowerCase() + "!" + RESET);
            mostrarMenuJuego();
        } else {
            System.out.println(ROJO + ">> Credenciales inválidas" + RESET);
            System.out.print(AMARILLO + "Presione Enter para continuar..." + RESET);
            scanner.nextLine();
        }
    }
}