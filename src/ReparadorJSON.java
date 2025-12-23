public class ReparadorJSON implements ReparadorLaberinto {

    @Override
    public void reparar(Laberinto laberinto) {
        if (laberinto == null) return;

        repararPosiciones(laberinto);
        repararRepresentaciones(laberinto);
        asegurarMetaNoVisitada(laberinto);
    }

    public void repararPosiciones(Laberinto laberinto) {
        if (laberinto.getPosicionInicial() == null) {
            buscarInicio(laberinto);
        }
        if (laberinto.getPosicionFinal() == null) {
            buscarFin(laberinto);
        }

        if (laberinto.getPosicionInicial() != null &&
                laberinto.getPosicionFinal() != null &&
                laberinto.getPosicionInicial().equals(laberinto.getPosicionFinal())) {

            moverFinAlejado(laberinto);
        }
    }

    public void reiniciarEstado(Laberinto laberinto) {
        if (laberinto == null) return;

        Celda[][] matriz = laberinto.getMatrizJuego();
        for (int i = 0; i < laberinto.getFilas(); i++) {
            for (int j = 0; j < laberinto.getColumnas(); j++) {
                if (matriz[i][j] != null) {
                    matriz[i][j].setVisitada(false);
                }
            }
        }
    }

    private void buscarInicio(Laberinto laberinto) {
        Celda[][] matriz = laberinto.getMatrizJuego();
        for (int i = 0; i < laberinto.getFilas(); i++) {
            for (int j = 0; j < laberinto.getColumnas(); j++) {
                if (matriz[i][j] instanceof Inicio) {
                    laberinto.setInicio(new Posicion(i, j));
                    return;
                }
            }
        }
        laberinto.setInicio(new Posicion(1, 1));
    }

    private void buscarFin(Laberinto laberinto) {
        Celda[][] matriz = laberinto.getMatrizJuego();
        for (int i = 0; i < laberinto.getFilas(); i++) {
            for (int j = 0; j < laberinto.getColumnas(); j++) {
                if (matriz[i][j] instanceof Meta) {
                    laberinto.setMeta(new Posicion(i, j));
                    return;
                }
            }
        }
        laberinto.setMeta(new Posicion(laberinto.getFilas() - 2, laberinto.getColumnas() - 2));
    }

    private void moverFinAlejado(Laberinto laberinto) {
        Celda[][] matriz = laberinto.getMatrizJuego();
        Posicion inicio = laberinto.getPosicionInicial();

        for (int i = laberinto.getFilas() - 1; i >= 0; i--) {
            for (int j = laberinto.getColumnas() - 1; j >= 0; j--) {
                if (matriz[i][j].isTransitable() &&
                        !(matriz[i][j] instanceof Inicio) &&
                        (i != inicio.getX() || j != inicio.getY())) {

                    laberinto.setMeta(new Posicion(i, j));
                    return;
                }
            }
        }
    }

    private void repararRepresentaciones(Laberinto laberinto) {
        Celda[][] matriz = laberinto.getMatrizJuego();
        int filas = laberinto.getFilas();
        int columnas = laberinto.getColumnas();

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                Celda celda = matriz[i][j];
                if (celda == null) {
                    matriz[i][j] = FabricaCelda.crear("MURO");
                    continue;
                }

                String repActual = celda.getRepresentacion();
                String repEsperada = obtenerRepresentacionEsperada(celda);

                if (repActual == null || repActual.isEmpty() ||
                        !repActual.equals(repEsperada)) {
                    celda.setRepresentacion(repEsperada);
                }
            }
        }
    }

    private String obtenerRepresentacionEsperada(Celda celda) {
        if (celda instanceof Muro) return "#";
        if (celda instanceof CaminoLibre) return ".";
        if (celda instanceof Inicio) return "S";
        if (celda instanceof Meta) return "X";
        if (celda instanceof Trampa) return "T";
        if (celda instanceof VidaExtra) return "+";
        if (celda instanceof Llave) return "L";
        if (celda instanceof Cristal) return "C";
        return "?";
    }

    private void asegurarMetaNoVisitada(Laberinto laberinto) {
        if (laberinto.getPosicionFinal() != null) {
            Posicion fin = laberinto.getPosicionFinal();
            Celda celda = laberinto.getMatrizJuego()[fin.getX()][fin.getY()];
            if (celda != null) {
                celda.setVisitada(false);
            }
        }
    }
}