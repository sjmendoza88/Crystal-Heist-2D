package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import modelo.mapa.TipoEscenario;
import red.protocolo.EstadoJuegoDTO;

/**
 * Barra superior dinámica estilo TRON ubicada encima del tablero 2D.
 * Permite ver al instante cuántos puntos llevas, cuántos cristales cargas en mochila,
 * el progreso visual por slots y cuántos cristales faltan para ganar.
 */
public class PanelBarraSuperiorHUD extends JPanel {

    private final JLabel lblEscenario;
    private final JLabel lblFaltantes;
    private final JLabel lblProgresoTxt;
    private final JPanel panelSlots;
    private final JProgressBar barraCoop;
    private final JLabel lblPuntos;
    private final JLabel lblMochila;

    private final JPanel[] slotsCristales;

    public PanelBarraSuperiorHUD() {
        setLayout(new BorderLayout(16, 0));
        setBackground(new Color(7, 13, 24));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0, 229, 255, 95)),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        setPreferredSize(new Dimension(1160, 66));

        // Izquierda: Escenario + Aviso grande de cuántos faltan
        JPanel izq = new JPanel(new GridLayout(2, 1, 0, 2));
        izq.setOpaque(false);

        lblEscenario = new JLabel("ESTACIÓN CRIOGÉNICA • FÁCIL • EXTRACCIÓN");
        lblEscenario.setFont(new Font("Monospaced", Font.BOLD, 11));
        lblEscenario.setForeground(EstilosUI.CIAN_CRISTAL);

        lblFaltantes = new JLabel("TE FALTAN 10 CRISTALES PARA GANAR");
        lblFaltantes.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblFaltantes.setForeground(EstilosUI.TEXTO_PRINCIPAL);

        izq.add(lblEscenario);
        izq.add(lblFaltantes);

        // Centro: 10 slots visuales compactos y centrados (no se estiran en monitores anchos)
        JPanel centroWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        centroWrapper.setOpaque(false);

        JPanel centro = new JPanel(new BorderLayout(0, 5));
        centro.setOpaque(false);
        centro.setPreferredSize(new Dimension(340, 44));

        lblProgresoTxt = new JLabel("PROGRESO DE EXTRACCIÓN: 0 / 10 ♦ (0%)", SwingConstants.CENTER);
        lblProgresoTxt.setFont(new Font("Monospaced", Font.BOLD, 11));
        lblProgresoTxt.setForeground(EstilosUI.ORO_NUCLEO);

        panelSlots = new JPanel(new GridLayout(1, 10, 5, 0));
        panelSlots.setOpaque(false);
        slotsCristales = new JPanel[10];
        for (int i = 0; i < 10; i++) {
            JPanel slot = new JPanel();
            slot.setBackground(new Color(22, 33, 52));
            slot.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85), 1));
            slot.setPreferredSize(new Dimension(28, 16));
            slotsCristales[i] = slot;
            panelSlots.add(slot);
        }

        barraCoop = new JProgressBar(0, 25);
        barraCoop.setStringPainted(true);
        barraCoop.setForeground(EstilosUI.CIAN_CRISTAL);
        barraCoop.setBackground(new Color(22, 33, 52));
        barraCoop.setVisible(false);

        JPanel contenedorProgreso = new JPanel(new BorderLayout());
        contenedorProgreso.setOpaque(false);
        contenedorProgreso.add(panelSlots, BorderLayout.CENTER);
        contenedorProgreso.add(barraCoop, BorderLayout.SOUTH);

        centro.add(lblProgresoTxt, BorderLayout.NORTH);
        centro.add(contenedorProgreso, BorderLayout.CENTER);
        centroWrapper.add(centro);

        // Derecha: Puntuación total + Mochila
        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        der.setOpaque(false);

        JPanel boxPuntos = new JPanel(new GridLayout(2, 1));
        boxPuntos.setOpaque(false);
        JLabel titPts = new JLabel("PUNTUACIÓN", SwingConstants.RIGHT);
        titPts.setFont(new Font("Monospaced", Font.BOLD, 10));
        titPts.setForeground(EstilosUI.TEXTO_SECUNDARIO);
        lblPuntos = new JLabel("0 PTS", SwingConstants.RIGHT);
        lblPuntos.setFont(new Font("Monospaced", Font.BOLD, 20));
        lblPuntos.setForeground(EstilosUI.ORO_NUCLEO);
        boxPuntos.add(titPts);
        boxPuntos.add(lblPuntos);

        JPanel boxMochila = new JPanel(new GridLayout(2, 1));
        boxMochila.setBackground(new Color(0, 229, 255, 25));
        boxMochila.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 229, 255, 130), 1),
                BorderFactory.createEmptyBorder(3, 12, 3, 12)
        ));
        JLabel titMoch = new JLabel("MOCHILA", SwingConstants.CENTER);
        titMoch.setFont(new Font("Monospaced", Font.BOLD, 10));
        titMoch.setForeground(EstilosUI.CIAN_CRISTAL);
        lblMochila = new JLabel("♦ 0", SwingConstants.CENTER);
        lblMochila.setFont(new Font("Monospaced", Font.BOLD, 17));
        lblMochila.setForeground(Color.WHITE);
        boxMochila.add(titMoch);
        boxMochila.add(lblMochila);

        der.add(boxPuntos);
        der.add(boxMochila);

        add(izq, BorderLayout.WEST);
        add(centroWrapper, BorderLayout.CENTER);
        add(der, BorderLayout.EAST);
    }

    public void actualizarEstado(EstadoJuegoDTO estado, int miJugadorId) {
        if (estado == null) {
            return;
        }
        TipoEscenario esc = TipoEscenario.desdeTexto(estado.escenario);
        boolean esCoop = "SUPERVIVENCIA".equalsIgnoreCase(estado.modoJuego);
        lblEscenario.setText(esc.getNombreMostrar().toUpperCase() + " • "
                + esc.getEtiquetaDificultad() + " • " + (esCoop ? "COOPERATIVO" : "EXTRACCIÓN"));

        EstadoJuegoDTO.JugadorDTO mio = null;
        for (EstadoJuegoDTO.JugadorDTO j : estado.jugadores) {
            if (j.id == miJugadorId) {
                mio = j;
                break;
            }
        }

        int objetivo = Math.max(1, estado.cristalesObjetivo);
        int depositados = esCoop
                ? estado.cristalesTotalesEquipo
                : (mio != null ? mio.cristalesDepositados : 0);
        int faltan = Math.max(0, objetivo - depositados);
        int pct = Math.min(100, (int) Math.round((depositados * 100.0) / objetivo));

        if (estado.terminado) {
            lblFaltantes.setText(estado.ganadorId >= 0 ? "¡MISIÓN COMPLETADA!" : "¡MISIÓN FALLIDA!");
            lblFaltantes.setForeground(estado.ganadorId >= 0 ? EstilosUI.ORO_NUCLEO : EstilosUI.ROJO_ALERTA);
        } else if (estado.enCuentaRegresiva) {
            lblFaltantes.setText(String.format(Locale.US, "¡EXTRACCIÓN P%d EN %.1fs!",
                    estado.idLiderCuentaRegresiva, estado.tiempoCuentaRegresiva));
            lblFaltantes.setForeground(EstilosUI.ROJO_ALERTA);
        } else if (faltan == 0) {
            lblFaltantes.setText("¡META ALCANZADA! RESISTE LA EXTRACCIÓN");
            lblFaltantes.setForeground(EstilosUI.VERDE_SALUD);
        } else {
            lblFaltantes.setText("TE FALTAN " + faltan + (faltan == 1 ? " CRISTAL" : " CRISTALES") + " PARA GANAR");
            lblFaltantes.setForeground(EstilosUI.TEXTO_PRINCIPAL);
        }

        lblProgresoTxt.setText("PROGRESO: " + depositados + " / " + objetivo + " ♦ (" + pct + "%)");

        if (esCoop) {
            panelSlots.setVisible(false);
            barraCoop.setVisible(true);
            barraCoop.setMaximum(objetivo);
            barraCoop.setValue(Math.min(objetivo, depositados));
            barraCoop.setString("EQUIPO: " + depositados + " / " + objetivo + " ♦");
        } else {
            panelSlots.setVisible(true);
            barraCoop.setVisible(false);
            for (int i = 0; i < slotsCristales.length; i++) {
                if (i < depositados) {
                    slotsCristales[i].setBackground(EstilosUI.CIAN_CRISTAL);
                    slotsCristales[i].setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
                } else {
                    slotsCristales[i].setBackground(new Color(22, 33, 52));
                    slotsCristales[i].setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85), 1));
                }
            }
        }

        if (mio != null) {
            lblPuntos.setText(String.format(Locale.US, "%,d PTS", mio.puntos));
            lblMochila.setText("♦ " + mio.cristalesInventario);
        }
    }
}
