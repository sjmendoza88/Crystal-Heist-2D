package vista;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.Timer;
import modelo.mapa.TipoEscenario;
import red.protocolo.EstadoJuegoDTO;

/**
 * Lienzo 2D principal (vista top-down) de Crystal Heist 2D — Edición Era TRON.
 * Renderiza los 3 escenarios temáticos:
 * - HIELO (Fácil): bloques de hielo ultra-translúcidos y fragmentos de hielo destructibles.
 * - DESIERTO (Medio): muros de arena dorada con ondas de viento y cajas de expedición.
 * - FUEGO (Difícil): columnas con llamas vivas animadas y rocas volcánicas agrietadas.
 * Incluye portales teletransportadores etiquetados P1, P2 y P3, sprites pixel-art
 * estilizados (Daft Gold, Daft Silver, Sam Flynn y Rinzler) y poderes temáticos TRON.
 */
public class PanelJuego2D extends JPanel {

    public static final int TAM_CELDA_BASE = 42;
    public static final int COLUMNAS_DEFECTO = 21;
    public static final int FILAS_DEFECTO = 15;

    private EstadoJuegoDTO estadoActual;
    private int miJugadorId = -1;
    private int frameAnimacion = 0;
    private final Map<Integer, double[]> posVisualJugador = new HashMap<>();
    private final Map<Integer, double[]> posVisualGuardia = new HashMap<>();

    // Caché de texturas pre-renderizadas por (Escenario, tamaño de celda) para mantener 60 FPS fluidos
    private TipoEscenario cacheEscenario = null;
    private int cacheTileSize = -1;
    private int cacheCols = -1;
    private int cacheFilas = -1;
    private BufferedImage cacheFondoSuelo;
    private BufferedImage[] cacheMuros;
    private BufferedImage cacheDestructible;
    private BufferedImage cacheNiebla;

    public PanelJuego2D() {
        setPreferredSize(new Dimension(COLUMNAS_DEFECTO * TAM_CELDA_BASE, FILAS_DEFECTO * TAM_CELDA_BASE));
        setBackground(EstilosUI.FONDO_OSCURO);
        setFocusable(true);
        setDoubleBuffered(true);

        // Interpolación visual a ~60 FPS (16 ms) para movimiento totalmente fluido
        new Timer(16, e -> {
            if (isShowing() && estadoActual != null) {
                frameAnimacion++;
                actualizarPosicionesSuaves(0.40);
                repaint();
            }
        }).start();
    }

    public void actualizarEstado(EstadoJuegoDTO estado, int miJugadorId) {
        this.estadoActual = estado;
        this.miJugadorId = miJugadorId;
        if (estado != null) {
            if (!isShowing()) {
                actualizarPosicionesSuaves(1.0);
                this.frameAnimacion++;
            } else {
                inicializarNuevasPosiciones();
            }
        }
        repaint();
    }

    private void inicializarNuevasPosiciones() {
        for (EstadoJuegoDTO.JugadorDTO j : estadoActual.jugadores) {
            posVisualJugador.putIfAbsent(j.id, new double[]{j.x, j.y});
        }
        for (EstadoJuegoDTO.GuardiaDTO g : estadoActual.guardias) {
            posVisualGuardia.putIfAbsent(g.id, new double[]{g.x, g.y});
        }
    }

    private void actualizarPosicionesSuaves(double factor) {
        if (estadoActual == null) {
            return;
        }
        for (EstadoJuegoDTO.JugadorDTO j : estadoActual.jugadores) {
            double[] pos = posVisualJugador.computeIfAbsent(j.id, k -> new double[]{j.x, j.y});
            double dist = Math.hypot(j.x - pos[0], j.y - pos[1]);
            if (dist > 2.2 || factor >= 1.0) {
                pos[0] = j.x;
                pos[1] = j.y;
            } else {
                pos[0] += (j.x - pos[0]) * factor;
                pos[1] += (j.y - pos[1]) * factor;
            }
        }
        for (EstadoJuegoDTO.GuardiaDTO g : estadoActual.guardias) {
            double[] pos = posVisualGuardia.computeIfAbsent(g.id, k -> new double[]{g.x, g.y});
            double dist = Math.hypot(g.x - pos[0], g.y - pos[1]);
            if (dist > 2.2 || factor >= 1.0) {
                pos[0] = g.x;
                pos[1] = g.y;
            } else {
                pos[0] += (g.x - pos[0]) * factor;
                pos[1] += (g.y - pos[1]) * factor;
            }
        }
    }

    private double getRenderX(EstadoJuegoDTO.JugadorDTO j) {
        double[] pos = posVisualJugador.get(j.id);
        return (pos != null) ? pos[0] : j.x;
    }

    private double getRenderY(EstadoJuegoDTO.JugadorDTO j) {
        double[] pos = posVisualJugador.get(j.id);
        return (pos != null) ? pos[1] : j.y;
    }

    private double getRenderX(EstadoJuegoDTO.GuardiaDTO g) {
        double[] pos = posVisualGuardia.get(g.id);
        return (pos != null) ? pos[0] : g.x;
    }

