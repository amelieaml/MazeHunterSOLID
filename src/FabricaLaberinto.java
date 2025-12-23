/**
 * Responsabilidad única: Orquestar la creación de laberintos
 * Depende de abstracciones, no de implementaciones concretas (DIP)
 */
public class FabricaLaberinto {
    private final GeneradorLaberinto generador;
    private final DistribuidorElementos distribuidorCaminos;
    private final DistribuidorElementos distribuidorMuros;
    private final EstrategiaElementos estrategia;

    public FabricaLaberinto(GeneradorLaberinto generador,
                            DistribuidorElementos distribuidorCaminos,
                            DistribuidorElementos distribuidorMuros,
                            EstrategiaElementos estrategia) {
        this.generador = generador;
        this.distribuidorCaminos = distribuidorCaminos;
        this.distribuidorMuros = distribuidorMuros;
        this.estrategia = estrategia;

        // IMPORTANTE: Configurar porcentaje ANTES de crear cualquier celda
        FabricaCelda.configurarPorcentaje(estrategia.getPorcentajePerdidaVida());
    }

    public Laberinto crear() {
        // 1. Generar dimensiones según estrategia
        int filas = generarFilas();
        int columnas = generarColumnas(filas);

        System.out.println("DEBUG: Generando laberinto " + filas + "x" + columnas +
                " con dificultad " + estrategia.getNombre());

        // 2. Generar estructura básica del laberinto
        LaberintoBase laberintoBase = generador.generar(filas, columnas);

        // 3. Obtener matriz para distribuir elementos
        Celda[][] matriz = laberintoBase.getMatriz();

        // 4. Distribuir elementos según estrategia
        System.out.println("DEBUG: Distribuyendo elementos en caminos...");
        distribuidorCaminos.distribuir(matriz, filas, columnas, estrategia);

        System.out.println("DEBUG: Distribuyendo elementos en muros...");
        distribuidorMuros.distribuir(matriz, filas, columnas, estrategia);

        // 5. Crear y retornar laberinto completo
        return new Laberinto(
                filas,
                columnas,
                matriz,
                laberintoBase.getInicio(),
                laberintoBase.getMeta(),
                estrategia.getNombre(),
                estrategia.getPorcentajePerdidaVida(),
                estrategia.getTrampas(filas),
                estrategia.getEnergia(filas),
                estrategia.getCristales(),
                estrategia.getLlaveSalida(),
                estrategia.getLlaveBomba()
        );
    }

    private int generarFilas() {
        int min = estrategia.getMinFilas();
        int max = estrategia.getMaxFilas();
        java.util.Random random = new java.util.Random();
        int filas = random.nextInt(max - min + 1) + min;

        // Asegurar que sea impar para el algoritmo de backtracking
        return (filas % 2 == 0) ? filas + 1 : filas;
    }

    private int generarColumnas(int filas) {
        int min = estrategia.getMinColumnas();
        int max = estrategia.getMaxColumnas();
        java.util.Random random = new java.util.Random();
        int columnas = random.nextInt(max - min + 1) + min;

        // Mantener proporción rectangular (no cuadrado)
        // Asegurar que sea impar
        columnas = (columnas % 2 == 0) ? columnas + 1 : columnas;

        // Asegurar que columnas > filas (rectangular)
        if (columnas <= filas) {
            columnas = Math.min(max, filas + (random.nextInt(10) + 5));
            columnas = (columnas % 2 == 0) ? columnas + 1 : columnas;
        }

        return columnas;
    }
}