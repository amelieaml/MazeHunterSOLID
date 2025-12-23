public class VisualizarLaberinto {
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

    public void mostrarLaberinto(Laberinto laberinto, Posicion posicion) {
        System.out.println("\n=== LABERINTO " + laberinto.getFilas()  + "x" + laberinto.getColumnas()+ " ===");
        System.out.println("S=Inicio  X=Meta  #=Muro  T=Trampa");
        System.out.println("+=Vida  L=Llave  C=Cristal  @=Jugador\n");
        System.out.println("Posición jugador: (" + posicion.getX() + "," + posicion.getY() + ")");
        System.out.println("Dificultad: " + laberinto.getDificultad());
        Celda[][] matriz = laberinto.getMatriz();
        // Verificar que la matriz existe
        if (matriz == null) {
            System.out.println(ROJO + "ERROR: Matriz es null" + RESET);
            return;
        }

        // Verificar dimensiones
        int filas = laberinto.getFilas();
        int columnas = laberinto.getColumnas();
        if (matriz.length != filas) {
            System.out.println(AMARILLO + "ADVERTENCIA: matriz.length (" + matriz.length + ") != filas (" + filas + ")" + RESET);
            filas = matriz.length; // Ajustar
        }

        for (int i = 0; i < filas; i++) {
            // Verificar que cada fila existe
            if (matriz[i] == null) {
                System.out.println(ROJO + "ERROR: Fila " + i + " es null" + RESET);
                continue;
            }

            int colsEstaFila = matriz[i].length;
            if (colsEstaFila != columnas) {
                System.out.println(AMARILLO + "ADVERTENCIA: Fila " + i + " tiene " + colsEstaFila + " columnas, esperadas: " + columnas + RESET);
            }

            int columnasAUsar = Math.min(colsEstaFila, columnas);

            for (int j = 0; j < columnasAUsar; j++) {
                if (i == posicion.getX() && j == posicion.getY()) {
                    System.out.print(AMARILLO + "@ " + RESET); // Jugador
                } else {
                    Celda celda = matriz[i][j];
                    if (celda == null) {
                        System.out.print(GRIS + "# " + RESET);
                    } else if (celda instanceof Muro) {
                        System.out.print(GRIS + "# " + RESET);
                    } else if (celda instanceof Inicio) {
                        System.out.print(VERDE + "S " + RESET);
                    } else if (celda instanceof Meta) {
                        System.out.print(MORADO + "X " + RESET);
                    } else if (celda instanceof Trampa) {
                        System.out.print(NARANJA + "T " + RESET);
                    } else if (celda instanceof VidaExtra) {
                        System.out.print(AZUL_CLARO + "+ " + RESET);
                    } else if (celda instanceof Llave) {
                        System.out.print(AMARILLO + "L " + RESET);
                    } else if (celda instanceof Cristal) {
                        System.out.print(MORADO + "C " + RESET);
                    } else if (celda instanceof CaminoLibre) {
                        System.out.print(". ");
                    } else if (celda instanceof MuroRojo) {
                        System.out.print(ROJO + "& " + RESET);
                    } else if (celda instanceof Bomba) {
                        System.out.print( VERDE+ "B " + RESET);
                    } else if (celda instanceof LLaveBomba) {
                        System.out.print( AMARILLO+ "LB " + RESET);
                    } else {
                        System.out.print("? ");
                    }
                }
            }

            // Si la fila es más corta, completar con #
            for (int j = columnasAUsar; j < columnas; j++) {
                System.out.print(GRIS + "# " + RESET);
            }

            System.out.println();
        }
        System.out.println(); // Línea en blanco al final
    }

}
