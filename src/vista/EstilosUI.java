package vista;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.border.Border;

/**
 * Paleta centralizada, fuentes y componentes estilizados de Crystal Heist 2D.
 * Centralizar estilos aquí facilita la personalización visual y de diálogos al final.
 */
public final class EstilosUI {

    public static final Color FONDO_OSCURO = new Color(13, 17, 23);
    public static final Color PANEL_SUPERFICIE = new Color(22, 27, 34);
    public static final Color PANEL_BORDE = new Color(48, 54, 61);
    public static final Color TEXTO_PRINCIPAL = new Color(240, 246, 252);
    public static final Color TEXTO_SECUNDARIO = new Color(139, 148, 158);

    public static final Color CIAN_CRISTAL = new Color(0, 229, 255);
    public static final Color ORO_NUCLEO = new Color(255, 193, 7);
    public static final Color ROJO_ALERTA = new Color(239, 68, 68);
    public static final Color VERDE_SALUD = new Color(16, 185, 129);
    public static final Color MORADO_SABOTEADOR = new Color(168, 85, 247);
    public static final Color AZUL_TIRADOR = new Color(59, 130, 246);

    public static final Font FUENTE_TITULO = new Font("SansSerif", Font.BOLD, 30);
    public static final Font FUENTE_SUBTITULO = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FUENTE_NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FUENTE_NEGRITA = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FUENTE_PEQUENA = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FUENTE_MONO = new Font("Monospaced", Font.BOLD, 12);

    private EstilosUI() {
    }

    public static JButton crearBoton(String texto, Color fondo, Color textoColor) {
        JButton boton = new JButton(texto);
        boton.setBackground(fondo);
        boton.setForeground(textoColor);
        boton.setFont(FUENTE_NEGRITA);
        boton.setFocusPainted(false);
        boton.setOpaque(true);
        boton.setBorderPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        return boton;
    }

    public static Border crearBordeTarjeta() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PANEL_BORDE, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        );
    }

    public static Color parsearColorHex(String hex, Color porDefecto) {
        if (hex == null || hex.trim().isEmpty()) {
            return porDefecto;
        }
        try {
            String limpio = hex.trim();
            if (!limpio.startsWith("#")) {
                limpio = "#" + limpio;
            }
            return Color.decode(limpio);
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }
}
