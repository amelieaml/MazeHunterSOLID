import java.util.Random;

/**
 * Interfaz para estrategias de colocación de elementos (Strategy Pattern)
 */
public interface ColocadorElementos {
    void colocar(Celda[][] matriz, int cantidad, String tipo, Random random);
}