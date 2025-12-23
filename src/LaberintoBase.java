/**
 * Estructura básica del laberinto (sin elementos especiales)
 */
public class LaberintoBase {
    private final int filas;
    private final int columnas;
    private final Celda[][] matriz;
    private final Posicion inicio;
    private final Posicion meta;
    
    public LaberintoBase(int filas, int columnas, Celda[][] matriz,
                         Posicion inicio, Posicion meta) {
        this.filas = filas;
        this.columnas = columnas;
        this.matriz = matriz;
        this.inicio = inicio;
        this.meta = meta;
    }
    
    public int getFilas() { return filas; }
    public int getColumnas() { return columnas; }
    public Celda[][] getMatriz() { return matriz; }
    public Posicion getInicio() { return inicio; }
    public Posicion getMeta() { return meta; }
}