/**
 * Estrategia para dificultad Difícil según especificaciones
 */
public class EstrategiaDificil implements EstrategiaElementos {

    @Override
    public String getNombre() { return "Difícil"; }

    @Override
    public int getMinFilas() { return 26; }

    @Override
    public int getMaxFilas() { return 45; }

    @Override
    public int getMinColumnas() { return 36; }

    @Override
    public int getMaxColumnas() { return 65; }

    @Override
    public int getPorcentajePerdidaVida() { return 35; }

    @Override
    public int getTrampas(int filas) {
        if (filas >= 26 && filas <= 30) return 6;
        if (filas >= 31 && filas <= 40) return 12;
        if (filas >= 41 && filas <= 45) return 18;
        return 6; // Default
    }

    @Override
    public int getEnergia(int filas) {
        if (filas >= 26 && filas <= 30) return 6;
        if (filas >= 31 && filas <= 40) return 12;
        if (filas >= 41 && filas <= 45) return 18;
        return 6; // Default
    }

    @Override
    public int getCristales() {
        return 12; // 12 cristales para dificultad difícil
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
        return 20;
    }

    @Override
    public int getMuroRojo(){
        return 20;
    }
}