import java.util.Random;

/**
 * Distribuye elementos que deben ir en CAMINOS LIBRES (transitables)
 */
public class DistribuidorElementosCamino implements DistribuidorElementos {
    private final ColocadorElementos colocador;
    private final ValidadorCapacidadBasico validador;
    private final Random random;

    public DistribuidorElementosCamino(ColocadorElementos colocador,
                                       ValidadorCapacidadBasico validador) {
        this(colocador, validador, new Random());
    }

    public DistribuidorElementosCamino(ColocadorElementos colocador,
                                       ValidadorCapacidadBasico validador,
                                       Random random) {
        this.colocador = colocador;
        this.validador = validador;
        this.random = random;
    }

    @Override
    public void distribuir(Celda[][] matriz, int filas, int columnas, EstrategiaElementos estrategia) {
        int trampas = estrategia.getTrampas(filas);
        int energia = estrategia.getEnergia(filas);
        int llaveSalida = estrategia.getLlaveSalida();
        int llaveBomba = estrategia.getLlaveBomba();
        int cristales = estrategia.getCristales();
        int bombas = estrategia.getBomba();

        // Sumar todos los elementos que van en caminos
        int elementosCamino = trampas + energia + llaveSalida + llaveBomba + cristales + bombas;

        // Validar capacidad solo para elementos de camino
        if (!validador.validarCapacidad(matriz, trampas, energia, llaveSalida, llaveBomba, cristales)) {
            throw new IllegalStateException(
                    String.format("No hay espacio suficiente para %d elementos en laberinto %dx%d",
                            elementosCamino,
                            matriz.length, matriz[0].length)
            );
        }

        System.out.println("DEBUG: Distribuyendo elementos en caminos: " + elementosCamino + " elementos");

        // Distribuir SOLO elementos que van en caminos
        distribuirTipo(matriz, trampas, "TRAMPA");
        distribuirTipo(matriz, energia, "VIDA");
        distribuirTipo(matriz, llaveSalida, "LLAVE");
        distribuirTipo(matriz, llaveBomba, "LLAVEBOMBA");
        distribuirTipo(matriz, cristales, "CRISTAL");
        distribuirTipo(matriz, bombas, "BOMBA"); // Bombas también van en caminos
    }

    private void distribuirTipo(Celda[][] matriz, int cantidad, String tipo) {
        if (cantidad > 0) {
            System.out.println("DEBUG: Colocando " + cantidad + " de tipo " + tipo + " en caminos");
            colocador.colocar(matriz, cantidad, tipo, random);
        }
    }
}