    private double getRenderY(EstadoJuegoDTO.GuardiaDTO g) {
        double[] pos = posVisualGuardia.get(g.id);
        return (pos != null) ? pos[1] : g.y;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (estadoActual == null || estadoActual.mapaCodificado == null || estadoActual.mapaCodificado.isEmpty()) {
            dibujarMensajeCentrado(g2, "Sincronizando con La Red de Crystal Heist 2D...", EstilosUI.CIAN_CRISTAL);
            g2.dispose();
            return;
        }

        TipoEscenario escenario = TipoEscenario.desdeTexto(estadoActual.escenario);
        int cols = estadoActual.columnas > 0 ? estadoActual.columnas : COLUMNAS_DEFECTO;
        int filas = estadoActual.filas > 0 ? estadoActual.filas : FILAS_DEFECTO;

        int tile = Math.max(22, Math.min(getWidth() / cols, getHeight() / filas));
        int ox = (getWidth() - cols * tile) / 2;
        int oy = (getHeight() - filas * tile) / 2;
        double pulso = 0.5 + 0.5 * Math.sin(frameAnimacion * 0.22);

        // Pre-renderizar caché de bloques/suelo una sola vez al cambiar escenario o tamaño de ventana
        asegurarCacheTiles(escenario, cols, filas, tile);

        // 1. Fondo exterior del bioma
        dibujarFondoExterior(g2, escenario);

        // 2. Suelo base + cables energéticos TRON conectando Portales P1/P2/P3 al Reactor
        Point posNucleo = buscarPosicionChar(estadoActual.mapaCodificado, cols, filas, 'N');
        List<Point> posPortales = buscarPortales(estadoActual.mapaCodificado, cols, filas);
        dibujarSueloBase(g2, cols, filas, tile, ox, oy, escenario);
        dibujarCablesEnergeticos(g2, posNucleo, posPortales, tile, ox, oy, escenario, pulso);

        // 3. Muros temáticos (#), Bloques destructibles (B), Estelas Light-Ribbon (T), Portales P1/P2/P3 y Reactor (N)
        dibujarElementosMapa(g2, cols, filas, tile, ox, oy, escenario, pulso);

        // 4. Cristales en el suelo y Consumibles
        dibujarCristales(g2, tile, ox, oy, pulso);
        dibujarConsumibles(g2, tile, ox, oy, pulso);

        // 5. Proyectiles (Discos de luz perforantes y pulsos primarios)
        dibujarProyectiles(g2, tile, ox, oy);

        // 6. Guardias IA Rinzler (con escáner láser)
        dibujarGuardias(g2, tile, ox, oy, pulso);

        // 7. Resplandores por cristales + Héroes Pixel-Art (Daft Gold, Daft Silver, Sam Flynn)
        dibujarResplandoresJugadores(g2, tile, ox, oy, pulso);
        dibujarJugadores(g2, tile, ox, oy, pulso);

        // 8. Partículas ambientales del bioma (nieve / arena / brasas)
        dibujarParticulasBioma(g2, ox, oy, cols * tile, filas * tile, escenario);

        // 9. Niebla de guerra suave adaptada al escenario
        dibujarNieblaDeGuerra(g2, cols, filas, tile, ox, oy, posNucleo, escenario);

        // 10. Barras de HP y etiquetas visibles sobre la niebla
        dibujarEtiquetasSobreNiebla(g2, tile, ox, oy);

        // 11. Banners de estado (Sala de espera, Cuenta regresiva final o Fin de partida)
        dibujarBanners(g2);

        g2.dispose();
    }

    private void dibujarFondoExterior(Graphics2D g2, TipoEscenario esc) {
        if (esc == TipoEscenario.DESIERTO) {
            g2.setColor(new Color(74, 46, 18));
        } else if (esc == TipoEscenario.FUEGO) {
            g2.setColor(new Color(48, 12, 10));
        } else {
            g2.setColor(new Color(14, 42, 66));
        }
        g2.fillRect(0, 0, getWidth(), getHeight());
    }

