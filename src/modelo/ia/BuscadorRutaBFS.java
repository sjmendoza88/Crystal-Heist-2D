package modelo.ia;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import modelo.entidades.Direccion;
import modelo.mapa.Mapa;
import modelo.mapa.TipoCelda;

/**
 * Implementación de {@link EstrategiaRuta} basada en Búsqueda en Anchura (BFS).
 * Garantiza el camino más corto en la matriz del laberinto y recalcula
 * automáticamente alrededor de muros, bloques destructibles y trampas del Saboteador.
 */
public class BuscadorRutaBFS implements EstrategiaRuta {

    private static final int[] DX = {0, 0, -1, 1};
    private static final int[] DY = {-1, 1, 0, 0};

    @Override
    public List<Point> calcularRuta(Mapa mapa, int origenX, int origenY, int destinoX, int destinoY) {
        return calcularRuta(mapa, origenX, origenY, destinoX, destinoY, false);
    }

    /**
     * Calcula la ruta más corta permitiendo opcionalmente evitar las Zonas de Escape
     * (usado por los Guardias IA para respetar los Portales P1/P2/P3 como Zonas Seguras).
     */
    public List<Point> calcularRuta(Mapa mapa, int origenX, int origenY, int destinoX, int destinoY,
                                    boolean evitarZonasEscape) {
        List<Point> rutaVacia = new ArrayList<>();
        if (mapa == null
                || !mapa.esCoordenadaValida(origenX, origenY)
                || !mapa.esCoordenadaValida(destinoX, destinoY)) {
            return rutaVacia;
        }

        if (origenX == destinoX && origenY == destinoY) {
            return rutaVacia;
        }

        int columnas = mapa.getColumnas();
        int filas = mapa.getFilas();

        boolean[][] visitado = new boolean[filas][columnas];
        Point[][] padre = new Point[filas][columnas];
        Queue<Point> cola = new ArrayDeque<>();

        visitado[origenY][origenX] = true;
        cola.add(new Point(origenX, origenY));

        Point objetivoAlcanzado = null;
        boolean destinoEsTransitable = esCeldaPermitida(mapa, destinoX, destinoY, evitarZonasEscape);

        while (!cola.isEmpty()) {
            Point actual = cola.poll();

            if (actual.x == destinoX && actual.y == destinoY) {
                objetivoAlcanzado = actual;
                break;
            }

            if (!destinoEsTransitable
                    && (Math.abs(actual.x - destinoX) + Math.abs(actual.y - destinoY) == 1)) {
                objetivoAlcanzado = actual;
                break;
            }

            for (int i = 0; i < 4; i++) {
                int nx = actual.x + DX[i];
                int ny = actual.y + DY[i];

                if (!mapa.esCoordenadaValida(nx, ny) || visitado[ny][nx]) {
                    continue;
                }

                if (esCeldaPermitida(mapa, nx, ny, evitarZonasEscape)) {
                    visitado[ny][nx] = true;
                    padre[ny][nx] = actual;
                    cola.add(new Point(nx, ny));
                }
            }
        }

        if (objetivoAlcanzado == null) {
            return rutaVacia;
        }

        List<Point> ruta = new ArrayList<>();
        Point cursor = objetivoAlcanzado;
        while (cursor != null && !(cursor.x == origenX && cursor.y == origenY)) {
            ruta.add(cursor);
            cursor = padre[cursor.y][cursor.x];
        }
        Collections.reverse(ruta);
        return ruta;
    }

    private boolean esCeldaPermitida(Mapa mapa, int x, int y, boolean evitarZonasEscape) {
        if (!mapa.esTransitable(x, y)) {
            return false;
        }
        if (evitarZonasEscape) {
            TipoCelda celda = mapa.getCelda(x, y);
            if (celda != null && celda.esZonaEscape()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Direccion calcularSiguientePaso(Mapa mapa, int origenX, int origenY, int destinoX, int destinoY) {
        return calcularSiguientePaso(mapa, origenX, origenY, destinoX, destinoY, false);
    }

    public Direccion calcularSiguientePaso(Mapa mapa, int origenX, int origenY, int destinoX, int destinoY,
                                           boolean evitarZonasEscape) {
        List<Point> ruta = calcularRuta(mapa, origenX, origenY, destinoX, destinoY, evitarZonasEscape);
        if (ruta.isEmpty()) {
            return null;
        }
        Point siguiente = ruta.get(0);
        int dx = siguiente.x - origenX;
        int dy = siguiente.y - origenY;

        if (dx > 0) {
            return Direccion.DERECHA;
        } else if (dx < 0) {
            return Direccion.IZQUIERDA;
        } else if (dy > 0) {
            return Direccion.ABAJO;
        } else if (dy < 0) {
            return Direccion.ARRIBA;
        }
        return null;
    }
}
