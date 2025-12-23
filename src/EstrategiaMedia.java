/**
 * Estrategia para dificultad Media según especificaciones
 */
public class EstrategiaMedia implements EstrategiaElementos {

    @Override
    public String getNombre() { return "Media"; }

    @Override
    public int getMinFilas() { return 16; }

    @Override
    public int getMaxFilas() { return 25; }

    @Override
    public int getMinColumnas() { return 26; }

    @Override
    public int getMaxColumnas() { return 35; }

    @Override
    public int getPorcentajePerdidaVida() { return 35; }

    @Override
    public int getTrampas(int filas) {
        if (filas >= 16 && filas <= 20) return 4;
        if (filas >= 21 && filas <= 25) return 5;
        return 4; // Default
    }

    @Override
    public int getEnergia(int filas) {
        if (filas >= 16 && filas <= 20) return 4;
        if (filas >= 21 && filas <= 25) return 5;
        return 4; // Default
    }

    @Override
    public int getCristales() {
        return 8; // 8 cristales para dificultad media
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
        return 15;
    }

    @Override
    public int getMuroRojo(){
        return 15;
    }
}