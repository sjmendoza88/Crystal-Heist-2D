package modelo.mapa;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa el entorno de laberinto simétrico de Crystal Heist 2D.
 * Utiliza una matriz bidimensional de 21 columnas x 15 filas (dimensiones impares
 * para garantizar un centro exacto para el Núcleo de Energía y simetría perfecta).
 */
public class Mapa {

    public static final int COLUMNAS = 21;
    public static final int FILAS = 15;

    private final TipoEscenario escenario;
    private final TipoCelda[][] matriz;
    private NucleoEnergia nucleoEnergia;
    private final List<Cristal> cristales;

    private Point spawnZ1;
    private Point spawnZ2;
    private Point spawnZ3;

    /**
     * Construye el mapa por defecto (Estación Criogénica - Hielo, simétrico).
     */
    public Mapa() {
        this(TipoEscenario.HIELO);
    }

    /**
     * Construye el mapa cargando el diseño único del escenario seleccionado
     * (HIELO = Fácil, DESIERTO = Medio, FUEGO = Difícil).
     */
    public Mapa(TipoEscenario escenario) {
        this.escenario = (escenario != null) ? escenario : TipoEscenario.HIELO;
        this.matriz = new TipoCelda[FILAS][COLUMNAS];
        this.cristales = new ArrayList<>();
        inicializarLaberinto();
    }

    /**
     * Carga el diseño del laberinto correspondiente al escenario seleccionado:
     * '#' = Muro fijo
     * '.' = Pasillo
     * 'B' = Bloque destructible
     * 'N' = Núcleo de Energía
     * '1' = Portal de Escape P1
     * '2' = Portal de Escape P2
     * '3' = Portal de Escape P3
     */
    private void inicializarLaberinto() {
        String[] plantilla = obtenerPlantillaEscenario(escenario);

        for (int fila = 0; fila < FILAS; fila++) {
            String linea = plantilla[fila];
            for (int col = 0; col < COLUMNAS; col++) {
                char simbolo = linea.charAt(col);

                if (simbolo == '#') {
                    matriz[fila][col] = TipoCelda.MURO_FIJO;
                } else if (simbolo == '.') {
                    matriz[fila][col] = TipoCelda.PASILLO;
                } else if (simbolo == 'B') {
                    matriz[fila][col] = TipoCelda.BLOQUE_DESTRUCTIBLE;
                } else if (simbolo == 'N') {
                    matriz[fila][col] = TipoCelda.NUCLEO_ENERGIA;
                    nucleoEnergia = new NucleoEnergia(col, fila);
                } else if (simbolo == '1') {
                    matriz[fila][col] = TipoCelda.ZONA_ESCAPE_Z1;
                    spawnZ1 = new Point(col, fila);
                } else if (simbolo == '2') {
                    matriz[fila][col] = TipoCelda.ZONA_ESCAPE_Z2;
                    spawnZ2 = new Point(col, fila);
                } else if (simbolo == '3') {
                    matriz[fila][col] = TipoCelda.ZONA_ESCAPE_Z3;
                    spawnZ3 = new Point(col, fila);
                } else {
                    matriz[fila][col] = TipoCelda.PASILLO;
                }
            }
        }
    }

    /**
     * Devuelve la plantilla 21x15 única correspondiente a cada escenario/dificultad.
     */
    private String[] obtenerPlantillaEscenario(TipoEscenario tipo) {
        if (tipo == TipoEscenario.DESIERTO) {
            // Cañón asimétrico en S + Oasis SO, Reactor (N) arriba-derecha en (16, 3)
            return new String[]{
                "#####################",
                "#2.....#............#",
                "#..##..#.BBB..#..B..#",
                "#..##..#......#.N...#",
                "#..##..#####..#.BB..#",
                "#.............#.....#",
                "######.###.B..#.##..#",
                "#......#...B....##.3#",
                "#..BB..#...######...#",
                "#......#...B....#...#",
                "#.####.###.B.##.#.B.#",
                "#....B.......##.....#",
                "#..B...#####.##.BBB.#",
                "#1.....B............#",
                "#####################"
            };
        } else if (tipo == TipoEscenario.FUEGO) {
            // Fortaleza Volcánica asimétrica, Reactor (N) atrincherado abajo-izquierda en (4, 11)
            return new String[]{
                "#####################",
                "#1........#........2#",
                "#.#####.#.#.#.#####.#",
                "#.#..B..#...#..B..#.#",
                "#.#.###.#####.###.#.#",
                "#...B...........B...#",
                "#.#####.#####.#####.#",
                "#.....B.......B.....#",
                "#.#####.#.###.#####.#",
                "#.#...B.#...#...B.#.#",
                "#.#.#####.###.###.#.#",
                "#.#.N...B.#.......#.#",
                "#.#..B..#.##.###..#.#",
                "#.......#..........3#",
                "#####################"
            };
        }
        // HIELO (Fácil): laberinto simétrico original con Reactor en el centro exacto (10, 7)
        return new String[]{
            "#####################",
            "#.........1.........#",
            "#.###.B##...##B.###.#",
            "#.#...B.......B...#.#",
            "#.B.##B.#####.B##.B.#",
            "#.....#.......#.....#",
            "#.###.B..B.B..B.###.#",
            "#2....B...N...B....3#",
            "#.###.B..B.B..B.###.#",
            "#.....#.......#.....#",
            "#.B.##B.#####.B##.B.#",
            "#.#...B.......B...#.#",
            "#.###.B##...##B.###.#",
            "#...................#",
            "#####################"
        };
    }

