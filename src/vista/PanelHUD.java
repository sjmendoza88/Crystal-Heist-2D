package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayDeque;
import java.util.Deque;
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
import red.protocolo.EstadoJuegoDTO;

/**
 * Panel lateral de Interfaz de Usuario (HUD) de Crystal Heist 2D.
 * Muestra información del modo, barras de salud, cristales, cooldown de habilidad,
 * bonus temporales activos, marcador de los 3 jugadores y bitácora de eventos.
 */
public class PanelHUD extends JPanel {

    public interface AccionesHUD {
        void onIniciarPartida();
        void onReiniciarPartida();
        void onVolverMenu();
    }

    private final JLabel lblModo;
    private final JLabel lblObjetivo;
    private final JLabel lblAlerta;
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
        setPreferredSize(new Dimension(285, 630));
        setBackground(EstilosUI.PANEL_SUPERFICIE);
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, EstilosUI.PANEL_BORDE));
        setLayout(new BorderLayout(0, 8));

        this.ultimosEventos = new ArrayDeque<>();

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));

        // 1. Sección Modo y Objetivo
        JPanel secModo = crearSeccion("ESTADO DE PARTIDA");
        lblModo = crearEtiqueta("Modo: Extracción", EstilosUI.CIAN_CRISTAL, true);
        lblObjetivo = crearEtiqueta("Objetivo: 10 cristales", EstilosUI.TEXTO_PRINCIPAL, false);
        lblAlerta = crearEtiqueta("Esperando inicio...", EstilosUI.ORO_NUCLEO, true);
        barraNucleo = crearBarra(EstilosUI.ORO_NUCLEO);
        barraNucleo.setVisible(false);

        secModo.add(lblModo);
        secModo.add(lblObjetivo);
        secModo.add(lblAlerta);
        secModo.add(Box.createVerticalStrut(4));
        secModo.add(barraNucleo);

        // 2. Sección Mi Héroe
        JPanel secHeroe = crearSeccion("MI HÉROE");
        lblMiHeroe = crearEtiqueta("Conectando...", EstilosUI.TEXTO_PRINCIPAL, true);
        barraHp = crearBarra(EstilosUI.VERDE_SALUD);
        lblCristales = crearEtiqueta("Mochila: 0 | Depositados: 0", EstilosUI.CIAN_CRISTAL, true);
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

        // 3. Sección Marcador de Jugadores
        JPanel secMarcador = crearSeccion("JUGADORES (3 MAX)");
        panelMarcador = new JPanel();
        panelMarcador.setOpaque(false);
        panelMarcador.setLayout(new BoxLayout(panelMarcador, BoxLayout.Y_AXIS));
        secMarcador.add(panelMarcador);

        // 4. Sección Eventos
        JPanel secEventos = crearSeccion("EVENTOS EN VIVO");
        txtEventos = new JTextArea(6, 20);
        txtEventos.setEditable(false);
        txtEventos.setLineWrap(true);
        txtEventos.setWrapStyleWord(true);
        txtEventos.setBackground(EstilosUI.FONDO_OSCURO);
        txtEventos.setForeground(EstilosUI.TEXTO_SECUNDARIO);
        txtEventos.setFont(EstilosUI.FUENTE_PEQUENA);
        txtEventos.setFocusable(false);
        JScrollPane scroll = new JScrollPane(txtEventos);
        scroll.setBorder(BorderFactory.createLineBorder(EstilosUI.PANEL_BORDE));
        scroll.setPreferredSize(new Dimension(250, 115));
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
        panel.setBackground(EstilosUI.FONDO_OSCURO);
        panel.setBorder(EstilosUI.crearBordeTarjeta());
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(270, 260));

        JLabel lbl = new JLabel(titulo);
        lbl.setFont(EstilosUI.FUENTE_PEQUENA);
        lbl.setForeground(EstilosUI.TEXTO_SECUNDARIO);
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
        barra.setMaximumSize(new Dimension(245, 20));
        return barra;
    }

    public void actualizarEstado(EstadoJuegoDTO estado, int miJugadorId) {
        if (estado == null) {
            return;
        }

        boolean esCoop = "SUPERVIVENCIA".equalsIgnoreCase(estado.modoJuego);
        lblModo.setText(esCoop ? "Modo: Supervivencia (Coop)" : "Modo: Extracción (PvP)");

        if (esCoop) {
            int mins = (int) (estado.tiempoGlobalRestante / 60);
            int segs = (int) (estado.tiempoGlobalRestante % 60);
            lblObjetivo.setText(String.format(Locale.US, "Equipo: %d/%d ♦ | Tiempo: %02d:%02d",
                    estado.cristalesTotalesEquipo, estado.cristalesObjetivo, mins, segs));
            barraNucleo.setVisible(true);
            barraNucleo.setMaximum(estado.hpNucleoMax);
            barraNucleo.setValue(estado.hpNucleo);
            barraNucleo.setString("Núcleo HP: " + estado.hpNucleo + "/" + estado.hpNucleoMax);
        } else {
            lblObjetivo.setText("Meta: " + estado.cristalesObjetivo + " cristales en tu Zona");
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
            lblAlerta.setText("En combate • Tick " + estado.tick);
            lblAlerta.setForeground(EstilosUI.VERDE_SALUD);
        }

        btnIniciar.setEnabled(!estado.enCurso && !estado.terminado);

        // Actualizar tarjeta del jugador local y marcador global
        panelMarcador.removeAll();
        EstadoJuegoDTO.JugadorDTO mio = null;

        for (EstadoJuegoDTO.JugadorDTO j : estado.jugadores) {
            if (j.id == miJugadorId) {
                mio = j;
            }
            String estadoTxt = j.vivo
                    ? ("HP " + j.hp + "/" + j.hpMax)
                    : String.format(Locale.US, "RESPAWN %.1fs", j.tiempoRespawn);
            String linea = String.format("P%d %s (%s) • ♦%d/%d • %s",
                    j.id, j.nombre, abreviarHeroe(j.tipoHeroe),
                    j.cristalesInventario, j.cristalesDepositados, estadoTxt);

            JLabel item = new JLabel(linea);
            item.setFont(j.id == miJugadorId ? EstilosUI.FUENTE_MONO : EstilosUI.FUENTE_PEQUENA);
            item.setForeground(j.id == miJugadorId
                    ? EstilosUI.parsearColorHex(j.colorHex, EstilosUI.CIAN_CRISTAL)
                    : EstilosUI.TEXTO_PRINCIPAL);
            item.setAlignmentX(LEFT_ALIGNMENT);
            panelMarcador.add(item);
        }
        panelMarcador.revalidate();
        panelMarcador.repaint();

        if (mio != null) {
            lblMiHeroe.setText("P" + mio.id + " " + mio.nombre + " [" + mio.tipoHeroe + "]");
            barraHp.setMaximum(mio.hpMax);
            barraHp.setValue(mio.hp);
            barraHp.setString(mio.vivo
                    ? ("HP: " + mio.hp + " / " + mio.hpMax)
                    : String.format(Locale.US, "RESPAWN EN %.1fs", mio.tiempoRespawn));
            barraHp.setForeground(mio.hp > mio.hpMax * 0.35 ? EstilosUI.VERDE_SALUD : EstilosUI.ROJO_ALERTA);

            lblCristales.setText("Mochila: " + mio.cristalesInventario
                    + " ♦  |  Depositados: " + mio.cristalesDepositados + "/" + estado.cristalesObjetivo);

            if (mio.supercargadorActivo) {
                barraCooldown.setValue(100);
                barraCooldown.setForeground(EstilosUI.CIAN_CRISTAL);
                barraCooldown.setString("HABILIDAD [E]: ¡SUPERCARGADA!");
            } else if (!mio.enCooldown) {
                barraCooldown.setValue(100);
                barraCooldown.setForeground(EstilosUI.VERDE_SALUD);
                barraCooldown.setString("HABILIDAD [E]: ¡LISTA!");
            } else {
                int pct = Math.max(0, Math.min(100, (int) ((1.0 - mio.tiempoCooldown / 8.0) * 100)));
                barraCooldown.setValue(pct);
                barraCooldown.setForeground(EstilosUI.AZUL_TIRADOR);
                barraCooldown.setString(String.format(Locale.US, "Recargando: %.1fs", mio.tiempoCooldown));
            }

            StringBuilder buffs = new StringBuilder();
            if (mio.escudoActivo) {
                buffs.append("[ESCUDO] ");
            }
            if (mio.propulsorActivo) {
                buffs.append("[VELOCIDAD] ");
            }
            if (mio.supercargadorActivo) {
                buffs.append("[SIN CD] ");
            }
            if (mio.camuflajeActivo) {
                buffs.append("[CAMUFLAJE] ");
            }
            if (buffs.length() == 0) {
                lblBuffs.setText("Bonus: Ninguno  |  Brillo: " + String.format(Locale.US, "%.1f", mio.nivelResplandor));
                lblBuffs.setForeground(EstilosUI.TEXTO_SECUNDARIO);
            } else {
                lblBuffs.setText("Activos: " + buffs.toString().trim());
                lblBuffs.setForeground(EstilosUI.ORO_NUCLEO);
            }
        }
    }

    private String abreviarHeroe(String tipo) {
        if ("TANQUE".equalsIgnoreCase(tipo)) {
            return "TNK";
        }
        if ("SABOTEADOR".equalsIgnoreCase(tipo)) {
            return "SAB";
        }
        return "TIR";
    }

    public void agregarEvento(String mensaje) {
        if (mensaje == null || mensaje.trim().isEmpty()) {
            return;
        }
        ultimosEventos.addFirst("• " + mensaje);
        while (ultimosEventos.size() > 14) {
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