    private void asegurarCacheTiles(TipoEscenario esc, int cols, int filas, int tile) {
        if (esc == cacheEscenario && tile == cacheTileSize && cols == cacheCols && filas == cacheFilas
                && cacheFondoSuelo != null && cacheMuros != null && cacheDestructible != null) {
            return;
        }
        cacheEscenario = esc;
        cacheTileSize = tile;
        cacheCols = cols;
        cacheFilas = filas;

        // 1. Suelo completo pre-renderizado en una sola imagen (evita 315 fillRect + drawRect por frame)
        int anchoMapa = cols * tile;
        int altoMapa = filas * tile;
        cacheFondoSuelo = new BufferedImage(anchoMapa, altoMapa, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gs = cacheFondoSuelo.createGraphics();
        Color sueloA;
        Color sueloB;
        Color grilla;
        if (esc == TipoEscenario.DESIERTO) {
            sueloA = new Color(74, 44, 16);
            sueloB = new Color(89, 54, 20);
            grilla = new Color(251, 191, 36, 36);
        } else if (esc == TipoEscenario.FUEGO) {
            sueloA = new Color(36, 8, 10);
            sueloB = new Color(46, 12, 15);
            grilla = new Color(255, 69, 0, 38);
        } else {
            sueloA = new Color(11, 34, 61);
            sueloB = new Color(15, 43, 76);
            grilla = new Color(0, 229, 255, 38);
        }
        for (int fila = 0; fila < filas; fila++) {
            for (int col = 0; col < cols; col++) {
                int px = col * tile;
                int py = fila * tile;
                gs.setColor((fila + col) % 2 == 0 ? sueloA : sueloB);
                gs.fillRect(px, py, tile, tile);
                gs.setColor(grilla);
                gs.drawRect(px, py, tile, tile);
            }
        }
        gs.dispose();

        // 2. Variantes de muros temáticos pre-renderizadas (en Fuego: 8 cuadros de llama animada)
        if (esc == TipoEscenario.HIELO) {
            cacheMuros = new BufferedImage[5];
            for (int seed = 0; seed < 5; seed++) {
                BufferedImage img = new BufferedImage(tile, tile, BufferedImage.TYPE_INT_ARGB);
                Graphics2D gm = img.createGraphics();
                gm.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                renderizarMuroHielo(gm, tile, seed);
                gm.dispose();
                cacheMuros[seed] = img;
            }
        } else if (esc == TipoEscenario.DESIERTO) {
            cacheMuros = new BufferedImage[4];
            for (int seed = 0; seed < 4; seed++) {
                BufferedImage img = new BufferedImage(tile, tile, BufferedImage.TYPE_INT_ARGB);
                Graphics2D gm = img.createGraphics();
                gm.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                renderizarMuroDesierto(gm, tile, seed * 3);
                gm.dispose();
                cacheMuros[seed] = img;
            }
        } else {
            cacheMuros = new BufferedImage[8];
            for (int f = 0; f < 8; f++) {
                BufferedImage img = new BufferedImage(tile, tile, BufferedImage.TYPE_INT_ARGB);
                Graphics2D gm = img.createGraphics();
                gm.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                renderizarMuroFuego(gm, tile, f);
                gm.dispose();
                cacheMuros[f] = img;
            }
        }

        // 3. Bloque destructible pre-renderizado
        cacheDestructible = new BufferedImage(tile, tile, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gd = cacheDestructible.createGraphics();
        gd.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        renderizarBloqueDestructible(gd, tile, esc);
        gd.dispose();

        // 4. Buffer reutilizable de niebla de guerra
        cacheNiebla = new BufferedImage(anchoMapa, altoMapa, BufferedImage.TYPE_INT_ARGB);
    }

    private void dibujarSueloBase(Graphics2D g2, int cols, int filas, int tile, int ox, int oy, TipoEscenario esc) {
        if (cacheFondoSuelo != null) {
            g2.drawImage(cacheFondoSuelo, ox, oy, null);
        }
    }

    private void dibujarCablesEnergeticos(Graphics2D g2, Point nucleo, List<Point> portales,
                                          int tile, int ox, int oy, TipoEscenario esc, double pulso) {
        if (nucleo == null || portales.isEmpty()) {
            return;
        }
        int alpha = (int) (90 + 55 * pulso);
        Color cableColor;
        if (esc == TipoEscenario.DESIERTO) {
            cableColor = new Color(251, 191, 36, alpha);
        } else if (esc == TipoEscenario.FUEGO) {
            cableColor = new Color(255, 87, 34, alpha);
        } else {
            cableColor = new Color(0, 229, 255, alpha);
        }

        int nx = ox + nucleo.x * tile + tile / 2;
        int ny = oy + nucleo.y * tile + tile / 2;
        g2.setColor(cableColor);
        g2.setStroke(new BasicStroke(2.2f));
        for (Point p : portales) {
            int px = ox + p.x * tile + tile / 2;
            int py = oy + p.y * tile + tile / 2;
            g2.drawLine(px, py, nx, py);
            g2.drawLine(nx, py, nx, ny);
        }
        g2.setStroke(new BasicStroke(1f));
    }

    private void dibujarElementosMapa(Graphics2D g2, int cols, int filas, int tile, int ox, int oy,
                                      TipoEscenario esc, double pulso) {
        String mapa = estadoActual.mapaCodificado;
        for (int fila = 0; fila < filas; fila++) {
            for (int col = 0; col < cols; col++) {
                int idx = fila * cols + col;
                char c = (idx < mapa.length()) ? mapa.charAt(idx) : '.';
                int px = ox + col * tile;
                int py = oy + fila * tile;

                switch (c) {
                    case '#':
                        dibujarMuroTematico(g2, px, py, tile, esc, fila, col);
                        break;
                    case 'B':
                        dibujarBloqueDestructibleTematico(g2, px, py, tile, esc);
                        break;
                    case 'T':
                        dibujarEstelaLightRibbon(g2, px, py, tile, pulso);
                        break;
                    case 'N':
                        dibujarNucleoEnergia(g2, px, py, tile, esc, pulso);
                        break;
                    case '1':
                        dibujarPortalTeletransportador(g2, px, py, tile, "P1", new Color(245, 158, 11), pulso);
                        break;
                    case '2':
                        dibujarPortalTeletransportador(g2, px, py, tile, "P2", EstilosUI.VERDE_SALUD, pulso);
                        break;
                    case '3':
                        dibujarPortalTeletransportador(g2, px, py, tile, "P3", EstilosUI.CIAN_CRISTAL, pulso);
                        break;
                    default:
                        break;
                }
            }
        }
    }

    private void dibujarMuroTematico(Graphics2D g2, int x, int y, int tile, TipoEscenario esc, int fila, int col) {
        if (cacheMuros == null || cacheMuros.length == 0) {
            return;
        }
        int idx;
        if (esc == TipoEscenario.HIELO) {
            idx = Math.abs(fila * 13 + col * 29) % cacheMuros.length;
        } else if (esc == TipoEscenario.DESIERTO) {
            idx = Math.abs(fila * 19 + col * 37) % cacheMuros.length;
        } else {
            idx = Math.abs((frameAnimacion / 4) + fila * 3 + col * 5) % cacheMuros.length;
        }
        g2.drawImage(cacheMuros[idx], x, y, null);
    }

    private void renderizarMuroHielo(Graphics2D g2, int tile, int seed) {
        // Bloque de hielo ultra-translúcido con aristas cortadas y reflejos cristalinos
        Polygon bloque = new Polygon(
                new int[]{3, 10 + seed, tile - 5, tile - 2, tile - 3, tile - 10, 5, 2},
                new int[]{7, 2, 3, 10, tile - 5, tile - 2, tile - 3, tile - 11},
                8
        );
        g2.setColor(new Color(125, 211, 252, 42));
        g2.fillPolygon(bloque);

        Polygon facetaTop = new Polygon(
                new int[]{4, 11 + seed, tile - 6, tile - 10, 10},
                new int[]{8, 3, 4, 14, 15},
                5
        );
        g2.setColor(new Color(224, 247, 255, 72));
        g2.fillPolygon(facetaTop);

        g2.setColor(new Color(255, 255, 255, 135));
        g2.drawLine(10, 15, 6, tile - 4);
        g2.drawLine(tile - 10, 14, tile - 4, tile - 6);
        g2.drawLine(10, 15, tile - 10, 14);

        Polygon brillo = new Polygon(
                new int[]{13, 19, 11, 7},
                new int[]{5, 5, 14, 14},
                4
        );
        g2.setColor(new Color(255, 255, 255, 165));
        g2.fillPolygon(brillo);

        g2.setColor(new Color(186, 230, 253, 195));
        g2.setStroke(new BasicStroke(1.3f));
        g2.drawPolygon(bloque);
        g2.setStroke(new BasicStroke(1f));
    }

    private void renderizarMuroDesierto(Graphics2D g2, int tile, int seed) {
        g2.setColor(new Color(194, 129, 53));
        g2.fillRect(0, 0, tile, tile);

        Path2D duna = new Path2D.Double();
        duna.moveTo(0, tile * 0.36);
        duna.quadTo(tile * 0.35, tile * 0.14, tile * 0.70, tile * 0.32);
        duna.quadTo(tile * 0.88, tile * 0.40, tile, tile * 0.26);
        duna.lineTo(tile, 0);
        duna.lineTo(0, 0);
        duna.closePath();
        g2.setColor(new Color(230, 173, 92));
        g2.fill(duna);

        g2.setColor(new Color(248, 213, 148));
        g2.fillRect(2, 2, tile - 4, Math.max(4, tile / 7));

        g2.setColor(new Color(140, 83, 25));
        g2.fillRect(0, tile - 6, tile, 6);

        g2.setColor(new Color(254, 243, 199));
        g2.fillRect(6 + seed, tile / 2, 2, 2);
        g2.fillRect(tile - 10 - (seed % 7), tile - 14, 2, 2);

        g2.setColor(new Color(110, 61, 18));
        g2.drawRect(0, 0, tile - 1, tile - 1);
    }

    private void renderizarMuroFuego(Graphics2D g2, int tile, int frameIdx) {
        g2.setColor(new Color(30, 9, 11));
        g2.fillRect(0, 0, tile, tile);
        g2.setColor(new Color(59, 16, 18));
        g2.fillRect(2, tile - 11, tile - 4, 9);
        g2.setColor(new Color(127, 29, 29));
        g2.drawRect(1, tile - 11, tile - 2, 10);

        double ang = (frameIdx / 8.0) * Math.PI * 2.0;
        double sway = Math.sin(ang) * 3.0;
        double flicker = Math.cos(ang * 2.0) * 2.0;
        double cx = tile / 2.0;
        double baseY = tile - 7.0;

        g2.setColor(new Color(255, 110, 0, 58));
        g2.fillOval(2, 2, tile - 4, tile - 4);

        Path2D llamaRoja = new Path2D.Double();
        llamaRoja.moveTo(cx - tile * 0.33, baseY);
        llamaRoja.quadTo(cx - tile * 0.35, baseY - tile * 0.40, cx + sway, 3 + flicker);
        llamaRoja.quadTo(cx + tile * 0.35, baseY - tile * 0.40, cx + tile * 0.33, baseY);
        llamaRoja.closePath();
        g2.setColor(new Color(239, 68, 68));
        g2.fill(llamaRoja);

        Path2D llamaNaranja = new Path2D.Double();
        llamaNaranja.moveTo(cx - tile * 0.23, baseY);
        llamaNaranja.quadTo(cx - tile * 0.23, baseY - tile * 0.32, cx + sway * 0.7, tile * 0.24 + flicker * 0.7);
        llamaNaranja.quadTo(cx + tile * 0.23, baseY - tile * 0.32, cx + tile * 0.23, baseY);
        llamaNaranja.closePath();
        g2.setColor(new Color(249, 115, 22));
        g2.fill(llamaNaranja);

        Path2D llamaAmarilla = new Path2D.Double();
        llamaAmarilla.moveTo(cx - tile * 0.12, baseY);
        llamaAmarilla.quadTo(cx - tile * 0.12, baseY - tile * 0.20, cx + sway * 0.4, tile * 0.44 + flicker * 0.4);
        llamaAmarilla.quadTo(cx + tile * 0.12, baseY - tile * 0.20, cx + tile * 0.12, baseY);
        llamaAmarilla.closePath();
        g2.setColor(new Color(253, 224, 71));
        g2.fill(llamaAmarilla);

        g2.setColor(new Color(254, 240, 138));
        g2.fillRect((int) (cx + sway) - 1, (int) (baseY - tile * 0.55 - frameIdx * 0.8), 2, 2);
    }

    private void dibujarBloqueDestructibleTematico(Graphics2D g2, int x, int y, int tile, TipoEscenario esc) {
        if (cacheDestructible != null) {
            g2.drawImage(cacheDestructible, x, y, null);
        }
    }

    private void renderizarBloqueDestructible(Graphics2D g2, int tile, TipoEscenario esc) {
        g2.setColor(new Color(0, 0, 0, 105));
        g2.fillOval(4, tile - 8, tile - 8, 7);

        if (esc == TipoEscenario.HIELO) {
            Polygon izq = new Polygon(
                    new int[]{5, 4, 13, 19, 15},
                    new int[]{tile - 7, 17, 9, 18, tile - 6},
                    5
            );
            g2.setColor(new Color(56, 189, 248, 82));
            g2.fillPolygon(izq);
            g2.setColor(new Color(224, 247, 255, 215));
            g2.drawPolygon(izq);

            Polygon centro = new Polygon(
                    new int[]{14, 13, tile / 2, tile - 12, tile - 15},
                    new int[]{tile - 6, 13, 3, 12, tile - 6},
                    5
            );
            g2.setColor(new Color(186, 230, 253, 98));
            g2.fillPolygon(centro);
            g2.setColor(new Color(255, 255, 255, 225));
            g2.drawPolygon(centro);

            Polygon der = new Polygon(
                    new int[]{tile - 15, tile - 13, tile - 6, tile - 4},
                    new int[]{tile - 6, 17, 14, tile - 8},
                    4
            );
            g2.setColor(new Color(125, 211, 252, 88));
            g2.fillPolygon(der);
            g2.setColor(new Color(224, 247, 255, 200));
            g2.drawPolygon(der);

            g2.setColor(Color.WHITE);
            g2.fillRect(tile / 2 - 1, 2, 2, 5);
            g2.fillRect(tile / 2 - 3, 4, 6, 1);

            g2.setColor(new Color(253, 224, 71, 220));
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawLine(tile / 2, 9, tile / 2 - 3, tile / 2);
            g2.drawLine(tile / 2 - 3, tile / 2, tile / 2 + 2, tile - 10);
            g2.setStroke(new BasicStroke(1f));

        } else if (esc == TipoEscenario.DESIERTO) {
            g2.setColor(new Color(133, 77, 14));
            g2.fillRect(5, 5, tile - 10, tile - 10);
            g2.setColor(new Color(202, 138, 4));
            g2.fillRect(7, 7, tile - 14, tile - 14);
            g2.setColor(new Color(66, 32, 6));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRect(5, 5, tile - 10, tile - 10);
            g2.drawLine(7, 7, tile - 7, tile - 7);
            g2.drawLine(tile - 7, 7, 7, tile - 7);
            g2.setStroke(new BasicStroke(1f));
        } else {
            Polygon roca = new Polygon(
                    new int[]{6, 5, 17, tile - 5, tile - 5},
                    new int[]{tile - 6, 12, 5, 11, tile - 7},
                    5
            );
            g2.setColor(new Color(69, 26, 26));
            g2.fillPolygon(roca);
            g2.setColor(new Color(251, 146, 60));
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawLine(11, 12, tile / 2, tile / 2 + 2);
            g2.drawLine(tile / 2, tile / 2 + 2, tile - 10, 15);
            g2.drawLine(tile / 2, tile / 2 + 2, tile / 2 - 2, tile - 8);
            g2.setStroke(new BasicStroke(1f));
        }
    }

    private void dibujarEstelaLightRibbon(Graphics2D g2, int px, int py, int tile, double pulso) {
        int alpha = (int) (125 + 65 * pulso);
        g2.setColor(new Color(0, 229, 255, alpha));
        g2.fillRoundRect(px + 3, py + 3, tile - 6, tile - 6, 8, 8);
        g2.setColor(new Color(224, 247, 255));
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawRoundRect(px + 3, py + 3, tile - 6, tile - 6, 8, 8);
        g2.drawLine(px + 8, py + tile / 2, px + tile - 8, py + tile / 2);
        g2.drawLine(px + tile / 2, py + 8, px + tile / 2, py + tile - 8);
        g2.setStroke(new BasicStroke(1f));
    }

    /**
     * Dibuja un portal teletransportador luminoso con arco de salida y etiqueta P1 / P2 / P3.
     */
    private void dibujarPortalTeletransportador(Graphics2D g2, int px, int py, int tile,
                                                String etiqueta, Color color, double pulso) {
        int cx = px + tile / 2;
        int cy = py + tile / 2;

        // Resplandor base del teletransportador
        int alphaGlow = (int) (55 + 45 * pulso);
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alphaGlow));
        g2.fillRoundRect(px + 2, py + 2, tile - 4, tile - 4, 10, 10);

        // Anillos concéntricos de teletransportador TRON
        int rExt = (int) (tile * 0.42);
        int rInt = (int) (tile * (0.26 + 0.04 * pulso));
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(cx - rExt, cy - rExt, rExt * 2, rExt * 2);

        g2.setColor(new Color(255, 255, 255, 190));
        g2.setStroke(new BasicStroke(1.3f));
        g2.drawOval(cx - rInt, cy - rInt, rInt * 2, rInt * 2);

        // Pequeño marco de portica de salida en la parte superior del pad
        int arcoW = Math.max(12, tile / 3);
        int arcoH = Math.max(7, tile / 5);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2f));
        g2.drawArc(cx - arcoW / 2, py + 4, arcoW, arcoH * 2, 0, 180);
        g2.setStroke(new BasicStroke(1f));

        // Etiqueta clara P1 / P2 / P3
        g2.setFont(new Font("Monospaced", Font.BOLD, Math.max(11, tile / 3)));
        FontMetrics fm = g2.getFontMetrics();
        int tx = cx - fm.stringWidth(etiqueta) / 2;
        int ty = cy + fm.getAscent() / 2 + 1;
        g2.setColor(new Color(0, 0, 0, 180));
        g2.drawString(etiqueta, tx + 1, ty + 1);
        g2.setColor(Color.WHITE);
        g2.drawString(etiqueta, tx, ty);

        // Si el jugador local está resguardado en este Portal, resaltar escudo de Zona Segura
        EstadoJuegoDTO.JugadorDTO mio = buscarJugador(miJugadorId);
        if (mio != null && mio.vivo && ("P" + mio.id).equals(etiqueta)) {
            int gx = (int) Math.round(mio.x);
            int gy = (int) Math.round(mio.y);
            int colPortal = (px - (getWidth() - (estadoActual.columnas > 0 ? estadoActual.columnas : COLUMNAS_DEFECTO) * tile) / 2) / tile;
            int filaPortal = (py - (getHeight() - (estadoActual.filas > 0 ? estadoActual.filas : FILAS_DEFECTO) * tile) / 2) / tile;
            if (gx == colPortal && gy == filaPortal) {
                g2.setColor(new Color(16, 185, 129, (int) (75 + 45 * pulso)));
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(px + 1, py + 1, tile - 2, tile - 2, 10, 10);
                g2.setStroke(new BasicStroke(1f));
                g2.setFont(new Font("Monospaced", Font.BOLD, 9));
                FontMetrics fms = g2.getFontMetrics();
                String seguro = "ZONA SEGURA";
                g2.setColor(new Color(52, 211, 153));
                g2.drawString(seguro, cx - fms.stringWidth(seguro) / 2, py + tile + 10);
            }
        }
    }

    private void dibujarNucleoEnergia(Graphics2D g2, int px, int py, int tile, TipoEscenario esc, double pulso) {
        float cx = px + tile / 2f;
        float cy = py + tile / 2f;
        Color colorExt = (esc == TipoEscenario.FUEGO) ? new Color(255, 69, 0)
                : (esc == TipoEscenario.DESIERTO) ? EstilosUI.ORO_NUCLEO
                : EstilosUI.CIAN_CRISTAL;

        float radio = (float) (tile * (1.25 + 0.25 * pulso));
        RadialGradientPaint aura = new RadialGradientPaint(
                cx, cy, radio,
                new float[]{0f, 0.5f, 1f},
                new Color[]{
                    new Color(255, 255, 255, 210),
                    new Color(colorExt.getRed(), colorExt.getGreen(), colorExt.getBlue(), 130),
                    new Color(colorExt.getRed(), colorExt.getGreen(), colorExt.getBlue(), 0)
                }
        );
        g2.setPaint(aura);
        g2.fill(new Ellipse2D.Float(cx - radio, cy - radio, radio * 2, radio * 2));

        // Anillo metálico del Reactor
        int baseR = (int) (tile * 0.42);
        g2.setColor(new Color(20, 30, 48));
        g2.fillOval((int) cx - baseR, (int) cy - baseR, baseR * 2, baseR * 2);
        g2.setColor(colorExt);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval((int) cx - baseR, (int) cy - baseR, baseR * 2, baseR * 2);

        // Cristal interno del Reactor
        int r = (int) (tile * 0.30);
        Polygon rombo = new Polygon(
                new int[]{(int) cx, (int) cx + r, (int) cx, (int) cx - r},
                new int[]{(int) cy - r, (int) cy, (int) cy + r, (int) cy},
                4
        );
        g2.setColor(colorExt);
        g2.fillPolygon(rombo);
        g2.setColor(Color.WHITE);
        g2.drawPolygon(rombo);
        g2.setStroke(new BasicStroke(1f));

        // Barra de vida del Núcleo en Modo Supervivencia
        if ("SUPERVIVENCIA".equalsIgnoreCase(estadoActual.modoJuego)) {
            int bw = tile + 12;
            int bx = (int) cx - bw / 2;
            int by = py - 9;
            g2.setColor(new Color(0, 0, 0, 190));
            g2.fillRect(bx, by, bw, 6);
            double ratio = Math.max(0.0, Math.min(1.0, (double) estadoActual.hpNucleo / Math.max(1, estadoActual.hpNucleoMax)));
            g2.setColor(EstilosUI.ORO_NUCLEO);
            g2.fillRect(bx + 1, by + 1, (int) ((bw - 2) * ratio), 4);
        }
    }

    private void dibujarCristales(Graphics2D g2, int tile, int ox, int oy, double pulso) {
        for (EstadoJuegoDTO.CristalDTO c : estadoActual.cristales) {
            int cx = ox + c.x * tile + tile / 2;
            int cy = oy + c.y * tile + tile / 2 + (int) Math.round((pulso - 0.5) * 3.0);
            int r = Math.max(6, (int) (tile * 0.24));

            g2.setColor(new Color(0, 229, 255, 78));
            g2.fillOval(cx - r - 4, cy - r - 4, (r + 4) * 2, (r + 4) * 2);

            Polygon gema = new Polygon(
                    new int[]{cx, cx + r, cx, cx - r},
                    new int[]{cy - r - 2, cy, cy + r + 2, cy},
                    4
            );
            g2.setColor(EstilosUI.CIAN_CRISTAL);
            g2.fillPolygon(gema);
            g2.setColor(Color.WHITE);
            g2.drawPolygon(gema);
        }
    }

    private void dibujarConsumibles(Graphics2D g2, int tile, int ox, int oy, double pulso) {
        for (EstadoJuegoDTO.ConsumibleDTO c : estadoActual.consumibles) {
            int px = ox + c.x * tile;
            int py = oy + c.y * tile;
            int cx = px + tile / 2;
            int cy = py + tile / 2;
            int r = Math.max(8, (int) (tile * 0.29));

            Color color;
            String icono;
            if ("POCION_SALUD".equalsIgnoreCase(c.tipo)) {
                color = new Color(239, 68, 68);
                icono = "+";
            } else if ("PROPULSOR_VELOCIDAD".equalsIgnoreCase(c.tipo)) {
                color = new Color(250, 204, 21);
                icono = "»";
            } else if ("SUPERCARGADOR".equalsIgnoreCase(c.tipo)) {
                color = new Color(56, 189, 248);
                icono = "⚡";
            } else {
                color = new Color(203, 213, 225);
                icono = "◈";
            }

            int halo = r + 3 + (int) (pulso * 3);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 75));
            g2.fillOval(cx - halo, cy - halo, halo * 2, halo * 2);

            g2.setColor(new Color(15, 23, 42));
            g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(cx - r, cy - r, r * 2, r * 2);
            g2.setStroke(new BasicStroke(1f));

            g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, tile / 3)));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(color);
            g2.drawString(icono, cx - fm.stringWidth(icono) / 2, cy + fm.getAscent() / 2 - 2);
        }
    }

    private void dibujarProyectiles(Graphics2D g2, int tile, int ox, int oy) {
        for (EstadoJuegoDTO.ProyectilDTO p : estadoActual.proyectiles) {
            int cx = (int) Math.round(ox + (p.x + 0.5) * tile);
            int cy = (int) Math.round(oy + (p.y + 0.5) * tile);
            int dx = deltaX(p.direccion);
            int dy = deltaY(p.direccion);

            if (p.perforante) {
                // Disco de Luz Perforante con estela láser cian TRON
                g2.setColor(new Color(0, 229, 255, 140));
                g2.setStroke(new BasicStroke(6f));
                g2.drawLine(cx - dx * 20, cy - dy * 20, cx, cy);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(cx - dx * 16, cy - dy * 16, cx, cy);

                g2.setColor(new Color(10, 25, 47));
                g2.fillOval(cx - 7, cy - 7, 14, 14);
                g2.setColor(EstilosUI.CIAN_CRISTAL);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(cx - 7, cy - 7, 14, 14);
                g2.setStroke(new BasicStroke(1f));
            } else {
                // Pulso de luz primario
                g2.setColor(new Color(251, 146, 60, 150));
                g2.fillOval(cx - 6, cy - 6, 12, 12);
                g2.setColor(Color.YELLOW);
                g2.fillOval(cx - 3, cy - 3, 6, 6);
            }
        }
    }

    private void dibujarGuardias(Graphics2D g2, int tile, int ox, int oy, double pulso) {
        for (EstadoJuegoDTO.GuardiaDTO guardia : estadoActual.guardias) {
            int cx = (int) Math.round(ox + (getRenderX(guardia) + 0.5) * tile);
            int cy = (int) Math.round(oy + (getRenderY(guardia) + 0.5) * tile);

            // Si el guardia Rinzler fue eliminado, mostrar contador de respawn de 10s
            if (!guardia.vivo) {
                g2.setColor(new Color(255, 145, 0, 55));
                g2.fillOval(cx - 14, cy - 14, 28, 28);
                g2.setColor(EstilosUI.ORO_NUCLEO);
                g2.setFont(new Font("Monospaced", Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                String koTxt = String.format(Locale.US, "KO %.1fs", guardia.tiempoRespawn);
                g2.drawString(koTxt, cx - fm.stringWidth(koTxt) / 2, cy + 4);
                continue;
            }

            boolean persiguiendo = "PERSECUCION".equalsIgnoreCase(guardia.estado);

            // Cono de escaneo láser direccional
            double angBase = anguloDireccion(guardia.direccion);
            double radioEscaneo = persiguiendo ? tile * 1.40 : tile * 1.02;
            g2.setColor(persiguiendo
                    ? new Color(255, 23, 68, (int) (55 + 35 * pulso))
                    : new Color(255, 145, 0, 42));
            g2.fill(new Arc2D.Double(cx - radioEscaneo, cy - radioEscaneo,
                    radioEscaneo * 2, radioEscaneo * 2, angBase - 28, 56, Arc2D.PIE));

            // Sombra en el suelo
            g2.setColor(new Color(0, 0, 0, 130));
            g2.fillOval(cx - 12, cy + tile / 3 - 2, 24, 9);

            // Sprite Pixel-Art de Rinzler
            BufferedImage sprite = SpritesPixelArt.getSpriteGuardia(persiguiendo);
            SpritesPixelArt.dibujarCentrado(g2, sprite, cx, cy, (int) (tile * 0.88));

            // Barra de vida (HP) de Rinzler para indicar que puede ser eliminado
            int bw = Math.max(30, tile - 8);
            int bx = cx - bw / 2;
            int by = cy - tile / 2 - 4;
            g2.setColor(new Color(0, 0, 0, 195));
            g2.fillRect(bx, by, bw, 5);
            double ratioHp = Math.max(0.0, Math.min(1.0, (double) guardia.hp / Math.max(1, guardia.hpMax)));
            g2.setColor(new Color(239, 68, 68));
            g2.fillRect(bx + 1, by + 1, (int) ((bw - 2) * ratioHp), 3);

            // Alerta ! LOCK-ON !
            if (persiguiendo) {
                g2.setColor(EstilosUI.ORO_NUCLEO);
                g2.setFont(new Font("Monospaced", Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                String txt = "! LOCK-ON !";
                g2.drawString(txt, cx - fm.stringWidth(txt) / 2, by - 3);
            }
        }
    }

    private void dibujarResplandoresJugadores(Graphics2D g2, int tile, int ox, int oy, double pulso) {
        for (EstadoJuegoDTO.JugadorDTO j : estadoActual.jugadores) {
            if (!j.vivo || j.camuflajeActivo || j.nivelResplandor <= 0.0) {
                continue;
            }
            float cx = (float) (ox + (getRenderX(j) + 0.5) * tile);
            float cy = (float) (oy + (getRenderY(j) + 0.5) * tile);
            float radio = (float) (tile * (0.85 + j.nivelResplandor * 0.25 + 0.15 * pulso));
            int intensidad = Math.min(205, (int) (80 + j.nivelResplandor * 18));

            RadialGradientPaint glow = new RadialGradientPaint(
                    cx, cy, radio,
                    new float[]{0f, 0.55f, 1f},
                    new Color[]{
                        new Color(0, 229, 255, intensidad),
                        new Color(255, 215, 64, intensidad / 2),
                        new Color(0, 229, 255, 0)
                    }
            );
            g2.setPaint(glow);
            g2.fill(new Ellipse2D.Float(cx - radio, cy - radio, radio * 2, radio * 2));
        }
    }

    private void dibujarJugadores(Graphics2D g2, int tile, int ox, int oy, double pulso) {
        for (EstadoJuegoDTO.JugadorDTO j : estadoActual.jugadores) {
            boolean esMio = (j.id == miJugadorId);
            if (!esMio && j.camuflajeActivo) {
                continue;
            }

            int cx = (int) Math.round(ox + (getRenderX(j) + 0.5) * tile);
            int cy = (int) Math.round(oy + (getRenderY(j) + 0.5) * tile);

            Composite compAnterior = g2.getComposite();
            if (!j.vivo) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f));
            } else if (j.camuflajeActivo && esMio) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.42f));
            }

            // Sombra proyectada
            g2.setColor(new Color(0, 0, 0, 130));
            g2.fillOval(cx - 12, cy + tile / 3, 24, 9);

            // Anillo de color del jugador bajo los pies
            Color auraJugador = EstilosUI.parsearColorHex(j.colorHex, EstilosUI.CIAN_CRISTAL);
            g2.setColor(new Color(auraJugador.getRed(), auraJugador.getGreen(), auraJugador.getBlue(), esMio ? 165 : 105));
            g2.setStroke(new BasicStroke(esMio ? 2f : 1.3f));
            g2.drawOval(cx - 13, cy + tile / 4, 26, 11);
            g2.setStroke(new BasicStroke(1f));

            // Bóveda Hexagonal giratoria del Tanque (Daft Silver)
            if (j.vivo && j.escudoActivo) {
                Polygon hex = new Polygon();
                double radioHex = tile * 0.58;
                double rot = frameAnimacion * 0.08;
                for (int i = 0; i < 6; i++) {
                    double ang = (Math.PI / 3.0) * i + rot;
                    hex.addPoint((int) Math.round(cx + Math.cos(ang) * radioHex),
                            (int) Math.round(cy + Math.sin(ang) * radioHex));
                }
                g2.setColor(new Color(16, 185, 129, (int) (55 + 25 * pulso)));
                g2.fillPolygon(hex);
                g2.setColor(new Color(52, 211, 153));
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawPolygon(hex);
                g2.setStroke(new BasicStroke(1f));
            }

            // Sprite Pixel-Art estilizado (Daft Gold, Daft Silver o Sam Flynn)
            BufferedImage sprite = SpritesPixelArt.getSpriteHeroe(j.tipoHeroe);
            SpritesPixelArt.dibujarCentrado(g2, sprite, cx, cy - 2, (int) (tile * 0.96));

            // Pequeño indicador direccional luminoso
            int dx = deltaX(j.direccion);
            int dy = deltaY(j.direccion);
            g2.setColor(auraJugador);
            g2.fillOval(cx + dx * (tile / 2 - 2) - 3, cy + dy * (tile / 2 - 2) - 3, 6, 6);

            g2.setComposite(compAnterior);
        }
    }

    private void dibujarParticulasBioma(Graphics2D g2, int ox, int oy, int w, int h, TipoEscenario esc) {
        for (int i = 0; i < 18; i++) {
            int px = ox + (int) ((i * 97 + frameAnimacion * (esc == TipoEscenario.DESIERTO ? 3.0 : 1.0)) % w);
            int py = oy + (int) (((i * 61 + frameAnimacion * (esc == TipoEscenario.FUEGO ? -2.0 : 1.5)) % h + h) % h);
            if (esc == TipoEscenario.HIELO) {
                g2.setColor(new Color(224, 247, 255, 145));
                g2.fillRect(px, py, 3, 3);
            } else if (esc == TipoEscenario.DESIERTO) {
                g2.setColor(new Color(253, 224, 71, 100));
                g2.fillRect(px, py, 7, 2);
            } else {
                g2.setColor(new Color(255, 140, 40, 185));
                g2.fillRect(px, py, 3, 3);
            }
        }
    }

    private void dibujarNieblaDeGuerra(Graphics2D g2, int cols, int filas, int tile, int ox, int oy,
                                       Point posNucleo, TipoEscenario esc) {
        EstadoJuegoDTO.JugadorDTO mio = buscarJugador(miJugadorId);
        if (mio == null || !estadoActual.enCurso || cacheNiebla == null) {
            return;
        }

        int anchoMapa = cols * tile;
        int altoMapa = filas * tile;
        Graphics2D fg = cacheNiebla.createGraphics();
        fg.setComposite(AlphaComposite.Src);
        fg.setColor(new Color(4, 7, 14, esc.getOpacidadNiebla()));
        fg.fillRect(0, 0, anchoMapa, altoMapa);

        // Recortes rápidos con AlphaComposite.Clear (mucho más veloz que Area.subtract por frame)
        fg.setComposite(AlphaComposite.Clear);

        int vision = (int) Math.round(tile * 5.8);
        int mx = (int) Math.round((getRenderX(mio) + 0.5) * tile);
        int my = (int) Math.round((getRenderY(mio) + 0.5) * tile);
        fg.fillOval(mx - vision, my - vision, vision * 2, vision * 2);

        if (posNucleo != null) {
            int nx = (int) Math.round((posNucleo.x + 0.5) * tile);
            int ny = (int) Math.round((posNucleo.y + 0.5) * tile);
            int radioNucleo = (int) Math.round(tile * 2.8);
            fg.fillOval(nx - radioNucleo, ny - radioNucleo, radioNucleo * 2, radioNucleo * 2);
        }

        for (EstadoJuegoDTO.JugadorDTO j : estadoActual.jugadores) {
            if (j.vivo && !j.camuflajeActivo && j.nivelResplandor > 0.0) {
                int rx = (int) Math.round((getRenderX(j) + 0.5) * tile);
                int ry = (int) Math.round((getRenderY(j) + 0.5) * tile);
                int radioBrillo = (int) Math.round(tile * (1.5 + j.nivelResplandor * 0.35));
                fg.fillOval(rx - radioBrillo, ry - radioBrillo, radioBrillo * 2, radioBrillo * 2);
            }
        }
        fg.dispose();

        g2.drawImage(cacheNiebla, ox, oy, null);
    }

    private void dibujarEtiquetasSobreNiebla(Graphics2D g2, int tile, int ox, int oy) {
        EstadoJuegoDTO.JugadorDTO mio = buscarJugador(miJugadorId);
        for (EstadoJuegoDTO.JugadorDTO j : estadoActual.jugadores) {
            boolean esMio = (j.id == miJugadorId);
            if (!esMio && j.camuflajeActivo) {
                continue;
            }
            if (!esMio && j.nivelResplandor <= 0.0 && mio != null && estadoActual.enCurso) {
                double dist = Math.hypot(j.x - mio.x, j.y - mio.y);
                if (dist > 6.2) {
                    continue;
                }
            }

            int cx = (int) Math.round(ox + (getRenderX(j) + 0.5) * tile);
            int cy = (int) Math.round(oy + (getRenderY(j) + 0.5) * tile);

            int bw = Math.max(34, tile - 2);
            int bx = cx - bw / 2;
            int by = cy - tile / 2 - 9;
            g2.setColor(new Color(0, 0, 0, 200));
            g2.fillRect(bx, by, bw, 6);
            double ratio = Math.max(0.0, Math.min(1.0, (double) j.hp / Math.max(1, j.hpMax)));
            g2.setColor(ratio > 0.35 ? EstilosUI.VERDE_SALUD : EstilosUI.ROJO_ALERTA);
            g2.fillRect(bx + 1, by + 1, (int) ((bw - 2) * ratio), 4);

            g2.setFont(new Font("Monospaced", Font.BOLD, 11));
            String texto = j.vivo
                    ? ("P" + j.id + (j.cristalesInventario > 0 ? " ♦" + j.cristalesInventario : ""))
                    : String.format(Locale.US, "P%d (%.1fs)", j.id, j.tiempoRespawn);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Color.WHITE);
            g2.drawString(texto, cx - fm.stringWidth(texto) / 2, by - 3);
        }
    }

    private void dibujarBanners(Graphics2D g2) {
        if (estadoActual.enCuentaRegresiva && estadoActual.enCurso && !estadoActual.terminado) {
            String banner = String.format(Locale.US, "¡CUENTA REGRESIVA FINAL! P%d extrae en %.1fs",
                    estadoActual.idLiderCuentaRegresiva, estadoActual.tiempoCuentaRegresiva);
            dibujarBannerSuperior(g2, banner, new Color(220, 38, 38, 230), Color.WHITE);
        } else if (!estadoActual.enCurso && !estadoActual.terminado) {
            String banner = "SALA DE ESPERA (" + estadoActual.jugadores.size()
                    + "/3 jugadores) — Presiona F2 o 'Iniciar Partida' para comenzar";
            dibujarBannerSuperior(g2, banner, new Color(10, 18, 34, 230), EstilosUI.CIAN_CRISTAL);
        } else if (estadoActual.terminado) {
            g2.setColor(new Color(0, 0, 0, 175));
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setFont(new Font("SansSerif", Font.BOLD, 28));
            String titulo = (estadoActual.ganadorId >= 0) ? "¡EXTRACCIÓN COMPLETADA!" : "¡FIN DE LA RED — DERROTA!";
            Color colorTitulo = (estadoActual.ganadorId >= 0) ? EstilosUI.ORO_NUCLEO : EstilosUI.ROJO_ALERTA;
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(colorTitulo);
            g2.drawString(titulo, (getWidth() - fm.stringWidth(titulo)) / 2, getHeight() / 2 - 20);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
            FontMetrics fm2 = g2.getFontMetrics();
            String msg = estadoActual.mensajeEstado != null ? estadoActual.mensajeEstado : "";
            g2.setColor(Color.WHITE);
            g2.drawString(msg, (getWidth() - fm2.stringWidth(msg)) / 2, getHeight() / 2 + 16);

            String sub = "Usa los botones del panel derecho para Reiniciar o volver al Menú";
            g2.setFont(EstilosUI.FUENTE_PEQUENA);
            FontMetrics fm3 = g2.getFontMetrics();
            g2.setColor(EstilosUI.TEXTO_SECUNDARIO);
            g2.drawString(sub, (getWidth() - fm3.stringWidth(sub)) / 2, getHeight() / 2 + 46);
        }
    }

    private void dibujarBannerSuperior(Graphics2D g2, String texto, Color fondo, Color textoColor) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(texto) + 34;
        int h = 32;
        int x = (getWidth() - w) / 2;
        int y = 10;

        g2.setColor(fondo);
        g2.fillRoundRect(x, y, w, h, 12, 12);
        g2.setColor(textoColor);
        g2.drawRoundRect(x, y, w, h, 12, 12);
        g2.drawString(texto, x + 17, y + 21);
    }

    private void dibujarMensajeCentrado(Graphics2D g2, String msg, Color color) {
        g2.setFont(EstilosUI.FUENTE_SUBTITULO);
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(color);
        g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
    }

    private Point buscarPosicionChar(String mapa, int cols, int filas, char objetivo) {
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < cols; c++) {
                int idx = f * cols + c;
                if (idx < mapa.length() && mapa.charAt(idx) == objetivo) {
                    return new Point(c, f);
                }
            }
        }
        return null;
    }

    private List<Point> buscarPortales(String mapa, int cols, int filas) {
        List<Point> lista = new ArrayList<>();
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < cols; c++) {
                int idx = f * cols + c;
                if (idx < mapa.length()) {
                    char ch = mapa.charAt(idx);
                    if (ch == '1' || ch == '2' || ch == '3') {
                        lista.add(new Point(c, f));
                    }
                }
            }
        }
        return lista;
    }

    private EstadoJuegoDTO.JugadorDTO buscarJugador(int id) {
        if (estadoActual == null) {
            return null;
        }
        for (EstadoJuegoDTO.JugadorDTO j : estadoActual.jugadores) {
            if (j.id == id) {
                return j;
            }
        }
        return null;
    }

    private double anguloDireccion(String dir) {
        if ("ARRIBA".equalsIgnoreCase(dir)) {
            return 90;
        }
        if ("ABAJO".equalsIgnoreCase(dir)) {
            return 270;
        }
        if ("IZQUIERDA".equalsIgnoreCase(dir)) {
            return 180;
        }
        return 0;
    }

    private int deltaX(String dir) {
        if ("IZQUIERDA".equalsIgnoreCase(dir)) {
            return -1;
        }
        if ("DERECHA".equalsIgnoreCase(dir)) {
            return 1;
        }
        return 0;
    }

    private int deltaY(String dir) {
        if ("ARRIBA".equalsIgnoreCase(dir)) {
            return -1;
        }
        if ("ABAJO".equalsIgnoreCase(dir)) {
            return 1;
        }
        return 0;
    }
}
