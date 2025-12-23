import java.util.*;

/**
 * Genera la estructura básica del laberinto usando backtracking
 */
public class GeneradorBacktracking implements GeneradorLaberinto {
    private final Random random;

    public GeneradorBacktracking() {
        this.random = new Random();
    }

    public GeneradorBacktracking(Random random) {
        this.random = random;
    }

    @Override
    public LaberintoBase generar(int filas, int columnas) {
        // Validar dimensiones impares
        if (filas % 2 == 0 || columnas % 2 == 0) {
            throw new IllegalArgumentException(
                    "Filas y columnas deben ser impares para backtracking. Recibido: " +
                            filas + "x" + columnas
            );
        }

        Celda[][] matriz = new Celda[filas][columnas];

        // Inicializar todo como muro
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                matriz[i][j] = FabricaCelda.crear("MURO");
            }
        }

        // Generar inicio aleatorio (posición impar)
        int inicioX = random.nextInt((filas - 2) / 2) * 2 + 1;
        int inicioY = random.nextInt((columnas - 2) / 2) * 2 + 1;

        inicioX = Math.min(inicioX, filas - 2);
        inicioY = Math.min(inicioY, columnas - 2);

        matriz[inicioX][inicioY] = FabricaCelda.crear("INICIO");
        Posicion inicio = new Posicion(inicioX, inicioY);

        // Generar caminos con backtracking
        generarRecursivo(matriz, inicioX, inicioY, filas, columnas);

        // Generar meta lejos del inicio
        Posicion meta = generarMeta(matriz, inicio, filas, columnas);
        matriz[meta.getX()][meta.getY()] = FabricaCelda.crear("META");

        return new LaberintoBase(filas, columnas, matriz, inicio, meta);
    }

    private void generarRecursivo(Celda[][] matriz, int x, int y,
                                  int maxFilas, int maxColumnas) {
        int[][] direcciones = {{-2, 0}, {0, 2}, {2, 0}, {0, -2}};
        List<int[]> listaDir = new ArrayList<>(Arrays.asList(direcciones));
        Collections.shuffle(listaDir);

        for (int[] dir : listaDir) {
            int nuevoX = x + dir[0];
            int nuevoY = y + dir[1];

            if (esPosicionValida(nuevoX, nuevoY, maxFilas, maxColumnas) &&
                    esMuro(matriz[nuevoX][nuevoY])) {

                // Romper muro intermedio
                int muroX = x + dir[0] / 2;
                int muroY = y + dir[1] / 2;
                matriz[muroX][muroY] = FabricaCelda.crear("CAMINO");

                // Crear nuevo camino
                matriz[nuevoX][nuevoY] = FabricaCelda.crear("CAMINO");

                // Continuar recursivamente
                generarRecursivo(matriz, nuevoX, nuevoY, maxFilas, maxColumnas);
            }
        }
    }

    private Posicion generarMeta(Celda[][] matriz, Posicion inicio,
                                 int maxFilas, int maxColumnas) {
        List<Posicion> caminosLejanos = new ArrayList<>();
        int mejorDistancia = -1;
        Posicion mejorPosicion = null;

        // Buscar todas las celdas de camino
        for (int i = 1; i < maxFilas - 1; i += 2) {
            for (int j = 1; j < maxColumnas - 1; j += 2) {
                if (esCaminoLibre(matriz[i][j]) &&
                        (i != inicio.getX() || j != inicio.getY())) {

                    int distancia = Math.abs(i - inicio.getX()) +
                            Math.abs(j - inicio.getY());

                    if (distancia > mejorDistancia) {
                        mejorDistancia = distancia;
                        mejorPosicion = new Posicion(i, j);
                    }

                    if (distancia > (maxFilas + maxColumnas) / 3) {
                        caminosLejanos.add(new Posicion(i, j));
                    }
                }
            }
        }

        // Preferir posiciones lejanas
        if (!caminosLejanos.isEmpty()) {
            return caminosLejanos.get(random.nextInt(caminosLejanos.size()));
        }

        // Fallback a la mejor posición encontrada
        if (mejorPosicion != null) {
            return mejorPosicion;
        }

        // Último recurso: esquina opuesta
        return new Posicion(maxFilas - 2, maxColumnas - 2);
    }

    private boolean esPosicionValida(int x, int y, int maxFilas, int maxColumnas) {
        return x >= 1 && x < maxFilas - 1 && y >= 1 && y < maxColumnas - 1;
    }

    private boolean esMuro(Celda celda) {
        return celda instanceof Muro;
    }

    private boolean esCaminoLibre(Celda celda) {
        return celda instanceof CaminoLibre;
    }
}