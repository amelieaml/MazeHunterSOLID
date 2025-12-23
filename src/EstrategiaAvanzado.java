/**
 * Estrategia para dificultad Avanzado según especificaciones
 */
public class EstrategiaAvanzado implements EstrategiaElementos {
    
    @Override
    public String getNombre() { return "Avanzado"; }
    
    @Override
    public int getMinFilas() { return 46; }
    
    @Override
    public int getMaxFilas() { return 55; }
    
    @Override
    public int getMinColumnas() { return 66; }
    
    @Override
    public int getMaxColumnas() { return 75; }
    
    @Override
    public int getPorcentajePerdidaVida() { return 35; }
    
    @Override
    public int getTrampas(int filas) {
        if (filas >= 46 && filas <= 48) return 19;
        if (filas >= 49 && filas <= 52) return 25;
        if (filas >= 53 && filas <= 55) return 31;
        return 19; // Default
    }
    
    @Override
    public int getEnergia(int filas) {
        if (filas >= 46 && filas <= 48) return 19;
        if (filas >= 49 && filas <= 52) return 25;
        if (filas >= 53 && filas <= 55) return 31;
        return 19; // Default
    }
    
    @Override
    public int getCristales() {
        return 15; // 15 cristales para dificultad avanzado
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
        return 25;
    }

    @Override
    public int getMuroRojo(){
        return 25;
    }
}