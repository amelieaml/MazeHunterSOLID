/**
 * Interfaz para estrategias de elementos según dificultad (Strategy Pattern)
 * Permite añadir nuevas dificultades sin modificar código existente (OCP)
 */
public interface EstrategiaElementos {
    String getNombre();
    int getMinFilas();
    int getMaxFilas();
    int getMinColumnas();
    int getMaxColumnas();
    int getPorcentajePerdidaVida();
    int getTrampas(int filas);
    int getEnergia(int filas);
    int getCristales();
    int getLlaveSalida();
    int getLlaveBomba();
    int getBomba();
    int getMuroRojo();
}