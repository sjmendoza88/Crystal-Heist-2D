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
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.util.Locale;
import javax.swing.JPanel;
import red.protocolo.EstadoJuegoDTO;

/**
 * Lienzo principal 2D (vista top-down) de Crystal Heist 2D.
 * Renderiza el laberinto, el Núcleo de Energía, las Zonas de Escape, cristales,
 * consumibles, proyectiles, Guardias IA, héroes, resplandor progresivo y camuflaje/niebla.
 */
public class PanelJuego2D extends JPanel {

    public static final int TAM_CELDA_BASE = 42;
    public static final int COLUMNAS_DEFECTO = 21;
    public static final int FILAS_DEFECTO = 15;

    private EstadoJuegoDTO estadoActual;
    private int miJugadorId = -1;
    private int frameAnimacion = 0;

    public PanelJuego2D() {
        setPreferredSize(new Dimension(COLUMNAS_DEFECTO * TAM_CELDA_BASE, FILAS_DEFECTO * TAM_CELDA_BASE));
        setBackground(EstilosUI.FONDO_OSCURO);
        setFocusable(true);
        setDoubleBuffered(true);
    }

    public void actualizarEstado(EstadoJuegoDTO estado, int miJugadorId) {
        this.estadoActual = estado;
        this.miJugadorId = miJugadorId;
        this.frameAnimacion++;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (estadoActual == null || estadoActual.mapaCodificado == null || estadoActual.mapaCodificado.isEmpty()) {
            dibujarMensajeCentrado(g2, "Conectando con el servidor de Crystal Heist 2D...", EstilosUI.CIAN_CRISTAL);
            g2.dispose();
            return;
        }

        int cols = estadoActual.columnas > 0 ? estadoActual.columnas : COLUMNAS_DEFECTO;
        int filas = estadoActual.filas > 0 ? estadoActual.filas : FILAS_DEFECTO;

        int tile = Math.max(20, Math.min(getWidth() / cols, getHeight() / filas));
        int offsetX = (getWidth() - cols * tile) / 2;
        int offsetY = (getHeight() - filas * tile) / 2;

        double pulso = 0.5 + 0.5 * Math.sin(frameAnimacion * 0.25);

        // 1. Mapa base (pasillos, muros, bloques, zonas de escape y núcleo)
        dibujarMapa(g2, cols, filas, tile, offsetX, offsetY, pulso);

        // 2. Cristales en el suelo y Consumibles
        dibujarCristales(g2, tile, offsetX, offsetY, pulso);
        dibujarConsumibles(g2, tile, offsetX, offsetY, pulso);

        // 3. Proyectiles
        dibujarProyectiles(g2, tile, offsetX, offsetY);

        // 4. Guardias IA
        dibujarGuardias(g2, tile, offsetX, offsetY, pulso);

        // 5. Resplandor atmosférico de jugadores con cristales + Jugadores
        dibujarResplandoresJugadores(g2, tile, offsetX, offsetY, pulso);
        dibujarJugadores(g2, tile, offsetX, offsetY);

        // 6. Niebla de guerra suave (respetando visión propia, núcleo y brillo de cristales)
        dibujarNieblaDeGuerra(g2, cols, filas, tile, offsetX, offsetY);

        // 7. Re-dibujar resplandores intensos y barras de jugadores visibles sobre la niebla
        dibujarEtiquetasSobreNiebla(g2, tile, offsetX, offsetY);

        // 8. Banners de estado (Sala de espera, Cuenta regresiva final o Fin de partida)
        dibujarBanners(g2);

        g2.dispose();
    }

