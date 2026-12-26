package modelo.mapa;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Representa el Núcleo de Energía ubicado en el centro del laberinto.
 * Genera fragmentos de Cristal periódicamente en las celdas adyacentes disponibles.
 */
public class NucleoEnergia {

    private final int x;
    private final int y;
    private int ticksPorGeneracion;
    private int contadorTicks;
    private int maxCristalesEnMapa;
    private final Random random;

    /**
     * Crea el Núcleo de Energía en las coordenadas dadas con configuración por defecto.
     *
     * @param x Coordenada de columna del núcleo.
     * @param y Coordenada de fila del núcleo.
     */
    public NucleoEnergia(int x, int y) {
        this(x, y, 60, 12);
    }

    /**
     * Crea el Núcleo de Energía con intervalo de ticks y límite de cristales personalizados.
     *
     * @param x                  Coordenada de columna del núcleo.
     * @param y                  Coordenada de fila del núcleo.
     * @param ticksPorGeneracion Cantidad de ticks necesarios entre cada generación.
     * @param maxCristalesEnMapa Máximo de cristales simultáneos en el suelo.
     */
    public NucleoEnergia(int x, int y, int ticksPorGeneracion, int maxCristalesEnMapa) {
        this.x = x;
        this.y = y;
        if (ticksPorGeneracion > 0) {
            this.ticksPorGeneracion = ticksPorGeneracion;
        } else {
            this.ticksPorGeneracion = 60;
        }
        if (maxCristalesEnMapa > 0) {
            this.maxCristalesEnMapa = maxCristalesEnMapa;
        } else {
            this.maxCristalesEnMapa = 12;
        }
        this.contadorTicks = 0;
        this.random = new Random();
    }

    /**
     * Método periódico basado en contador de ticks.
     * Debe invocarse en cada tick del bucle principal del servidor.
     * Cuando se alcanza el intervalo configurado, intenta colocar un nuevo Cristal
     * en una celda adyacente disponible del mapa.
     *
     * @param mapa Referencia al mapa actual.
     * @return El Cristal generado si se cumplió el ciclo y hubo espacio, o null en caso contrario.
     */
    public Cristal generarCristal(Mapa mapa) {
        if (mapa == null) {
            return null;
        }

        contadorTicks++;
        if (contadorTicks < ticksPorGeneracion) {
            return null;
        }

        contadorTicks = 0;

        if (mapa.contarCristalesEnSuelo() >= maxCristalesEnMapa) {
            return null;
        }

        List<Point> celdasDisponibles = obtenerCeldasAdyacentesDisponibles(mapa);
        if (celdasDisponibles.isEmpty()) {
            return null;
        }

        int indiceAleatorio = random.nextInt(celdasDisponibles.size());
        Point posicionElegida = celdasDisponibles.get(indiceAleatorio);

        Cristal nuevoCristal = new Cristal(posicionElegida.x, posicionElegida.y);
        mapa.agregarCristal(nuevoCristal);
        return nuevoCristal;
    }

    /**
     * Busca las 8 celdas adyacentes (ortogonales y diagonales) alrededor del núcleo
     * que sean pasillos libres y no tengan ya un cristal en el suelo.
     *
     * @param mapa Referencia al mapa actual.
     * @return Lista de posiciones válidas para colocar un cristal.
     */
    private List<Point> obtenerCeldasAdyacentesDisponibles(Mapa mapa) {
        List<Point> disponibles = new ArrayList<>();

        int[] desplazamientosX = {-1, 0, 1, -1, 1, -1, 0, 1};
        int[] desplazamientosY = {-1, -1, -1, 0, 0, 1, 1, 1};

        for (int i = 0; i < desplazamientosX.length; i++) {
            int adyacenteX = x + desplazamientosX[i];
            int adyacenteY = y + desplazamientosY[i];

            if (mapa.esCoordenadaValida(adyacenteX, adyacenteY)) {
                TipoCelda tipo = mapa.getCelda(adyacenteX, adyacenteY);
                if (tipo == TipoCelda.PASILLO && !mapa.hayCristalEn(adyacenteX, adyacenteY)) {
                    disponibles.add(new Point(adyacenteX, adyacenteY));
                }
            }
        }

        return disponibles;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getTicksPorGeneracion() {
        return ticksPorGeneracion;
    }

    public void setTicksPorGeneracion(int ticksPorGeneracion) {
        if (ticksPorGeneracion > 0) {
            this.ticksPorGeneracion = ticksPorGeneracion;
        }
    }

    public int getContadorTicks() {
        return contadorTicks;
    }

    public int getMaxCristalesEnMapa() {
        return maxCristalesEnMapa;
    }

    public void setMaxCristalesEnMapa(int maxCristalesEnMapa) {
        if (maxCristalesEnMapa > 0) {
            this.maxCristalesEnMapa = maxCristalesEnMapa;
        }
    }
}
