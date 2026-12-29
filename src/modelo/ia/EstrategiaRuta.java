package modelo.ia;

import java.awt.Point;
import java.util.List;
import modelo.entidades.Direccion;
import modelo.mapa.Mapa;

/**
 * Patrón Strategy (y Principio de Inversión de Dependencias - DIP):
 * Define el contrato para los algoritmos de búsqueda de caminos utilizados
 * por los Guardias IA en el laberinto.
 */
public interface EstrategiaRuta {

    /**
     * Calcula la ruta más corta en celdas desde (origenX, origenY) hasta (destinoX, destinoY).
     *
     * @param mapa     Mapa actual del juego.
     * @param origenX  Columna inicial.
     * @param origenY  Fila inicial.
     * @param destinoX Columna objetivo.
     * @param destinoY Fila objetivo.
     * @return Lista ordenada de puntos desde el primer paso hasta el destino (vacía si no hay ruta).
     */
    List<Point> calcularRuta(Mapa mapa, int origenX, int origenY, int destinoX, int destinoY);

    /**
     * Devuelve la dirección cardinal inmediata del primer paso hacia el destino.
     *
     * @param mapa     Mapa actual del juego.
     * @param origenX  Columna inicial.
     * @param origenY  Fila inicial.
     * @param destinoX Columna objetivo.
     * @param destinoY Fila objetivo.
     * @return Dirección del siguiente movimiento, o null si ya está en destino o no existe ruta.
     */
    Direccion calcularSiguientePaso(Mapa mapa, int origenX, int origenY, int destinoX, int destinoY);
}
