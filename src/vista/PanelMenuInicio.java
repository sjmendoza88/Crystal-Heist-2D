package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import modelo.fabrica.TipoHeroe;
import modelo.modos.TipoModoJuego;
import red.protocolo.Protocolo;

/**
 * Pantalla inicial de Crystal Heist 2D.
 * Permite configurar nombre, clase de héroe, color de avatar, modalidad de juego
 * y conectarse como Host o como Cliente a una partida existente.
 */
public class PanelMenuInicio extends JPanel {

    public interface AccionesMenu {
        void onCrearSala(int puerto, TipoModoJuego modo, String nombre, TipoHeroe heroe, String colorHex);
        void onUnirseSala(String host, int puerto, String nombre, TipoHeroe heroe, String colorHex);
    }

    private static final String[][] COLORES_DISPONIBLES = {
        {"Azul Neón", "#3B82F6"},
        {"Verde Esmeralda", "#10B981"},
        {"Morado Cyber", "#A855F7"},
        {"Cian Cristal", "#00E5FF"},
        {"Ámbar Solar", "#F59E0B"},
        {"Rosa Plasma", "#EC4899"}
    };

    private final JTextField txtNombre;
    private final JTextField txtHost;
    private final JTextField txtPuerto;
    private final JComboBox<String> cmbModo;
    private final JComboBox<String> cmbColor;
    private final JPanel muestraColor;
    private final JLabel lblEstado;

    private final JRadioButton rbTirador;
    private final JRadioButton rbTanque;
    private final JRadioButton rbSaboteador;
    private final JLabel lblInfoHeroe;

