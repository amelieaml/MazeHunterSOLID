/**
 * Estrategia para dificultad Fácil según especificaciones
 */
public class EstrategiaFacil implements EstrategiaElementos {

    @Override
    public String getNombre() { return "Fácil"; }

    @Override
    public int getMinFilas() { return 5; }

    @Override
    public int getMaxFilas() { return 15; }

    @Override
    public int getMinColumnas() { return 10; }

    @Override
    public int getMaxColumnas() { return 25; }

    @Override
    public int getPorcentajePerdidaVida() { return 35; }

    @Override
    public int getTrampas(int filas) {
        if (filas >= 5 && filas <= 10) return 2;
        if (filas >= 11 && filas <= 15) return 3;
        return 2; // Default
    }

    @Override
    public int getEnergia(int filas) {
        if (filas >= 5 && filas <= 10) return 2;
        if (filas >= 11 && filas <= 15) return 3;
        return 2; // Default
    }

    @Override
    public int getCristales() {
        return 5;
    }

    @Override
    public int getLlaveSalida() {
        return 1;
    }

    @Override
    public int getLlaveBomba() {
        return 1;
    }

    @Override
    public int getBomba(){
        return 5;
    }

    @Override
    public int getMuroRojo(){
        return 5;
    }
}