package vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.plaf.basic.BasicComboBoxUI;

/**
 * Componentes y fondo estilo Arcade Neón Moderno:
 * - Cielo azul royal estrellado con nubes pixel-art.
 * - Tarjetas redondeadas con halo neón cian multicapa fieles a la maqueta aprobada.
 * - Campos de texto y combos redondeados con tipografía limpia Sans-Serif.
 * - Botones redondeados brillantes y Logo UCAB Neón sin recuadro de fondo.
 */
public class FondoArcadeNeon extends JPanel {

    public static final Color CORAL_ARCADE = new Color(255, 111, 97);
    public static final Color CIAN_NEON = new Color(0, 240, 255);
    public static final Color AZUL_TARJETA = new Color(7, 32, 114, 224);
    public static final Color AZUL_TARJETA_INTERNA = new Color(4, 17, 60, 226);
    public static final Color AZUL_CAMPO = new Color(4, 18, 59);
    public static final Color TEXTO_SUAVE = new Color(186, 230, 253);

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
        GradientPaint gp = new GradientPaint(0, 0, new Color(4, 18, 74), 0, h, new Color(9, 36, 130));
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

        // Estrellas pixeladas brillantes (cian y cálidas)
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
     * Tarjeta redondeada con halo luminoso neón cian multicapa.
     */
    public static JPanel crearTarjetaNeon(LayoutManager layout, int paddingV, int paddingH) {
        return crearTarjetaRedondeada(layout, paddingV, paddingH, AZUL_TARJETA, CIAN_NEON, true);
    }

    /**
     * Tarjeta interna redondeada (más oscura, borde limpio) para sub-bloques e instrucciones.
     */
    public static JPanel crearTarjetaInterna(LayoutManager layout, int paddingV, int paddingH, Color colorBorde) {
        return crearTarjetaRedondeada(layout, paddingV, paddingH, AZUL_TARJETA_INTERNA, colorBorde, false);
    }

    private static JPanel crearTarjetaRedondeada(LayoutManager layout, int paddingV, int paddingH,
                                                 Color relleno, Color borde, boolean glowIntenso) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int pad = glowIntenso ? 7 : 2;
                int arc = glowIntenso ? 24 : 18;

                if (glowIntenso) {
                    g2.setColor(new Color(borde.getRed(), borde.getGreen(), borde.getBlue(), 22));
                    g2.setStroke(new BasicStroke(8f));
                    g2.drawRoundRect(pad, pad, w - pad * 2 - 1, h - pad * 2 - 1, arc, arc);

                    g2.setColor(new Color(borde.getRed(), borde.getGreen(), borde.getBlue(), 46));
                    g2.setStroke(new BasicStroke(4.5f));
                    g2.drawRoundRect(pad, pad, w - pad * 2 - 1, h - pad * 2 - 1, arc, arc);
                }

                g2.setColor(relleno);
                g2.fillRoundRect(pad, pad, w - pad * 2, h - pad * 2, arc, arc);

                g2.setColor(new Color(0, 180, 255, glowIntenso ? 28 : 14));
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(pad + 2, pad + 2, w - pad * 2 - 5, h - pad * 2 - 5, arc - 2, arc - 2);

