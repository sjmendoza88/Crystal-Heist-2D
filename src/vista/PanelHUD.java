package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import modelo.fabrica.TipoHeroe;
import red.protocolo.EstadoJuegoDTO;

/**
 * Panel lateral de Interfaz de Usuario (HUD) estilo TRON de Crystal Heist 2D.
 * Muestra estado de la partida, tarjeta detallada del héroe local,
 * clasificación ordenada en vivo con barras de progreso y bitácora de La Red.
 */
public class PanelHUD extends JPanel {

    public interface AccionesHUD {
        void onIniciarPartida();
        void onReiniciarPartida();
        void onVolverMenu();
    }

    private final JLabel lblAlerta;
    private final JLabel lblTiempoCoop;
    private final JProgressBar barraNucleo;

    private final JLabel lblMiHeroe;
    private final JProgressBar barraHp;
    private final JLabel lblCristales;
    private final JProgressBar barraCooldown;
    private final JLabel lblBuffs;

    private final JPanel panelMarcador;
    private final JTextArea txtEventos;
    private final Deque<String> ultimosEventos;

    private final JButton btnIniciar;
    private final JButton btnReiniciar;

    public PanelHUD(AccionesHUD acciones) {
        setPreferredSize(new Dimension(292, 630));
        setBackground(new Color(10, 17, 30));
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(0, 229, 255, 70)));
        setLayout(new BorderLayout(0, 8));

        this.ultimosEventos = new ArrayDeque<>();

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 12, 8, 12));

        // 1. Estado del Servidor / Cooperativo
        JPanel secModo = crearSeccion("CONTROL DE LA RED");
        lblAlerta = crearEtiqueta("Esperando jugadores...", EstilosUI.ORO_NUCLEO, true);
        lblTiempoCoop = crearEtiqueta("Meta: deposita cristales en tu Portal", EstilosUI.TEXTO_SECUNDARIO, false);
        barraNucleo = crearBarra(EstilosUI.ORO_NUCLEO);
        barraNucleo.setVisible(false);

        secModo.add(lblAlerta);
        secModo.add(lblTiempoCoop);
        secModo.add(Box.createVerticalStrut(4));
        secModo.add(barraNucleo);

        // 2. Tarjeta de Mi Héroe
        JPanel secHeroe = crearSeccion("MI PROGRAMA");
        lblMiHeroe = crearEtiqueta("Conectando...", EstilosUI.CIAN_CRISTAL, true);
        barraHp = crearBarra(EstilosUI.VERDE_SALUD);
        lblCristales = crearEtiqueta("Puntos: 0 | Mochila: 0 ♦", EstilosUI.ORO_NUCLEO, true);
        barraCooldown = crearBarra(EstilosUI.AZUL_TIRADOR);
        lblBuffs = crearEtiqueta("Bonus: Ninguno", EstilosUI.TEXTO_SECUNDARIO, false);

        secHeroe.add(lblMiHeroe);
        secHeroe.add(Box.createVerticalStrut(4));
        secHeroe.add(barraHp);
        secHeroe.add(Box.createVerticalStrut(4));
        secHeroe.add(lblCristales);
        secHeroe.add(Box.createVerticalStrut(4));
        secHeroe.add(barraCooldown);
        secHeroe.add(Box.createVerticalStrut(4));
        secHeroe.add(lblBuffs);

        // 3. Clasificación en vivo (quién va ganando)
        JPanel secMarcador = crearSeccion("CLASIFICACIÓN EN VIVO");
        panelMarcador = new JPanel();
        panelMarcador.setOpaque(false);
        panelMarcador.setLayout(new BoxLayout(panelMarcador, BoxLayout.Y_AXIS));
        secMarcador.add(panelMarcador);

        // 4. Bitácora de eventos TRON
        JPanel secEventos = crearSeccion("REGISTRO DE LA RED");
        txtEventos = new JTextArea(6, 20);
        txtEventos.setEditable(false);
        txtEventos.setLineWrap(true);
        txtEventos.setWrapStyleWord(true);
        txtEventos.setBackground(new Color(5, 9, 18));
        txtEventos.setForeground(new Color(148, 210, 235));
        txtEventos.setFont(EstilosUI.FUENTE_PEQUENA);
        txtEventos.setFocusable(false);
        JScrollPane scroll = new JScrollPane(txtEventos);
        scroll.setBorder(BorderFactory.createLineBorder(EstilosUI.PANEL_BORDE));
        scroll.setPreferredSize(new Dimension(256, 118));
        secEventos.add(scroll);

        contenido.add(secModo);
        contenido.add(Box.createVerticalStrut(8));
        contenido.add(secHeroe);
        contenido.add(Box.createVerticalStrut(8));
        contenido.add(secMarcador);
        contenido.add(Box.createVerticalStrut(8));
        contenido.add(secEventos);

        add(contenido, BorderLayout.CENTER);

        // Botones inferiores
        JPanel panelBotones = new JPanel(new GridLayout(3, 1, 0, 6));
        panelBotones.setOpaque(false);
        panelBotones.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        btnIniciar = EstilosUI.crearBoton("Iniciar Partida (F2)", EstilosUI.VERDE_SALUD, Color.BLACK);
        btnReiniciar = EstilosUI.crearBoton("Reiniciar Partida", EstilosUI.ORO_NUCLEO, Color.BLACK);
        JButton btnMenu = EstilosUI.crearBoton("Salir al Menú", EstilosUI.PANEL_BORDE, EstilosUI.TEXTO_PRINCIPAL);

        btnIniciar.setFocusable(false);
        btnReiniciar.setFocusable(false);
        btnMenu.setFocusable(false);

        btnIniciar.addActionListener(e -> acciones.onIniciarPartida());
        btnReiniciar.addActionListener(e -> acciones.onReiniciarPartida());
        btnMenu.addActionListener(e -> acciones.onVolverMenu());

        panelBotones.add(btnIniciar);
        panelBotones.add(btnReiniciar);
        panelBotones.add(btnMenu);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private JPanel crearSeccion(String titulo) {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(6, 11, 22));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 229, 255, 55), 1),
                BorderFactory.createEmptyBorder(9, 10, 9, 10)
        ));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(276, 260));

        JLabel lbl = new JLabel(titulo);
        lbl.setFont(EstilosUI.FUENTE_PEQUENA);
        lbl.setForeground(EstilosUI.CIAN_CRISTAL);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(4));
        return panel;
    }

    private JLabel crearEtiqueta(String texto, Color color, boolean negrita) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(color);
        lbl.setFont(negrita ? EstilosUI.FUENTE_NEGRITA : EstilosUI.FUENTE_PEQUENA);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private JProgressBar crearBarra(Color color) {
        JProgressBar barra = new JProgressBar(0, 100);
        barra.setStringPainted(true);
        barra.setForeground(color);
        barra.setBackground(EstilosUI.PANEL_SUPERFICIE);
        barra.setFont(EstilosUI.FUENTE_PEQUENA);
        barra.setAlignmentX(LEFT_ALIGNMENT);
        barra.setMaximumSize(new Dimension(252, 20));
        return barra;
    }

    public void actualizarEstado(EstadoJuegoDTO estado, int miJugadorId) {
        if (estado == null) {
            return;
        }

        boolean esCoop = "SUPERVIVENCIA".equalsIgnoreCase(estado.modoJuego);
        if (esCoop) {
            int mins = (int) (estado.tiempoGlobalRestante / 60);
            int segs = (int) (estado.tiempoGlobalRestante % 60);
            lblTiempoCoop.setText(String.format(Locale.US, "Tiempo restante: %02d:%02d", mins, segs));
            barraNucleo.setVisible(true);
            barraNucleo.setMaximum(estado.hpNucleoMax);
            barraNucleo.setValue(estado.hpNucleo);
            barraNucleo.setString("Reactor HP: " + estado.hpNucleo + "/" + estado.hpNucleoMax);
        } else {
            lblTiempoCoop.setText("Deposita " + estado.cristalesObjetivo + " ♦ en tu Portal P" + Math.max(1, miJugadorId));
            barraNucleo.setVisible(false);
        }

        if (estado.terminado) {
            lblAlerta.setText("PARTIDA FINALIZADA");
            lblAlerta.setForeground(EstilosUI.ORO_NUCLEO);
        } else if (!estado.enCurso) {
            lblAlerta.setText("Sala de espera (" + estado.jugadores.size() + "/3)");
            lblAlerta.setForeground(EstilosUI.ORO_NUCLEO);
        } else if (estado.enCuentaRegresiva) {
            lblAlerta.setText(String.format(Locale.US, "¡EXTRACCIÓN P%d: %.1fs!",
                    estado.idLiderCuentaRegresiva, estado.tiempoCuentaRegresiva));
            lblAlerta.setForeground(EstilosUI.ROJO_ALERTA);
        } else {
            lblAlerta.setText("En línea • Tick " + estado.tick);
            lblAlerta.setForeground(EstilosUI.VERDE_SALUD);
        }

        btnIniciar.setEnabled(!estado.enCurso && !estado.terminado);

        // Clasificación ordenada por cristales depositados y luego por puntos
        List<EstadoJuegoDTO.JugadorDTO> ordenados = new ArrayList<>(estado.jugadores);
        ordenados.sort(Comparator.comparingInt((EstadoJuegoDTO.JugadorDTO j) -> j.cristalesDepositados)
                .thenComparingInt(j -> j.puntos)
                .reversed());

        panelMarcador.removeAll();
        EstadoJuegoDTO.JugadorDTO mio = null;
        int objetivo = Math.max(1, estado.cristalesObjetivo);

        for (int idx = 0; idx < ordenados.size(); idx++) {
            EstadoJuegoDTO.JugadorDTO j = ordenados.get(idx);
            if (j.id == miJugadorId) {
                mio = j;
            }
            TipoHeroe tipo = TipoHeroe.desdeTexto(j.tipoHeroe);
            String estadoTxt = j.vivo ? ("HP " + j.hp) : String.format(Locale.US, "RESP %.1fs", j.tiempoRespawn);
            String linea = String.format(Locale.US, "%d. P%d %s (%s) • %d/%d ♦ • %dp",
                    idx + 1, j.id, j.nombre, tipo.getNombreClave(),
                    j.cristalesDepositados, objetivo, j.puntos);

            JLabel item = new JLabel(linea);
            item.setFont(j.id == miJugadorId ? EstilosUI.FUENTE_MONO : EstilosUI.FUENTE_PEQUENA);
            item.setForeground(j.id == miJugadorId
                    ? EstilosUI.parsearColorHex(j.colorHex, EstilosUI.CIAN_CRISTAL)
                    : EstilosUI.TEXTO_PRINCIPAL);
            item.setAlignmentX(LEFT_ALIGNMENT);
            panelMarcador.add(item);

            JProgressBar mini = new JProgressBar(0, objetivo);
            mini.setValue(Math.min(objetivo, j.cristalesDepositados));
            mini.setForeground(EstilosUI.parsearColorHex(j.colorHex, EstilosUI.CIAN_CRISTAL));
            mini.setBackground(new Color(22, 33, 52));
            mini.setStringPainted(true);
            mini.setString(estadoTxt + (j.cristalesInventario > 0 ? " | Mochila ♦" + j.cristalesInventario : ""));
            mini.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 9));
            mini.setMaximumSize(new Dimension(250, 14));
            mini.setAlignmentX(LEFT_ALIGNMENT);
            panelMarcador.add(mini);
            panelMarcador.add(Box.createVerticalStrut(4));
        }
        panelMarcador.revalidate();
        panelMarcador.repaint();

        if (mio != null) {
            TipoHeroe miTipo = TipoHeroe.desdeTexto(mio.tipoHeroe);
            lblMiHeroe.setText("P" + mio.id + " " + mio.nombre + " [" + miTipo.getNombreClave() + "]");
            barraHp.setMaximum(mio.hpMax);
            barraHp.setValue(mio.hp);
            barraHp.setString(mio.vivo
                    ? ("HP: " + mio.hp + " / " + mio.hpMax)
                    : String.format(Locale.US, "RESPAWN EN %.1fs", mio.tiempoRespawn));
            barraHp.setForeground(mio.hp > mio.hpMax * 0.35 ? EstilosUI.VERDE_SALUD : EstilosUI.ROJO_ALERTA);

            int faltan = Math.max(0, objetivo - mio.cristalesDepositados);
            lblCristales.setText(String.format(Locale.US, "%d PTS • Faltan %d ♦ • Brillo %.1f",
                    mio.puntos, faltan, mio.nivelResplandor));

            if (mio.supercargadorActivo) {
                barraCooldown.setValue(100);
                barraCooldown.setForeground(EstilosUI.CIAN_CRISTAL);
                barraCooldown.setString(miTipo.getNombrePoder() + " [E]: ¡SIN CD!");
            } else if (!mio.enCooldown) {
                barraCooldown.setValue(100);
                barraCooldown.setForeground(EstilosUI.VERDE_SALUD);
                barraCooldown.setString("PODER [E]: ¡LISTO!");
            } else {
                int pct = Math.max(0, Math.min(100, (int) ((1.0 - mio.tiempoCooldown / miTipo.getCooldownSegundos()) * 100)));
                barraCooldown.setValue(pct);
                barraCooldown.setForeground(EstilosUI.AZUL_TIRADOR);
                barraCooldown.setString(String.format(Locale.US, "Recargando poder: %.1fs", mio.tiempoCooldown));
            }

            StringBuilder buffs = new StringBuilder();
            if (mio.escudoActivo) {
                buffs.append("[BÓVEDA HEX] ");
            }
            if (mio.propulsorActivo) {
                buffs.append("[PROPULSOR] ");
            }
            if (mio.supercargadorActivo) {
                buffs.append("[SUPERCARGA] ");
            }
            if (mio.camuflajeActivo) {
                buffs.append("[CAMUFLAJE] ");
            }
            if (buffs.length() == 0) {
                lblBuffs.setText("Bonus activos: Ninguno");
                lblBuffs.setForeground(EstilosUI.TEXTO_SECUNDARIO);
            } else {
                lblBuffs.setText("Activos: " + buffs.toString().trim());
                lblBuffs.setForeground(EstilosUI.ORO_NUCLEO);
            }
        }
    }

    public void agregarEvento(String mensaje) {
        if (mensaje == null || mensaje.trim().isEmpty()) {
            return;
        }
        ultimosEventos.addFirst("> " + mensaje);
        while (ultimosEventos.size() > 16) {
            ultimosEventos.removeLast();
        }
        StringBuilder sb = new StringBuilder();
        for (String ev : ultimosEventos) {
            sb.append(ev).append('\n');
        }
        txtEventos.setText(sb.toString());
        txtEventos.setCaretPosition(0);
    }

    public void limpiarEventos() {
        ultimosEventos.clear();
        txtEventos.setText("");
    }
}
