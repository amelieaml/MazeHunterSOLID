/**
 * Interfaz pequeña para distribución de elementos (ISP)
 */
public interface DistribuidorElementos {
    void distribuir(Celda[][] matriz, int filas, int columnas, EstrategiaElementos estrategia);
}