    private void dibujarMapa(Graphics2D g2, int cols, int filas, int tile, int ox, int oy, double pulso) {
        String mapa = estadoActual.mapaCodificado;
        for (int fila = 0; fila < filas; fila++) {
            for (int col = 0; col < cols; col++) {
                int idx = fila * cols + col;
                char c = (idx < mapa.length()) ? mapa.charAt(idx) : '.';
                int px = ox + col * tile;
                int py = oy + fila * tile;

                // Suelo base de mazmorra
                g2.setColor((fila + col) % 2 == 0 ? new Color(24, 30, 40) : new Color(21, 26, 35));
                g2.fillRect(px, py, tile, tile);
                g2.setColor(new Color(32, 39, 52));
                g2.drawRect(px, py, tile, tile);

                switch (c) {
                    case '#':
                        dibujarMuroFijo(g2, px, py, tile);
                        break;
                    case 'B':
                        dibujarBloqueDestructible(g2, px, py, tile);
                        break;
                    case 'T':
                        dibujarTrampaMuro(g2, px, py, tile, pulso);
                        break;
                    case 'N':
                        dibujarNucleoEnergia(g2, px, py, tile, pulso);
                        break;
                    case '1':
                        dibujarZonaEscape(g2, px, py, tile, "Z1", EstilosUI.AZUL_TIRADOR, pulso);
                        break;
                    case '2':
                        dibujarZonaEscape(g2, px, py, tile, "Z2", EstilosUI.VERDE_SALUD, pulso);
                        break;
                    case '3':
                        dibujarZonaEscape(g2, px, py, tile, "Z3", EstilosUI.MORADO_SABOTEADOR, pulso);
                        break;
                    default:
                        break;
                }
            }
        }
    }

    private void dibujarMuroFijo(Graphics2D g2, int px, int py, int tile) {
        g2.setColor(new Color(44, 52, 66));
        g2.fillRect(px, py, tile, tile);
        g2.setColor(new Color(68, 79, 98));
        g2.fillRect(px + 2, py + 2, tile - 4, Math.max(4, tile / 5));
        g2.setColor(new Color(28, 33, 43));
        g2.drawRect(px, py, tile - 1, tile - 1);
    }

    private void dibujarBloqueDestructible(Graphics2D g2, int px, int py, int tile) {
        g2.setColor(new Color(128, 86, 49));
        g2.fillRoundRect(px + 2, py + 2, tile - 4, tile - 4, 6, 6);
        g2.setColor(new Color(168, 118, 72));
        g2.drawRoundRect(px + 3, py + 3, tile - 6, tile - 6, 5, 5);
        // Grietas visuales indicando que es destructible
        g2.setColor(new Color(74, 48, 26));
        g2.drawLine(px + 5, py + tile / 2, px + tile - 5, py + tile / 2);
        g2.drawLine(px + tile / 2, py + 4, px + tile / 2 - 3, py + tile / 2);
        g2.drawLine(px + tile / 3, py + tile / 2, px + tile / 2 + 4, py + tile - 5);
    }

    private void dibujarTrampaMuro(Graphics2D g2, int px, int py, int tile, double pulso) {
        int alpha = (int) (170 + 60 * pulso);
        g2.setColor(new Color(147, 51, 234, alpha));
        g2.fillRoundRect(px + 3, py + 3, tile - 6, tile - 6, 8, 8);
        g2.setColor(new Color(233, 213, 255));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(px + 3, py + 3, tile - 6, tile - 6, 8, 8);
        g2.drawLine(px + 8, py + 8, px + tile - 8, py + tile - 8);
        g2.drawLine(px + tile - 8, py + 8, px + 8, py + tile - 8);
        g2.setStroke(new BasicStroke(1f));
    }