    public TipoEscenario getEscenario() {
        return escenario;
    }

    /**
     * Verifica si las coordenadas (x, y) están dentro de los límites de la matriz.
     *
     * @param x Columna.
     * @param y Fila.
     * @return true si es una posición válida.
     */
    public boolean esCoordenadaValida(int x, int y) {
        if (x >= 0 && x < COLUMNAS && y >= 0 && y < FILAS) {
            return true;
        }
        return false;
    }

    /**
     * Obtiene el TipoCelda en la posición (x, y).
     *
     * @param x Columna.
     * @param y Fila.
     * @return El tipo de celda o null si las coordenadas están fuera de rango.
     */
    public TipoCelda getCelda(int x, int y) {
        if (!esCoordenadaValida(x, y)) {
            return null;
        }
        return matriz[y][x];
    }

    /**
     * Modifica el TipoCelda en la posición (x, y) si es válida y no es borde exterior.
     *
     * @param x    Columna.
     * @param y    Fila.
     * @param tipo Nuevo tipo de celda.
     * @return true si se realizó el cambio, false en caso contrario.
     */
    public boolean setCelda(int x, int y, TipoCelda tipo) {
        if (!esCoordenadaValida(x, y) || tipo == null) {
            return false;
        }
        if (x == 0 || x == COLUMNAS - 1 || y == 0 || y == FILAS - 1) {
            return false;
        }
        matriz[y][x] = tipo;
        return true;
    }

    /**
     * Indica si una entidad puede desplazarse a la celda (x, y).
     *
     * @param x Columna.
     * @param y Fila.
     * @return true si la celda es válida y transitable.
     */
    public boolean esTransitable(int x, int y) {
        if (!esCoordenadaValida(x, y)) {
            return false;
        }
        return matriz[y][x].esTransitable();
    }

    /**
     * Destruye un bloque destructible o una trampa/muro artificial, convirtiéndolo en pasillo.
     *
     * @param x Columna.
     * @param y Fila.
     * @return true si la celda era destructible y fue destruida.
     */
    public boolean destruirBloque(int x, int y) {
        if (!esCoordenadaValida(x, y)) {
            return false;
        }
        if (matriz[y][x].esDestructible()) {
            matriz[y][x] = TipoCelda.PASILLO;
            return true;
        }
        return false;
    }

    /**
     * Coloca una trampa o muro artificial (habilidad del Saboteador) en un pasillo vacío.
     *
     * @param x Columna.
     * @param y Fila.
     * @return true si se pudo colocar la trampa/muro.
     */
    public boolean colocarTrampaMuro(int x, int y) {
        if (!esCoordenadaValida(x, y)) {
            return false;
        }
        if (matriz[y][x] == TipoCelda.PASILLO && !hayCristalEn(x, y)) {
            matriz[y][x] = TipoCelda.TRAMPA_MURO;
            return true;
        }
        return false;
    }

    /**
     * Avanza un tick del entorno (delegando al Núcleo de Energía la generación de cristales).
     *
     * @return El cristal generado en este tick, o null si no se generó ninguno.
     */
    public Cristal actualizar() {
        if (nucleoEnergia != null) {
            return nucleoEnergia.generarCristal(this);
        }
        return null;
    }

    /**
     * Agrega un cristal a la lista de cristales del mapa.
     *
     * @param cristal Cristal a registrar.
     */
    public void agregarCristal(Cristal cristal) {
        if (cristal != null) {
            cristales.add(cristal);
        }
    }

    /**
     * Comprueba si existe un cristal en el suelo en las coordenadas indicadas.
     *
     * @param x Columna.
     * @param y Fila.
     * @return true si hay al menos un cristal en el suelo en (x, y).
     */
    public boolean hayCristalEn(int x, int y) {
        for (int i = 0; i < cristales.size(); i++) {
            Cristal c = cristales.get(i);
            if (c.estaEnElSuelo() && c.getX() == x && c.getY() == y) {
                return true;
            }
        }
        return false;
    }

