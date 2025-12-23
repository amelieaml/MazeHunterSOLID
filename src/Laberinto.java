/**
 * Entidad principal del dominio - Laberinto completo
 */
public class Laberinto {

    public static final String RESET = "\u001B[0m";
    public static final String VERDE = "\u001B[32m";
    public static final String VERDE_OSCURO = "\u001B[38;5;28m";
    public static final String AZUL = "\u001B[34m";
    public static final String AZUL_CLARO = "\u001B[36m";
    public static final String ROJO = "\u001B[31m";
    public static final String AMARILLO = "\u001B[33m";
    public static final String NARANJA = "\u001B[38;5;214m";
    public static final String MARRON = "\u001B[38;5;94m";
    public static final String GRIS = "\u001B[38;5;248m";
    public static final String MORADO = "\u001B[35m";
    public static final String NEGRITA = "\u001B[1m";
    public static final String CIAN = "\u001B[36m";

    private int filas;
    private int columnas;
    private Celda[][] matriz;
    private Posicion inicio;
    private Posicion meta;
    private String dificultad;
    private int porcentajePerdidaVida;
    private int trampas;
    private int energia;
    private int cristales;
    private int llaveSalida;
    private int llaveBomba;

    // Constructor vacío para Jackson
    public Laberinto() {
    }

    public Laberinto(int filas, int columnas, Celda[][] matriz,
                     Posicion inicio, Posicion meta,
                     String dificultad, int porcentajePerdidaVida,
                     int trampas, int energia, int cristales, int llaveSalida, int llaveBomba) {
        this.filas = filas;
        this.columnas = columnas;
        this.matriz = matriz;
        this.inicio = inicio;
        this.meta = meta;
        this.dificultad = dificultad;
        this.porcentajePerdidaVida = porcentajePerdidaVida;
        this.trampas = trampas;
        this.energia = energia;
        this.cristales = cristales;
        this.llaveSalida = llaveSalida;
        this.llaveBomba = llaveBomba;
    }

    // Getters
    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public Celda[][] getMatriz() {
        return matriz;
    }

    public Posicion getInicio() {
        return inicio;
    }

    public Posicion getMeta() {
        return meta;
    }

    public String getDificultad() {
        return dificultad;
    }

    public int getPorcentajePerdidaVida() {
        return porcentajePerdidaVida;
    }

    public int getTrampas() {
        return trampas;
    }

    public int getEnergia() {
        return energia;
    }

    public int getCristales() {
        return cristales;
    }

    public int getLlaveSalida() {
        return llaveSalida;
    }
    public int getLlaveBomba() {
        return llaveBomba;
    }

    // Setters para Jackson
    public void setFilas(int filas) {
        this.filas = filas;
    }

    public void setColumnas(int columnas) {
        this.columnas = columnas;
    }

    public void setMatriz(Celda[][] matriz) {
        this.matriz = matriz;
    }

    public void setInicio(Posicion inicio) {
        this.inicio = inicio;
    }

    public void setMeta(Posicion meta) {
        this.meta = meta;
    }

    public void setDificultad(String dificultad) {
        this.dificultad = dificultad;
    }

    public void setPorcentajePerdidaVida(int porcentajePerdidaVida) {
        this.porcentajePerdidaVida = porcentajePerdidaVida;
    }

    public void setTrampas(int trampas) {
        this.trampas = trampas;
    }

    public void setEnergia(int energia) {
        this.energia = energia;
    }

    public void setCristales(int cristales) {
        this.cristales = cristales;
    }

    public void setLlaveSalida(int llaveSalida) {
        this.llaveSalida = llaveSalida;
    }
    public void setLlaveBomba(int llaveBomba) {
        this.llaveBomba = llaveBomba;
    }

    public Celda getCelda(int x, int y) {
        if (!esPosicionValida(x, y)) {
            return null;
        }
        return matriz[x][y];
    }

    public boolean esPosicionValida(int x, int y) {
        return x >= 0 && x < filas && y >= 0 && y < columnas;
    }

    @Override
    public String toString() {
        return String.format("Laberinto %dx%d [%s] - Trampas: %d, Energía: %d, Cristales: %d",
                filas, columnas, dificultad, trampas, energia, cristales);
    }

    // Métodos de utilidad
    public Celda[][] getMatrizJuego() {
        return matriz;
    }

    public Posicion getPosicionInicial() {
        return inicio;
    }

    public Posicion getPosicionFinal() {
        return meta;
    }

    public Celda getMatrizJuegoPosicion(int x, int y) {
        return getCelda(x, y);
    }


    // Método para inferir dificultad (para estadísticas)
    public String inferirDificultad() {
        return this.dificultad;
    }

    /**
     * Método auxiliar para contar celdas de un tipo específico
     */
    public int contarCeldasDeTipo(Class<?> tipo) {
        if (matriz == null) return 0;

        int contador = 0;
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                Celda celda = matriz[i][j];
                if (celda != null && tipo.isInstance(celda)) {
                    contador++;
                }
            }
        }
        return contador;
    }
}