    private void dibujarNucleoEnergia(Graphics2D g2, int px, int py, int tile, double pulso) {
        float cx = px + tile / 2f;
        float cy = py + tile / 2f;
        float radio = (float) (tile * (1.2 + 0.25 * pulso));
        RadialGradientPaint aura = new RadialGradientPaint(
                cx, cy, radio,
                new float[]{0f, 0.5f, 1f},
                new Color[]{
                    new Color(255, 215, 64, 190),
                    new Color(0, 229, 255, 85),
                    new Color(0, 229, 255, 0)
                }
        );
        g2.setPaint(aura);
        g2.fill(new Ellipse2D.Float(cx - radio, cy - radio, radio * 2, radio * 2));

        // Diamante central del Núcleo
        int r = (int) (tile * 0.42);
        Polygon rombo = new Polygon(
                new int[]{(int) cx, (int) cx + r, (int) cx, (int) cx - r},
                new int[]{(int) cy - r, (int) cy, (int) cy + r, (int) cy},
                4
        );
        g2.setColor(EstilosUI.ORO_NUCLEO);
        g2.fillPolygon(rombo);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2f));
        g2.drawPolygon(rombo);
        g2.setStroke(new BasicStroke(1f));

        // Barra de vida del Núcleo en Modo Supervivencia
        if ("SUPERVIVENCIA".equalsIgnoreCase(estadoActual.modoJuego)) {
            int bw = tile + 10;
            int bx = (int) cx - bw / 2;
            int by = py - 8;
            g2.setColor(new Color(0, 0, 0, 180));
            g2.fillRect(bx, by, bw, 6);
            double ratio = Math.max(0.0, Math.min(1.0, (double) estadoActual.hpNucleo / Math.max(1, estadoActual.hpNucleoMax)));
            g2.setColor(EstilosUI.ORO_NUCLEO);
            g2.fillRect(bx + 1, by + 1, (int) ((bw - 2) * ratio), 4);
        }
    }

    private void dibujarZonaEscape(Graphics2D g2, int px, int py, int tile, String etiqueta, Color color, double pulso) {
        int alpha = (int) (65 + 45 * pulso);
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        g2.fillRect(px + 2, py + 2, tile - 4, tile - 4);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(px + 3, py + 3, tile - 6, tile - 6);
        g2.setStroke(new BasicStroke(1f));

        g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, tile / 3)));
        FontMetrics fm = g2.getFontMetrics();
        int tx = px + (tile - fm.stringWidth(etiqueta)) / 2;
        int ty = py + (tile + fm.getAscent()) / 2 - 2;
        g2.setColor(Color.WHITE);
        g2.drawString(etiqueta, tx, ty);
    }

    private void dibujarCristales(Graphics2D g2, int tile, int ox, int oy, double pulso) {
        for (EstadoJuegoDTO.CristalDTO c : estadoActual.cristales) {
            int cx = ox + c.x * tile + tile / 2;
            int cy = oy + c.y * tile + tile / 2 + (int) Math.round((pulso - 0.5) * 3.0);
            int r = Math.max(6, (int) (tile * 0.25));

            // Pequeño destello
            g2.setColor(new Color(0, 229, 255, 70));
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
            int r = Math.max(8, (int) (tile * 0.30));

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
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 65));
            g2.fillOval(cx - halo, cy - halo, halo * 2, halo * 2);

            g2.setColor(color);
            g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            g2.setColor(Color.WHITE);
            g2.drawOval(cx - r, cy - r, r * 2, r * 2);

            g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, tile / 3)));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Color.BLACK);
            g2.drawString(icono, cx - fm.stringWidth(icono) / 2, cy + fm.getAscent() / 2 - 2);
        }
    }

    private void dibujarProyectiles(Graphics2D g2, int tile, int ox, int oy) {
        for (EstadoJuegoDTO.ProyectilDTO p : estadoActual.proyectiles) {
            int cx = (int) Math.round(ox + (p.x + 0.5) * tile);
            int cy = (int) Math.round(oy + (p.y + 0.5) * tile);

            if (p.perforante) {
                g2.setColor(new Color(0, 229, 255, 110));
                g2.fillOval(cx - 10, cy - 10, 20, 20);
                g2.setColor(Color.WHITE);
                g2.fillOval(cx - 5, cy - 5, 10, 10);
            } else {
                g2.setColor(new Color(251, 146, 60));
                g2.fillOval(cx - 5, cy - 5, 10, 10);
                g2.setColor(Color.YELLOW);
                g2.fillOval(cx - 2, cy - 2, 4, 4);
            }
        }
    }

    private void dibujarGuardias(Graphics2D g2, int tile, int ox, int oy, double pulso) {
        for (EstadoJuegoDTO.GuardiaDTO guardia : estadoActual.guardias) {
            int cx = (int) Math.round(ox + (guardia.x + 0.5) * tile);
            int cy = (int) Math.round(oy + (guardia.y + 0.5) * tile);
            int r = Math.max(10, (int) (tile * 0.36));
            boolean persiguiendo = "PERSECUCION".equalsIgnoreCase(guardia.estado);

            // Aura de alerta
            Color auraColor = persiguiendo
                    ? new Color(239, 68, 68, (int) (90 + 70 * pulso))
                    : new Color(239, 68, 68, 40);
            int radioAura = persiguiendo ? (int) (tile * 0.9) : (int) (tile * 0.6);
            g2.setColor(auraColor);
            g2.fillOval(cx - radioAura, cy - radioAura, radioAura * 2, radioAura * 2);

            // Cuerpo del Guardia IA
            g2.setColor(persiguiendo ? new Color(220, 38, 38) : new Color(153, 27, 27));
            g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            g2.setColor(new Color(254, 202, 202));
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(cx - r, cy - r, r * 2, r * 2);
            g2.setStroke(new BasicStroke(1f));

            // Visor direccional
            int vx = cx + deltaX(guardia.direccion) * (r / 2);
            int vy = cy + deltaY(guardia.direccion) * (r / 2);
            g2.setColor(Color.YELLOW);
            g2.fillOval(vx - 3, vy - 3, 6, 6);

            // Icono de alerta '!' si persigue
            if (persiguiendo) {
                g2.setColor(EstilosUI.ORO_NUCLEO);
                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                g2.drawString("!", cx - 3, cy - r - 5);
            }
        }
    }

    private void dibujarResplandoresJugadores(Graphics2D g2, int tile, int ox, int oy, double pulso) {
        for (EstadoJuegoDTO.JugadorDTO j : estadoActual.jugadores) {
            if (!j.vivo || j.camuflajeActivo || j.nivelResplandor <= 0.0) {
                continue;
            }
            float cx = (float) (ox + (j.x + 0.5) * tile);
            float cy = (float) (oy + (j.y + 0.5) * tile);
            float radio = (float) (tile * (0.8 + j.nivelResplandor * 0.25 + 0.15 * pulso));
            int intensidad = Math.min(200, (int) (75 + j.nivelResplandor * 18));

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

    private void dibujarJugadores(Graphics2D g2, int tile, int ox, int oy) {
        for (EstadoJuegoDTO.JugadorDTO j : estadoActual.jugadores) {
            boolean esMio = (j.id == miJugadorId);
            // Un rival camuflado es completamente invisible para los demás jugadores
            if (!esMio && j.camuflajeActivo) {
                continue;
            }

            int cx = (int) Math.round(ox + (j.x + 0.5) * tile);
            int cy = (int) Math.round(oy + (j.y + 0.5) * tile);
            int r = Math.max(10, (int) (tile * 0.36));

            Composite compAnterior = g2.getComposite();
            if (!j.vivo) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.30f));
            } else if (j.camuflajeActivo && esMio) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.42f));
            }

            Color colorBase = EstilosUI.parsearColorHex(j.colorHex, EstilosUI.AZUL_TIRADOR);

            // Escudo temporal del Tanque
            if (j.vivo && j.escudoActivo) {
                g2.setColor(new Color(0, 229, 255, 80));
                g2.fillOval(cx - r - 6, cy - r - 6, (r + 6) * 2, (r + 6) * 2);
                g2.setColor(EstilosUI.CIAN_CRISTAL);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(cx - r - 6, cy - r - 6, (r + 6) * 2, (r + 6) * 2);
                g2.setStroke(new BasicStroke(1f));
            }

            // Silueta diferenciada por clase de héroe
            g2.setColor(colorBase);
            if ("TANQUE".equalsIgnoreCase(j.tipoHeroe)) {
                g2.fillRoundRect(cx - r, cy - r, r * 2, r * 2, 8, 8);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(esMio ? 2.5f : 1.5f));
                g2.drawRoundRect(cx - r, cy - r, r * 2, r * 2, 8, 8);
            } else if ("SABOTEADOR".equalsIgnoreCase(j.tipoHeroe)) {
                Polygon rombo = new Polygon(
                        new int[]{cx, cx + r, cx, cx - r},
                        new int[]{cy - r, cy, cy + r, cy},
                        4
                );
                g2.fillPolygon(rombo);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(esMio ? 2.5f : 1.5f));
                g2.drawPolygon(rombo);
            } else {
                // Tirador
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(esMio ? 2.5f : 1.5f));
                g2.drawOval(cx - r, cy - r, r * 2, r * 2);
            }
            g2.setStroke(new BasicStroke(1f));

            // Indicador de dirección / arma
            int dx = deltaX(j.direccion);
            int dy = deltaY(j.direccion);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(3f));
            g2.drawLine(cx, cy, cx + dx * (r + 4), cy + dy * (r + 4));
            g2.setStroke(new BasicStroke(1f));

            g2.setComposite(compAnterior);
        }
    }

    private void dibujarNieblaDeGuerra(Graphics2D g2, int cols, int filas, int tile, int ox, int oy) {
        EstadoJuegoDTO.JugadorDTO mio = buscarJugador(miJugadorId);
        if (mio == null || !estadoActual.enCurso) {
            return;
        }

        int anchoMapa = cols * tile;
        int altoMapa = filas * tile;
        Area niebla = new Area(new Rectangle2D.Double(ox, oy, anchoMapa, altoMapa));

        // 1. Radio de visión del jugador local
        double vision = tile * 5.8;
        double mx = ox + (mio.x + 0.5) * tile;
        double my = oy + (mio.y + 0.5) * tile;
        niebla.subtract(new Area(new Ellipse2D.Double(mx - vision, my - vision, vision * 2, vision * 2)));

        // 2. El Núcleo de Energía siempre ilumina el centro
        double nx = ox + (cols / 2.0) * tile;
        double ny = oy + (filas / 2.0) * tile;
        double radioNucleo = tile * 2.6;
        niebla.subtract(new Area(new Ellipse2D.Double(nx - radioNucleo, ny - radioNucleo, radioNucleo * 2, radioNucleo * 2)));

        // 3. Los jugadores que cargan cristales delatan su posición exacta a través de la niebla
        for (EstadoJuegoDTO.JugadorDTO j : estadoActual.jugadores) {
            if (j.vivo && !j.camuflajeActivo && j.nivelResplandor > 0.0) {
                double rx = ox + (j.x + 0.5) * tile;
                double ry = oy + (j.y + 0.5) * tile;
                double radioBrillo = tile * (1.4 + j.nivelResplandor * 0.35);
                niebla.subtract(new Area(new Ellipse2D.Double(rx - radioBrillo, ry - radioBrillo, radioBrillo * 2, radioBrillo * 2)));
            }
        }

        g2.setColor(new Color(6, 9, 15, 115));
        g2.fill(niebla);
    }

    private void dibujarEtiquetasSobreNiebla(Graphics2D g2, int tile, int ox, int oy) {
        EstadoJuegoDTO.JugadorDTO mio = buscarJugador(miJugadorId);
        for (EstadoJuegoDTO.JugadorDTO j : estadoActual.jugadores) {
            boolean esMio = (j.id == miJugadorId);
            if (!esMio && j.camuflajeActivo) {
                continue;
            }
            // Si es rival sin resplandor y está lejos en la niebla, ocultar barra
            if (!esMio && j.nivelResplandor <= 0.0 && mio != null && estadoActual.enCurso) {
                double dist = Math.hypot(j.x - mio.x, j.y - mio.y);
                if (dist > 6.0) {
                    continue;
                }
            }

            int cx = (int) Math.round(ox + (j.x + 0.5) * tile);
            int cy = (int) Math.round(oy + (j.y + 0.5) * tile);
            int r = Math.max(10, (int) (tile * 0.36));

            // Barra de HP sobre el avatar
            int bw = Math.max(34, tile);
            int bx = cx - bw / 2;
            int by = cy - r - 11;
            g2.setColor(new Color(0, 0, 0, 190));
            g2.fillRect(bx, by, bw, 6);
            double ratio = Math.max(0.0, Math.min(1.0, (double) j.hp / Math.max(1, j.hpMax)));
            g2.setColor(ratio > 0.35 ? EstilosUI.VERDE_SALUD : EstilosUI.ROJO_ALERTA);
            g2.fillRect(bx + 1, by + 1, (int) ((bw - 2) * ratio), 4);

            // Etiqueta de nombre + cristales cargados o respawn
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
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
            dibujarBannerSuperior(g2, banner, new Color(220, 38, 38, 220), Color.WHITE);
        } else if (!estadoActual.enCurso && !estadoActual.terminado) {
            String banner = "SALA DE ESPERA (" + estadoActual.jugadores.size()
                    + "/3 jugadores) — Presiona F2 o 'Iniciar Partida' para comenzar";
            dibujarBannerSuperior(g2, banner, new Color(15, 23, 42, 225), EstilosUI.ORO_NUCLEO);
        } else if (estadoActual.terminado) {
            g2.setColor(new Color(0, 0, 0, 165));
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setFont(new Font("SansSerif", Font.BOLD, 28));
            String titulo = (estadoActual.ganadorId >= 0) ? "¡PARTIDA FINALIZADA!" : "¡DERROTA!";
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
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(texto) + 36;
        int h = 34;
        int x = (getWidth() - w) / 2;
        int y = 12;

        g2.setColor(fondo);
        g2.fillRoundRect(x, y, w, h, 14, 14);
        g2.setColor(textoColor);
        g2.drawRoundRect(x, y, w, h, 14, 14);
        g2.drawString(texto, x + 18, y + 22);
    }

    private void dibujarMensajeCentrado(Graphics2D g2, String msg, Color color) {
        g2.setFont(EstilosUI.FUENTE_SUBTITULO);
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(color);
        g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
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