    /**
     * Permite a un jugador recoger el cristal ubicado en (x, y) si existe y está en el suelo.
     *
     * @param x Columna.
     * @param y Fila.
     * @return El Cristal recogido, o null si no había ninguno disponible en esa posición.
     */
    public Cristal recogerCristalEn(int x, int y) {
        for (int i = 0; i < cristales.size(); i++) {
            Cristal c = cristales.get(i);
            if (c.estaEnElSuelo() && c.getX() == x && c.getY() == y) {
                c.recoger();
                return c;
            }
        }
        return null;
    }

    /**
     * Cuenta cuántos cristales se encuentran actualmente en el suelo.
     *
     * @return Cantidad de cristales disponibles en el suelo.
     */
    public int contarCristalesEnSuelo() {
        int total = 0;
        for (int i = 0; i < cristales.size(); i++) {
            if (cristales.get(i).estaEnElSuelo()) {
                total++;
            }
        }
        return total;
    }

    /**
     * Devuelve una copia de la lista de cristales que están actualmente en el suelo.
     *
     * @return Lista de cristales en el suelo.
     */
    public List<Cristal> getCristalesEnSuelo() {
        List<Cristal> enSuelo = new ArrayList<>();
        for (int i = 0; i < cristales.size(); i++) {
            Cristal c = cristales.get(i);
            if (c.estaEnElSuelo()) {
                enSuelo.add(c);
            }
        }
        return enSuelo;
    }

    /**
     * Obtiene el Spawn Point asociado al jugador (1, 2 o 3).
     *
     * @param numeroJugador Número de jugador (1 = Z1, 2 = Z2, 3 = Z3).
     * @return Una copia del Point del Spawn Point, o null si el número no es válido.
     */
    public Point getSpawnPoint(int numeroJugador) {
        if (numeroJugador == 1 && spawnZ1 != null) {
            return new Point(spawnZ1.x, spawnZ1.y);
        } else if (numeroJugador == 2 && spawnZ2 != null) {
            return new Point(spawnZ2.x, spawnZ2.y);
        } else if (numeroJugador == 3 && spawnZ3 != null) {
            return new Point(spawnZ3.x, spawnZ3.y);
        }
        return null;
    }

    /**
     * Obtiene el TipoCelda de la Zona de Escape correspondiente al jugador (1, 2 o 3).
     *
     * @param numeroJugador Número de jugador (1, 2 o 3).
     * @return El TipoCelda de su zona de escape o null si no es válido.
     */
    public TipoCelda getZonaEscapeJugador(int numeroJugador) {
        if (numeroJugador == 1) {
            return TipoCelda.ZONA_ESCAPE_Z1;
        } else if (numeroJugador == 2) {
            return TipoCelda.ZONA_ESCAPE_Z2;
        } else if (numeroJugador == 3) {
            return TipoCelda.ZONA_ESCAPE_Z3;
        }
        return null;
    }

    public NucleoEnergia getNucleoEnergia() {
        return nucleoEnergia;
    }

    public TipoCelda[][] getMatriz() {
        return matriz;
    }

    public List<Cristal> getTodosLosCristales() {
        return cristales;
    }

    public int getColumnas() {
        return COLUMNAS;
    }

    public int getFilas() {
        return FILAS;
    }

    /**
     * Genera una representación en texto del mapa (útil para depuración en consola).
     *
     * @return Cadena con el mapa actual incluyendo los cristales en el suelo ('*').
     */
    public String renderizarConsola() {
        StringBuilder sb = new StringBuilder();
        for (int fila = 0; fila < FILAS; fila++) {
            for (int col = 0; col < COLUMNAS; col++) {
                if (hayCristalEn(col, fila)) {
                    sb.append('*');
                } else {
                    TipoCelda celda = matriz[fila][col];
                    if (celda == TipoCelda.MURO_FIJO) {
                        sb.append('#');
                    } else if (celda == TipoCelda.PASILLO) {
                        sb.append('.');
                    } else if (celda == TipoCelda.BLOQUE_DESTRUCTIBLE) {
                        sb.append('B');
                    } else if (celda == TipoCelda.NUCLEO_ENERGIA) {
                        sb.append('N');
                    } else if (celda == TipoCelda.ZONA_ESCAPE_Z1) {
                        sb.append('1');
                    } else if (celda == TipoCelda.ZONA_ESCAPE_Z2) {
                        sb.append('2');
                    } else if (celda == TipoCelda.ZONA_ESCAPE_Z3) {
                        sb.append('3');
                    } else if (celda == TipoCelda.TRAMPA_MURO) {
                        sb.append('T');
                    } else {
                        sb.append('?');
                    }
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
