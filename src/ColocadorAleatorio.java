import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Coloca elementos de forma aleatoria en celdas transitables
 */
public class ColocadorAleatorio implements ColocadorElementos {

    private boolean esPosicionValida(Celda[][] matriz, int x, int y) {
        Celda celda = matriz[x][y];
        return celda instanceof CaminoLibre;
    }

    @Override
    public void colocar(Celda[][] matriz, int cantidad, String tipo, Random random) {
        if (cantidad <= 0) return;
        
        List<Posicion> posicionesDisponibles = new ArrayList<>();
        for (int i = 1; i < matriz.length - 1; i++) {
            for (int j = 1; j < matriz[0].length - 1; j++) {
                if (esPosicionValida(matriz, i, j)) {
                    posicionesDisponibles.add(new Posicion(i, j));
                }
            }
        }
        
        Collections.shuffle(posicionesDisponibles, random);
        
        int colocados = 0;
        for (Posicion pos : posicionesDisponibles) {
            if (colocados >= cantidad) break;
            
            matriz[pos.getX()][pos.getY()] = FabricaCelda.crear(tipo);
            colocados++;
        }
        
        // 4. Si no hay suficientes posiciones, intentar con menos restricciones
        if (colocados < cantidad) {
            colocarEnCualquierTransitable(matriz, cantidad - colocados, tipo, random);
        }
    }

    private void colocarEnCualquierTransitable(Celda[][] matriz, int cantidad, 
                                               String tipo, Random random) {
        List<Posicion> transitables = new ArrayList<>();
        for (int i = 0; i < matriz.length; i++) {
            for (int j = 0; j < matriz[0].length; j++) {
                Celda celda = matriz[i][j];
                if (celda != null && celda.isTransitable() && 
                    !(celda instanceof Inicio) && !(celda instanceof Meta)) {
                    transitables.add(new Posicion(i, j));
                }
            }
        }
        
        Collections.shuffle(transitables, random);
        int colocados = 0;
        for (Posicion pos : transitables) {
            if (colocados >= cantidad) break;
            matriz[pos.getX()][pos.getY()] = FabricaCelda.crear(tipo);
            colocados++;
        }
    }

}