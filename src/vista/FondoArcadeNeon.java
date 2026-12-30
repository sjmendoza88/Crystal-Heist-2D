package vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Polygon;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Panel base estilo Arcade Neón Retro: cielo azul royal en degradado,
 * nubes pixel-art en movimiento y estrellas parpadeantes cian/cálidas.
 * También provee tarjetas con marco neón cian y el Logo UCAB estilo Neón TRON.
 */
public class FondoArcadeNeon extends JPanel {

    public static final Color CORAL_ARCADE = new Color(255, 111, 97);
    public static final Color CIAN_NEON = new Color(0, 240, 255);
    public static final Color AZUL_TARJETA = new Color(7, 31, 110, 215);
    public static final Color AZUL_CAMPO = new Color(4, 16, 56);

    private static final int[][] NUBES = {
        {60, 44, 130}, {360, 24, 165}, {760, 50, 145},
        {95, 220, 120}, {840, 195, 140}, {130, 460, 175}, {680, 490, 160}
    };

    private int tick = 0;

    public FondoArcadeNeon(LayoutManager layout) {
        super(layout);
        setOpaque(true);
        setBackground(new Color(4, 18, 74));
        new Timer(70, e -> {
            if (isShowing()) {
                tick++;
                repaint();
            }
        }).start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        int w = getWidth();
        int h = getHeight();

        // Degradado azul royal Arcade
        GradientPaint gp = new GradientPaint(0, 0, new Color(4, 18, 74), 0, h, new Color(8, 36, 130));
        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);

        // Nubes pixel-art cobalto desplazándose suavemente
        g2.setColor(new Color(30, 86, 217, 115));
        for (int i = 0; i < NUBES.length; i++) {
            int baseX = NUBES[i][0];
            int y = (int) ((NUBES[i][1] / 600.0) * h);
            int nw = NUBES[i][2];
            double vel = (i % 2 == 0) ? 0.6 : 0.35;
            int cx = (int) (((baseX + tick * vel) % (w + 220)) - 110);
            g2.fillRect(cx, y + 14, nw, 14);
            g2.fillRect(cx + 18, y + 4, nw - 36, 12);
            g2.fillRect(cx + 38, y - 6, nw - 76, 12);
        }

        // Estrellas pixeladas brillantes
        for (int i = 0; i < 46; i++) {
            int sx = (i * 151 + 37) % Math.max(1, w);
            int sy = (i * 97 + 23) % Math.max(1, h);
            int alpha = (int) (110 + 135 * (0.5 + 0.5 * Math.sin(tick * 0.12 + i)));
            boolean esCian = (i % 3 != 0);
            g2.setColor(esCian ? new Color(0, 240, 255, alpha) : new Color(255, 180, 140, alpha));
            int sz = (i % 5 == 0) ? 4 : 2;
            g2.fillRect(sx, sy, sz, sz);
            if (i % 7 == 0) {
                g2.fillRect(sx - 4, sy + 1, 12, 2);
                g2.fillRect(sx + 1, sy - 4, 2, 12);
            }
        }

        g2.dispose();
    }

    /**
     * Crea una tarjeta azul neón translúcida con borde brillante cian y esquinas pixeladas.
     */
    public static JPanel crearTarjetaNeon(LayoutManager layout, int paddingV, int paddingH) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                // Glow exterior cian
                g2.setColor(new Color(0, 240, 255, 45));
                g2.fillRoundRect(2, 2, w - 4, h - 4, 14, 14);

                // Relleno azul profundo
                g2.setColor(AZUL_TARJETA);
                g2.fillRoundRect(4, 4, w - 8, h - 8, 12, 12);

                // Borde principal cian eléctrico
                g2.setColor(CIAN_NEON);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawRoundRect(4, 4, w - 9, h - 9, 12, 12);

                // Esquinas pixeladas blancas estilo arcade
                g2.setColor(Color.WHITE);
                g2.fillRect(4, 4, 5, 5);
                g2.fillRect(w - 9, 4, 5, 5);
                g2.fillRect(4, h - 9, 5, 5);
                g2.fillRect(w - 9, h - 9, 5, 5);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(paddingV + 6, paddingH + 6, paddingV + 6, paddingH + 6));
        return panel;
    }

    /**
     * Logo UCAB adaptado a la estética Neón Arcade / TRON sin recuadro de fondo:
     * los 3 prismas verticales (Amarillo, Azul Cian, Verde Esmeralda) + letras UCAB.
     */
    public static class PanelLogoUCABNeon extends JPanel {

        public PanelLogoUCABNeon() {
            setOpaque(false);
            setPreferredSize(new Dimension(92, 92));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int cx1 = 18;
            int cx2 = 46;
            int cx3 = 74;

            dibujarPrismaUCAB(g2, cx1, new Color(255, 200, 44), new Color(255, 243, 191));
            dibujarPrismaUCAB(g2, cx2, new Color(0, 204, 255), new Color(224, 247, 255));
            dibujarPrismaUCAB(g2, cx3, new Color(16, 209, 120), new Color(209, 250, 229));

            g2.setFont(new Font("Monospaced", Font.BOLD, 18));
            FontMetrics fm = g2.getFontMetrics();
            String txt = "UCAB";
            int tx = (getWidth() - fm.stringWidth(txt)) / 2;
            int ty = getHeight() - 5;

            g2.setColor(new Color(0, 240, 255, 130));
            g2.drawString(txt, tx + 1, ty + 1);
            g2.setColor(Color.WHITE);
            g2.drawString(txt, tx, ty);

            g2.dispose();
        }

        private void dibujarPrismaUCAB(Graphics2D g2, int cx, Color relleno, Color brilloBorde) {
            // Resplandor neón suave detrás del prisma (sin recuadro)
            g2.setColor(new Color(relleno.getRed(), relleno.getGreen(), relleno.getBlue(), 65));
            g2.fillOval(cx - 14, 14, 28, 48);

            // Tallos superior e inferior
            g2.setColor(relleno);
            g2.fillRect(cx - 2, 2, 4, 11);
            g2.fillRect(cx - 2, 60, 4, 10);

            // Hexágono vertical alargado característico de la UCAB
            Polygon hex = new Polygon(
                    new int[]{cx, cx + 10, cx + 10, cx, cx - 10, cx - 10},
                    new int[]{10, 22, 50, 62, 50, 22},
                    6
            );
            g2.setColor(relleno);
            g2.fillPolygon(hex);
            g2.setColor(brilloBorde);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawPolygon(hex);
            g2.setStroke(new BasicStroke(1f));
        }
    }
}