    public PanelMenuInicio(AccionesMenu acciones) {
        setLayout(new BorderLayout(0, 16));
        setBackground(EstilosUI.FONDO_OSCURO);
        setBorder(BorderFactory.createEmptyBorder(26, 40, 24, 40));

        // --- ENCABEZADO ---
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setOpaque(false);

        JLabel titulo = new JLabel("CRYSTAL HEIST 2D", SwingConstants.CENTER);
        titulo.setFont(EstilosUI.FUENTE_TITULO);
        titulo.setForeground(EstilosUI.CIAN_CRISTAL);

        JLabel subtitulo = new JLabel("Juego Multijugador Cliente-Servidor • Programación Orientada a Objetos", SwingConstants.CENTER);
        subtitulo.setFont(EstilosUI.FUENTE_NORMAL);
        subtitulo.setForeground(EstilosUI.TEXTO_SECUNDARIO);

        header.add(titulo);
        header.add(subtitulo);
        add(header, BorderLayout.NORTH);

        // --- CONTENIDO CENTRAL (DOS TARJETAS) ---
        JPanel centro = new JPanel(new GridLayout(1, 2, 20, 0));
        centro.setOpaque(false);

        // Tarjeta Izquierda: Perfil y Héroe
        JPanel tarjetaJugador = crearTarjeta("1. Personaliza tu Héroe");
        JPanel formJugador = new JPanel(new GridBagLayout());
        formJugador.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtNombre = crearCampoTexto("Jugador 1");

        String[] nombresColores = new String[COLORES_DISPONIBLES.length];
        for (int i = 0; i < COLORES_DISPONIBLES.length; i++) {
            nombresColores[i] = COLORES_DISPONIBLES[i][0];
        }
        cmbColor = new JComboBox<>(nombresColores);
        cmbColor.setFont(EstilosUI.FUENTE_NORMAL);

        muestraColor = new JPanel();
        muestraColor.setPreferredSize(new Dimension(28, 28));
        muestraColor.setBackground(Color.decode(COLORES_DISPONIBLES[0][1]));
        muestraColor.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
        cmbColor.addActionListener(e -> {
            int idx = cmbColor.getSelectedIndex();
            if (idx >= 0 && idx < COLORES_DISPONIBLES.length) {
                muestraColor.setBackground(Color.decode(COLORES_DISPONIBLES[idx][1]));
            }
        });

        JPanel panelColor = new JPanel(new BorderLayout(8, 0));
        panelColor.setOpaque(false);
        panelColor.add(cmbColor, BorderLayout.CENTER);
        panelColor.add(muestraColor, BorderLayout.EAST);

        rbTirador = crearRadioHeroe("Tirador (HP 90 | Vel 0.25 | CD 6s)", true);
        rbTanque = crearRadioHeroe("Tanque (HP 150 | Vel 0.20 | CD 8s)", false);
        rbSaboteador = crearRadioHeroe("Saboteador (HP 100 | Vel 0.28 | CD 7s)", false);

        ButtonGroup grupoHeroes = new ButtonGroup();
        grupoHeroes.add(rbTirador);
        grupoHeroes.add(rbTanque);
        grupoHeroes.add(rbSaboteador);

        lblInfoHeroe = new JLabel();
        lblInfoHeroe.setFont(EstilosUI.FUENTE_PEQUENA);
        lblInfoHeroe.setForeground(EstilosUI.CIAN_CRISTAL);
        lblInfoHeroe.setBorder(BorderFactory.createEmptyBorder(6, 4, 4, 4));
        actualizarDescripcionHeroe();

        rbTirador.addActionListener(e -> actualizarDescripcionHeroe());
        rbTanque.addActionListener(e -> actualizarDescripcionHeroe());
        rbSaboteador.addActionListener(e -> actualizarDescripcionHeroe());

        int fila = 0;
        agregarFilaFormulario(formJugador, gbc, fila++, "Nombre de jugador:", txtNombre);
        agregarFilaFormulario(formJugador, gbc, fila++, "Color del avatar:", panelColor);

        gbc.gridx = 0;
        gbc.gridy = fila++;
        gbc.gridwidth = 2;
        JLabel lblClase = new JLabel("Clase de héroe (Habilidad Especial Polimórfica):");
        lblClase.setForeground(EstilosUI.TEXTO_PRINCIPAL);
        lblClase.setFont(EstilosUI.FUENTE_NEGRITA);
        formJugador.add(lblClase, gbc);

        gbc.gridy = fila++;
        formJugador.add(rbTirador, gbc);
        gbc.gridy = fila++;
        formJugador.add(rbTanque, gbc);
        gbc.gridy = fila++;
        formJugador.add(rbSaboteador, gbc);
        gbc.gridy = fila++;
        formJugador.add(lblInfoHeroe, gbc);

        tarjetaJugador.add(formJugador, BorderLayout.CENTER);
        centro.add(tarjetaJugador);

        // Tarjeta Derecha: Red, Modo y Controles
        JPanel tarjetaRed = crearTarjeta("2. Red Cliente-Servidor y Modalidad");
        JPanel formRed = new JPanel(new GridBagLayout());
        formRed.setOpaque(false);
        GridBagConstraints gbcR = new GridBagConstraints();
        gbcR.insets = new Insets(6, 4, 6, 4);
        gbcR.fill = GridBagConstraints.HORIZONTAL;
        gbcR.weightx = 1.0;

        txtHost = crearCampoTexto("127.0.0.1");
        txtPuerto = crearCampoTexto(String.valueOf(Protocolo.PUERTO_DEFECTO));
        cmbModo = new JComboBox<>(new String[]{
            "Modo Extracción (Competitivo - 10 cristales)",
            "Modo Supervivencia (Cooperativo - 25 cristales)"
        });
        cmbModo.setFont(EstilosUI.FUENTE_NORMAL);

        int filaR = 0;
        agregarFilaFormulario(formRed, gbcR, filaR++, "IP del Servidor:", txtHost);
        agregarFilaFormulario(formRed, gbcR, filaR++, "Puerto TCP:", txtPuerto);
        agregarFilaFormulario(formRed, gbcR, filaR++, "Modo (al crear sala):", cmbModo);

        // Guía rápida de controles
        JPanel guiaControles = new JPanel(new GridLayout(5, 1, 2, 2));
        guiaControles.setBackground(EstilosUI.FONDO_OSCURO);
        guiaControles.setBorder(EstilosUI.crearBordeTarjeta());
        guiaControles.add(crearEtiquetaGuia("CONTROLES EN PARTIDA:", EstilosUI.ORO_NUCLEO, true));
        guiaControles.add(crearEtiquetaGuia("• Moverse: W A S D  o  Flechas", EstilosUI.TEXTO_PRINCIPAL, false));
        guiaControles.add(crearEtiquetaGuia("• Disparo Primario: ESPACIO  o  J", EstilosUI.TEXTO_PRINCIPAL, false));
        guiaControles.add(crearEtiquetaGuia("• Habilidad Especial: E  o  SHIFT", EstilosUI.TEXTO_PRINCIPAL, false));
        guiaControles.add(crearEtiquetaGuia("• Iniciar sin esperar a 3: botón en pantalla o F2", EstilosUI.TEXTO_SECUNDARIO, false));

        gbcR.gridx = 0;
        gbcR.gridy = filaR++;
        gbcR.gridwidth = 2;
        gbcR.insets = new Insets(14, 4, 6, 4);
        formRed.add(guiaControles, gbcR);

        tarjetaRed.add(formRed, BorderLayout.CENTER);
        centro.add(tarjetaRed);

        add(centro, BorderLayout.CENTER);

        // --- PIE CON BOTONES DE ACCIÓN ---
        JPanel pie = new JPanel(new BorderLayout(0, 10));
        pie.setOpaque(false);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        panelBotones.setOpaque(false);

        lblEstado = new JLabel("Tip: Puedes abrir esta aplicación varias veces en tu PC para probar 3 jugadores en 127.0.0.1", SwingConstants.CENTER);
        lblEstado.setFont(EstilosUI.FUENTE_PEQUENA);
        lblEstado.setForeground(EstilosUI.TEXTO_SECUNDARIO);

        JButton btnCrearSala = EstilosUI.crearBoton("Crear Sala (Host + Jugar)", EstilosUI.VERDE_SALUD, Color.BLACK);
        JButton btnUnirse = EstilosUI.crearBoton("Unirse a Sala Existente", EstilosUI.AZUL_TIRADOR, Color.WHITE);

        btnCrearSala.addActionListener(e -> {
            Integer puerto = parsearPuerto();
            if (puerto == null) {
                return;
            }
            lblEstado.setText("Iniciando servidor en puerto " + puerto + "...");
            lblEstado.setForeground(EstilosUI.CIAN_CRISTAL);
            acciones.onCrearSala(
                    puerto,
                    obtenerModoSeleccionado(),
                    txtNombre.getText().trim(),
                    obtenerHeroeSeleccionado(),
                    obtenerColorHexSeleccionado()
            );
        });

        btnUnirse.addActionListener(e -> {
            Integer puerto = parsearPuerto();
            if (puerto == null) {
                return;
            }
            String host = txtHost.getText().trim();
            if (host.isEmpty()) {
                host = "127.0.0.1";
            }
            lblEstado.setText("Conectando a " + host + ":" + puerto + "...");
            lblEstado.setForeground(EstilosUI.CIAN_CRISTAL);
            acciones.onUnirseSala(
                    host,
                    puerto,
                    txtNombre.getText().trim(),
                    obtenerHeroeSeleccionado(),
                    obtenerColorHexSeleccionado()
            );
        });

        panelBotones.add(btnCrearSala);
        panelBotones.add(btnUnirse);

        pie.add(panelBotones, BorderLayout.CENTER);
        pie.add(lblEstado, BorderLayout.SOUTH);
        add(pie, BorderLayout.SOUTH);
    }