                g2.setColor(borde);
                g2.setStroke(new BasicStroke(glowIntenso ? 2.0f : 1.4f));
                g2.drawRoundRect(pad, pad, w - pad * 2 - 1, h - pad * 2 - 1, arc, arc);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        int extra = glowIntenso ? 10 : 4;
        panel.setBorder(BorderFactory.createEmptyBorder(paddingV + extra, paddingH + extra, paddingV + extra, paddingH + extra));
        return panel;
    }

    /**
     * Campo de texto limpio, redondeado y moderno (tipografía Sans-Serif sin aspecto antiguo).
     */
    public static JTextField crearCampoTextoRedondeado(String valorInicial) {
        JTextField campo = new JTextField(valorInicial) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(AZUL_CAMPO);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 14, 14);
                g2.setColor(isFocusOwner() ? CIAN_NEON : new Color(0, 240, 255, 110));
                g2.setStroke(new BasicStroke(isFocusOwner() ? 1.8f : 1.2f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        campo.setOpaque(false);
        campo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        campo.setForeground(Color.WHITE);
        campo.setCaretColor(CIAN_NEON);
        campo.setBorder(BorderFactory.createEmptyBorder(9, 13, 9, 13));
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.repaint();
            }
        });
        return campo;
    }

    /**
     * Botón redondeado con resplandor exterior y tipografía limpia.
     */
    public static JButton crearBotonArcade(String texto, Color fondo, Color textoColor, Font fuente) {
        return crearBotonArcade(texto, fondo, textoColor, fuente, null);
    }

    /**
     * Botón redondeado con opción de borde exterior personalizado (ideal para botones secundarios).
     */
    public static JButton crearBotonArcade(String texto, Color fondo, Color textoColor, Font fuente, Color bordeOpcional) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                Color fill = getModel().isRollover() ? fondo.brighter() : fondo;
                if (bordeOpcional == null) {
                    g2.setColor(new Color(fill.getRed(), fill.getGreen(), fill.getBlue(), 70));
                    g2.fillRoundRect(1, 1, w - 2, h - 2, 18, 18);
                }

                g2.setColor(fill);
                g2.fillRoundRect(3, 3, w - 6, h - 6, 14, 14);

                g2.setColor(bordeOpcional != null ? bordeOpcional : new Color(255, 255, 255, 190));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(3, 3, w - 7, h - 7, 14, 14);

                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(getForeground());
                int tx = (w - fm.stringWidth(getText())) / 2;
                int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        btn.setFont(fuente);
        btn.setForeground(textoColor);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(11, 24, 11, 24));
        return btn;
    }

    /**
     * Estiliza un JComboBox con estética oscura redondeada y fuente Sans-Serif moderna.
     */
    public static void estilizarComboArcade(JComboBox<String> combo) {
        combo.setBackground(AZUL_CAMPO);
        combo.setForeground(Color.WHITE);
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setFocusable(false);
        combo.setOpaque(false);
        combo.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 6));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(new Font("SansSerif", Font.PLAIN, 13));
                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                if (isSelected) {
                    setBackground(new Color(0, 180, 230));
                    setForeground(new Color(4, 16, 56));
                } else {
                    setBackground(AZUL_CAMPO);
                    setForeground(Color.WHITE);
                }
                return this;
            }
        });
        combo.setUI(new BasicComboBoxUI() {
            @Override
            public void paint(Graphics g, javax.swing.JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth();
                int h = c.getHeight();
                g2.setColor(AZUL_CAMPO);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 14, 14);
                g2.setColor(new Color(0, 240, 255, 110));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);
                g2.dispose();
                super.paint(g, c);
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                // Fondo ya pintado con bordes redondeados en paint()
            }

            @Override
            protected Insets getInsets() {
                return new Insets(3, 6, 3, 6);
            }

            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.setColor(CIAN_NEON);
                        g2.fillPolygon(
                                new int[]{cx - 4, cx + 4, cx},
                                new int[]{cy - 2, cy - 2, cy + 3},
                                3
                        );
                        g2.dispose();
                    }
                };
                arrow.setPreferredSize(new Dimension(24, 24));
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setFocusPainted(false);
                arrow.setContentAreaFilled(false);
                arrow.setOpaque(false);
                return arrow;
            }
        });
    }

    /**
     * Logo UCAB adaptado a la estética Neón Arcade / TRON sin recuadro de fondo:
     * los 3 prismas verticales (Amarillo, Azul Cian, Verde Esmeralda) + letras UCAB.
     */
    public static class PanelLogoUCABNeon extends JPanel {

        public PanelLogoUCABNeon() {
            setOpaque(false);
            setPreferredSize(new Dimension(80, 88));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            dibujarPrismaUCAB(g2, 16, new Color(255, 200, 44), new Color(255, 243, 191));
            dibujarPrismaUCAB(g2, 40, new Color(0, 204, 255), new Color(224, 247, 255));
            dibujarPrismaUCAB(g2, 64, new Color(16, 209, 120), new Color(209, 250, 229));

            g2.setFont(new Font("SansSerif", Font.BOLD, 17));
            FontMetrics fm = g2.getFontMetrics();
            String txt = "UCAB";
            int tx = (getWidth() - fm.stringWidth(txt)) / 2;
            int ty = getHeight() - 4;

            g2.setColor(new Color(0, 240, 255, 115));
            g2.drawString(txt, tx + 1, ty + 1);
            g2.setColor(Color.WHITE);
            g2.drawString(txt, tx, ty);

            g2.dispose();
        }

        private void dibujarPrismaUCAB(Graphics2D g2, int cx, Color relleno, Color brilloBorde) {
            g2.setColor(new Color(relleno.getRed(), relleno.getGreen(), relleno.getBlue(), 60));
            g2.fillOval(cx - 12, 12, 24, 44);

            g2.setColor(relleno);
            g2.fillRect(cx - 2, 2, 4, 10);
            g2.fillRect(cx - 2, 56, 4, 10);

            Polygon hex = new Polygon(
                    new int[]{cx, cx + 9, cx + 9, cx, cx - 9, cx - 9},
                    new int[]{10, 21, 47, 58, 47, 21},
                    6
            );
            g2.setColor(relleno);
            g2.fillPolygon(hex);
            g2.setColor(brilloBorde);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawPolygon(hex);
            g2.setStroke(new BasicStroke(1f));
        }
    }
}
