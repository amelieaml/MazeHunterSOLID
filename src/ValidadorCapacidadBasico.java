/**
 * Implementación básica de validador de capacidad
 */
public class ValidadorCapacidadBasico implements ValidadorColocacion {
    public ValidadorCapacidadBasico() {
    }

    @Override
    public boolean validarCapacidad(Celda[][] matriz) {
        // Esta implementación básica siempre retorna true
        // La validación real se hace con el método sobrecargado
        return true;
    }

    // Método sobrecargado con parámetros específicos (para compatibilidad)
    public boolean validarCapacidad(Celda[][] matriz, int trampas, int energia,
                                    int llaveSalida, int llaveBomba, int cristales) {
        int celdasTransitables = contarCeldasTransitables(matriz);
        int elementosTotales = trampas + energia + llaveSalida + llaveBomba + cristales;

        // Necesitamos al menos un 20% más de espacio que elementos
        int espacioNecesario = (int) (elementosTotales * 1.2);

        return espacioNecesario <= celdasTransitables;
    }

    private int contarCeldasTransitables(Celda[][] matriz) {
        int contador = 0;
        for (Celda[] fila : matriz) {
            for (Celda celda : fila) {
                if (celda != null && celda.isTransitable()) {
                    contador++;
                }
            }
        }
        return contador;
    }
}