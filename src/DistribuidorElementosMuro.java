import java.util.Random;

/**
 * Distribuye elementos que deben ir en MUROS (no transitables)
 */
public class DistribuidorElementosMuro implements DistribuidorElementos {
    private final ColocadorElementos colocador;
    private final Random random;

    public DistribuidorElementosMuro(ColocadorElementos colocador) {
        this(colocador, new Random());
    }

    public DistribuidorElementosMuro(ColocadorElementos colocador, Random random) {
        this.colocador = colocador;
        this.random = random;
    }

    @Override
    public void distribuir(Celda[][] matriz, int filas, int columnas, EstrategiaElementos estrategia) {
        // Distribuir SOLO elementos que van en muros
        int murosRojos = estrategia.getMuroRojo();

        System.out.println("DEBUG: Distribuyendo " + murosRojos + " muros rojos");

        distribuirTipo(matriz, murosRojos, "MUROROJO");
    }

    private void distribuirTipo(Celda[][] matriz, int cantidad, String tipo) {
        if (cantidad > 0) {
            System.out.println("DEBUG: Colocando " + cantidad + " de tipo " + tipo + " en muros");
            colocador.colocar(matriz, cantidad, tipo, random);
        }
    }
}