    private JPanel crearTarjeta(String tituloTexto) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 10));
        tarjeta.setBackground(EstilosUI.PANEL_SUPERFICIE);
        tarjeta.setBorder(EstilosUI.crearBordeTarjeta());

        JLabel lbl = new JLabel(tituloTexto);
        lbl.setFont(EstilosUI.FUENTE_SUBTITULO);
        lbl.setForeground(EstilosUI.ORO_NUCLEO);
        tarjeta.add(lbl, BorderLayout.NORTH);
        return tarjeta;
    }

    private JTextField crearCampoTexto(String valorInicial) {
        JTextField campo = new JTextField(valorInicial);
        campo.setFont(EstilosUI.FUENTE_NORMAL);
        campo.setBackground(EstilosUI.FONDO_OSCURO);
        campo.setForeground(EstilosUI.TEXTO_PRINCIPAL);
        campo.setCaretColor(EstilosUI.CIAN_CRISTAL);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstilosUI.PANEL_BORDE, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        return campo;
    }

    private JRadioButton crearRadioHeroe(String texto, boolean seleccionado) {
        JRadioButton rb = new JRadioButton(texto, seleccionado);
        rb.setOpaque(false);
        rb.setForeground(EstilosUI.TEXTO_PRINCIPAL);
        rb.setFont(EstilosUI.FUENTE_NORMAL);
        rb.setFocusPainted(false);
        return rb;
    }

    private JLabel crearEtiquetaGuia(String texto, Color color, boolean negrita) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(color);
        lbl.setFont(negrita ? EstilosUI.FUENTE_NEGRITA : EstilosUI.FUENTE_PEQUENA);
        return lbl;
    }

    private void agregarFilaFormulario(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, java.awt.Component comp) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(etiqueta);
        lbl.setForeground(EstilosUI.TEXTO_PRINCIPAL);
        lbl.setFont(EstilosUI.FUENTE_NORMAL);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    private void actualizarDescripcionHeroe() {
        TipoHeroe heroe = obtenerHeroeSeleccionado();
        lblInfoHeroe.setText("<html><i>Habilidad:</i> " + heroe.getDescripcionHabilidad() + "</html>");
    }

    private TipoHeroe obtenerHeroeSeleccionado() {
        if (rbTanque.isSelected()) {
            return TipoHeroe.TANQUE;
        }
        if (rbSaboteador.isSelected()) {
            return TipoHeroe.SABOTEADOR;
        }
        return TipoHeroe.TIRADOR;
    }

    private TipoModoJuego obtenerModoSeleccionado() {
        if (cmbModo.getSelectedIndex() == 1) {
            return TipoModoJuego.SUPERVIVENCIA;
        }
        return TipoModoJuego.EXTRACCION;
    }

    private String obtenerColorHexSeleccionado() {
        int idx = cmbColor.getSelectedIndex();
        if (idx >= 0 && idx < COLORES_DISPONIBLES.length) {
            return COLORES_DISPONIBLES[idx][1];
        }
        return "#3B82F6";
    }

    private Integer parsearPuerto() {
        try {
            int p = Integer.parseInt(txtPuerto.getText().trim());
            if (p < 1024 || p > 65535) {
                mostrarMensajeError("El puerto debe estar entre 1024 y 65535.");
                return null;
            }
            return p;
        } catch (NumberFormatException e) {
            mostrarMensajeError("Ingresa un número de puerto válido (ej. 5555).");
            return null;
        }
    }

    public void mostrarMensajeError(String mensaje) {
        lblEstado.setText(mensaje);
        lblEstado.setForeground(EstilosUI.ROJO_ALERTA);
    }

    public void mostrarMensajeInfo(String mensaje) {
        lblEstado.setText(mensaje);
        lblEstado.setForeground(EstilosUI.TEXTO_SECUNDARIO);
    }
}
