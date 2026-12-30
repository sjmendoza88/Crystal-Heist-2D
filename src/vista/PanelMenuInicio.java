package vista;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import modelo.fabrica.TipoHeroe;
import modelo.mapa.TipoEscenario;
import modelo.modos.TipoModoJuego;
import red.protocolo.Protocolo;

/**
 * Pantalla 1 de Crystal Heist 2D — Menú de configuración estilo Arcade Neón Retro.
 * Centrado con ancho máximo controlado (fiel a la maqueta), título START NEW GAME,
 * tarjetas redondeadas con halo neón cian, selectores oscuros y tarjetas seleccionables de héroes.
 */
public class PanelMenuInicio extends FondoArcadeNeon {

    public interface AccionesMenu {
        void onCrearSala(int puerto, TipoModoJuego modo, TipoEscenario escenario,
                         String nombre, TipoHeroe heroe, String colorHex);
        void onUnirseSala(String host, int puerto, String nombre, TipoHeroe heroe, String colorHex);
        void onVerInstrucciones();
    }

    private static final String[][] COLORES_DISPONIBLES = {
        {"Dorado Daft", "#F59E0B"},
        {"Cian TRON", "#00E5FF"},
        {"Verde Esmeralda", "#10B981"},
        {"Morado Cyber", "#A855F7"},
        {"Azul Neón", "#3B82F6"},
        {"Rosa Plasma", "#EC4899"}
    };

    private final JTextField txtNombre;
    private final JTextField txtHost;
    private final JTextField txtPuerto;
    private final JComboBox<String> cmbModo;
    private final JComboBox<String> cmbEscenario;
    private final JComboBox<String> cmbColor;
    private final JPanel muestraColor;
    private final JLabel lblInfoEscenario;
    private final JLabel lblEstado;

    private TipoHeroe heroeSeleccionado = TipoHeroe.TIRADOR;
    private final TarjetaHeroeOpcion optTirador;
    private final TarjetaHeroeOpcion optTanque;
    private final TarjetaHeroeOpcion optSaboteador;

    private final PanelVisorHeroe visorHeroe;
    private final JLabel lblNombreHeroe;
    private final JLabel lblPoderHeroe;
    private final JLabel lblFraseHeroe;
    private final JProgressBar barHp;
    private final JProgressBar barVel;
    private final JProgressBar barCd;

    public PanelMenuInicio(AccionesMenu acciones) {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Contenedor centrado con ancho máximo controlado (no se estira en monitores anchos)
        JPanel contenedor = new JPanel(new BorderLayout(0, 14));
        contenedor.setOpaque(false);
        contenedor.setPreferredSize(new Dimension(1040, 625));
        contenedor.setMaximumSize(new Dimension(1080, 660));

        // --- ENCABEZADO ARCADE CENTRADO: ÚNICAMENTE "START NEW GAME" ---
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);

        JLabel titulo = new JLabel("START NEW GAME", SwingConstants.CENTER);
        titulo.setFont(new Font("Monospaced", Font.BOLD, 34));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("SELECCIONA TU HÉROE, ESCENARIO Y CONECTA A LA RED", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Monospaced", Font.BOLD, 12));
        subtitulo.setForeground(CIAN_NEON);

        header.add(titulo);
        header.add(subtitulo);
        contenedor.add(header, BorderLayout.NORTH);

        // --- CONTENIDO CENTRAL (DOS TARJETAS NEÓN REDONDEADAS) ---
        JPanel centro = new JPanel(new GridLayout(1, 2, 18, 0));
        centro.setOpaque(false);

        // TARJETA IZQUIERDA: Presentación de Héroes + Personalización
        JPanel tarjetaJugador = crearTarjetaArcade("1. PRESENTACIÓN DE HÉROES Y PERFIL");

        JPanel panelPresentacion = crearTarjetaInterna(new BorderLayout(12, 0), 8, 10, new Color(0, 240, 255, 145));

        visorHeroe = new PanelVisorHeroe();
        panelPresentacion.add(visorHeroe, BorderLayout.WEST);

        JPanel infoHeroe = new JPanel(new GridLayout(6, 1, 0, 3));
        infoHeroe.setOpaque(false);
        lblNombreHeroe = new JLabel("DAFT GOLD — TIRADOR");
        lblNombreHeroe.setFont(new Font("Monospaced", Font.BOLD, 14));
        lblNombreHeroe.setForeground(EstilosUI.ORO_NUCLEO);

        lblPoderHeroe = new JLabel();
        lblPoderHeroe.setFont(EstilosUI.FUENTE_PEQUENA);
        lblPoderHeroe.setForeground(CIAN_NEON);

        barHp = crearBarraStat(EstilosUI.VERDE_SALUD);
        barVel = crearBarraStat(CIAN_NEON);
        barCd = crearBarraStat(EstilosUI.ORO_NUCLEO);

        lblFraseHeroe = new JLabel();
        lblFraseHeroe.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblFraseHeroe.setForeground(new Color(186, 230, 253));

        infoHeroe.add(lblNombreHeroe);
        infoHeroe.add(lblPoderHeroe);
        infoHeroe.add(barHp);
        infoHeroe.add(barVel);
        infoHeroe.add(barCd);
        infoHeroe.add(lblFraseHeroe);
        panelPresentacion.add(infoHeroe, BorderLayout.CENTER);

        JPanel formJugador = new JPanel(new GridBagLayout());
        formJugador.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 3, 4, 3);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtNombre = crearCampoTexto("Sebastian");

        String[] nombresColores = new String[COLORES_DISPONIBLES.length];
        for (int i = 0; i < COLORES_DISPONIBLES.length; i++) {
            nombresColores[i] = COLORES_DISPONIBLES[i][0];
        }
        cmbColor = new JComboBox<>(nombresColores);
        estilizarComboArcade(cmbColor);

        muestraColor = new JPanel();
        muestraColor.setPreferredSize(new Dimension(28, 28));
        muestraColor.setBackground(Color.decode(COLORES_DISPONIBLES[0][1]));
        muestraColor.setBorder(BorderFactory.createLineBorder(CIAN_NEON, 1));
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

        optTirador = new TarjetaHeroeOpcion("Daft Gold — Tirador (Disco Perforante)", TipoHeroe.TIRADOR);
        optTanque = new TarjetaHeroeOpcion("Daft Silver — Tanque (Bóveda Hexagonal)", TipoHeroe.TANQUE);
        optSaboteador = new TarjetaHeroeOpcion("Sam Flynn — Saboteador (Light-Ribbon)", TipoHeroe.SABOTEADOR);

        int fila = 0;
        agregarFilaFormulario(formJugador, gbc, fila++, "Tu Nombre:", txtNombre);
        agregarFilaFormulario(formJugador, gbc, fila++, "Aura / Color:", panelColor);

        gbc.gridx = 0;
        gbc.gridy = fila++;
        gbc.gridwidth = 2;
        formJugador.add(optTirador, gbc);
        gbc.gridy = fila++;
        formJugador.add(optTanque, gbc);
        gbc.gridy = fila++;
        formJugador.add(optSaboteador, gbc);

        JPanel cuerpoIzq = new JPanel(new BorderLayout(0, 8));
        cuerpoIzq.setOpaque(false);
        cuerpoIzq.add(panelPresentacion, BorderLayout.NORTH);
        cuerpoIzq.add(formJugador, BorderLayout.CENTER);

        tarjetaJugador.add(cuerpoIzq, BorderLayout.CENTER);
        centro.add(tarjetaJugador);

        // TARJETA DERECHA: Escenarios por Dificultad, Red y Recordatorio
        JPanel tarjetaRed = crearTarjetaArcade("2. ESCENARIO (DIFICULTAD) Y RED TCP");
        JPanel formRed = new JPanel(new GridBagLayout());
        formRed.setOpaque(false);
        GridBagConstraints gbcR = new GridBagConstraints();
        gbcR.insets = new Insets(6, 3, 6, 3);
        gbcR.fill = GridBagConstraints.HORIZONTAL;
        gbcR.weightx = 1.0;

        cmbEscenario = new JComboBox<>(new String[]{
            "1. HIELO — Estación Criogénica (Fácil)",
            "2. DESIERTO — Dunas de Datos (Medio)",
            "3. FUEGO — Caldera Volcánica (Difícil)"
        });
        estilizarComboArcade(cmbEscenario);

        lblInfoEscenario = new JLabel();
        lblInfoEscenario.setFont(EstilosUI.FUENTE_PEQUENA);
        lblInfoEscenario.setForeground(new Color(186, 230, 253));
        cmbEscenario.addActionListener(e -> actualizarInfoEscenario());

        cmbModo = new JComboBox<>(new String[]{
            "Extracción (Competitivo — 10 cristales)",
            "Supervivencia (Cooperativo — 25 cristales)"
        });
        estilizarComboArcade(cmbModo);

        txtHost = crearCampoTexto("127.0.0.1");
        txtPuerto = crearCampoTexto(String.valueOf(Protocolo.PUERTO_DEFECTO));

        int filaR = 0;
        agregarFilaFormulario(formRed, gbcR, filaR++, "Escenario:", cmbEscenario);

        gbcR.gridx = 0;
        gbcR.gridy = filaR++;
        gbcR.gridwidth = 2;
        formRed.add(lblInfoEscenario, gbcR);

        agregarFilaFormulario(formRed, gbcR, filaR++, "Modalidad:", cmbModo);
        agregarFilaFormulario(formRed, gbcR, filaR++, "IP Servidor:", txtHost);
        agregarFilaFormulario(formRed, gbcR, filaR++, "Puerto TCP:", txtPuerto);

        JPanel guiaControles = crearTarjetaInterna(new GridLayout(5, 1, 2, 3), 8, 10, new Color(0, 240, 255, 120));
        guiaControles.add(crearEtiquetaGuia("RECORDATORIO RÁPIDO:", CORAL_ARCADE, true));
        guiaControles.add(crearEtiquetaGuia("• Mover: W A S D / Flechas  |  Poder: E / SHIFT", Color.WHITE, false));
        guiaControles.add(crearEtiquetaGuia("• ESPACIO / J: rompe bloques y elimina a Rinzler", Color.WHITE, false));
        guiaControles.add(crearEtiquetaGuia("• Portal P1/P2/P3 = ZONA SEGURA contra IA", EstilosUI.VERDE_SALUD, false));
        guiaControles.add(crearEtiquetaGuia("• F2 inicia la sala al instante (1 a 3 jugadores)", new Color(186, 230, 253), false));

        gbcR.gridx = 0;
        gbcR.gridy = filaR++;
        gbcR.gridwidth = 2;
        gbcR.insets = new Insets(10, 3, 2, 3);
        formRed.add(guiaControles, gbcR);

        tarjetaRed.add(formRed, BorderLayout.CENTER);
        centro.add(tarjetaRed);

        contenedor.add(centro, BorderLayout.CENTER);

        // --- PIE CON BOTONES ARCADE REDONDEADOS ---
        JPanel pie = new JPanel(new BorderLayout(0, 6));
        pie.setOpaque(false);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        panelBotones.setOpaque(false);

        lblEstado = new JLabel("Tip: Abre varias instancias en 127.0.0.1 para probar 3 jugadores simultáneos", SwingConstants.CENTER);
        lblEstado.setFont(new Font("Monospaced", Font.PLAIN, 11));
        lblEstado.setForeground(new Color(186, 230, 253));

        JButton btnCrearSala = crearBotonArcade(
                "▶  CREAR SALA (HOST + PLAY)",
                CORAL_ARCADE,
                new Color(8, 18, 53),
                new Font("Monospaced", Font.BOLD, 13)
        );
        JButton btnUnirse = crearBotonArcade(
                "⚡  UNIRSE A SALA EXISTENTE",
                CIAN_NEON,
                new Color(4, 18, 74),
                new Font("Monospaced", Font.BOLD, 13)
        );
        JButton btnInstrucciones = crearBotonArcade(
                "?  INSTRUCCIONES",
                new Color(13, 38, 110),
                CIAN_NEON,
                new Font("Monospaced", Font.BOLD, 12)
        );

        btnCrearSala.addActionListener(e -> {
            Integer puerto = parsearPuerto();
            if (puerto == null) {
                return;
            }
            lblEstado.setText("Iniciando servidor en " + obtenerEscenarioSeleccionado().getNombreMostrar() + "...");
            lblEstado.setForeground(CIAN_NEON);
            acciones.onCrearSala(
                    puerto,
                    obtenerModoSeleccionado(),
                    obtenerEscenarioSeleccionado(),
                    txtNombre.getText().trim(),
                    heroeSeleccionado,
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
            lblEstado.setForeground(CIAN_NEON);
            acciones.onUnirseSala(
                    host,
                    puerto,
                    txtNombre.getText().trim(),
                    heroeSeleccionado,
                    obtenerColorHexSeleccionado()
            );
        });

        btnInstrucciones.addActionListener(e -> acciones.onVerInstrucciones());

        panelBotones.add(btnCrearSala);
        panelBotones.add(btnUnirse);
        panelBotones.add(btnInstrucciones);

        pie.add(panelBotones, BorderLayout.CENTER);
        pie.add(lblEstado, BorderLayout.SOUTH);
        contenedor.add(pie, BorderLayout.SOUTH);

        GridBagConstraints gbcRoot = new GridBagConstraints();
        gbcRoot.gridx = 0;
        gbcRoot.gridy = 0;
        gbcRoot.anchor = GridBagConstraints.CENTER;
        add(contenedor, gbcRoot);

        actualizarPresentacionHeroe();
        actualizarInfoEscenario();
    }

    private JPanel crearTarjetaArcade(String tituloTexto) {
        JPanel tarjeta = crearTarjetaNeon(new BorderLayout(0, 10), 8, 12);
        JLabel lbl = new JLabel(tituloTexto);
        lbl.setFont(new Font("Monospaced", Font.BOLD, 13));
        lbl.setForeground(CIAN_NEON);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0, 240, 255, 85)),
                BorderFactory.createEmptyBorder(0, 0, 5, 0)
        ));
        tarjeta.add(lbl, BorderLayout.NORTH);
        return tarjeta;
    }

    private JTextField crearCampoTexto(String valorInicial) {
        JTextField campo = new JTextField(valorInicial);
        campo.setFont(new Font("Monospaced", Font.BOLD, 12));
        campo.setBackground(AZUL_CAMPO);
        campo.setForeground(Color.WHITE);
        campo.setCaretColor(CIAN_NEON);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 240, 255, 160), 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return campo;
    }

    private JProgressBar crearBarraStat(Color color) {
        JProgressBar b = new JProgressBar(0, 100);
        b.setStringPainted(true);
        b.setForeground(color);
        b.setBackground(new Color(10, 22, 62));
        b.setFont(new Font("Monospaced", Font.BOLD, 10));
        return b;
    }

    private JLabel crearEtiquetaGuia(String texto, Color color, boolean negrita) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(color);
        lbl.setFont(negrita ? new Font("Monospaced", Font.BOLD, 11) : new Font("Monospaced", Font.PLAIN, 11));
        return lbl;
    }

    private void agregarFilaFormulario(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, java.awt.Component comp) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0.28;
        JLabel lbl = new JLabel(etiqueta);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Monospaced", Font.BOLD, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        panel.add(comp, gbc);
    }

    private void seleccionarHeroe(TipoHeroe tipo) {
        this.heroeSeleccionado = tipo;
        actualizarPresentacionHeroe();
    }

    private void actualizarPresentacionHeroe() {
        TipoHeroe h = heroeSeleccionado;
        optTirador.setSeleccionado(h == TipoHeroe.TIRADOR);
        optTanque.setSeleccionado(h == TipoHeroe.TANQUE);
        optSaboteador.setSeleccionado(h == TipoHeroe.SABOTEADOR);

        visorHeroe.setHeroe(h);
        lblNombreHeroe.setText(h.getNombreMostrar().toUpperCase());
        lblNombreHeroe.setForeground(EstilosUI.parsearColorHex(h.getColorTemaHex(), CIAN_NEON));
        lblPoderHeroe.setText("Poder: " + h.getNombrePoder());
        lblFraseHeroe.setText(h.getFraseEntrada());
        lblFraseHeroe.setFont(new Font("SansSerif", Font.ITALIC, 10));

        barHp.setValue((int) Math.round((h.getHpBase() / 150.0) * 100));
        barHp.setString("Integridad: " + h.getHpBase() + " HP");
        barVel.setValue((int) Math.round((h.getVelocidadBase() / 0.30) * 100));
        barVel.setString("Velocidad: " + h.getVelocidadBase());
        barCd.setValue((int) Math.round(((10.0 - h.getCooldownSegundos()) / 6.0) * 100));
        barCd.setString("Recarga Poder: " + h.getCooldownSegundos() + "s");
    }

    private void actualizarInfoEscenario() {
        TipoEscenario esc = obtenerEscenarioSeleccionado();
        String ubicacion = (esc == TipoEscenario.DESIERTO) ? "Reactor al noreste"
                : (esc == TipoEscenario.FUEGO) ? "Reactor al suroeste" : "Reactor en el centro";
        lblInfoEscenario.setText(esc.getEtiquetaDificultad() + ": " + esc.getCantidadGuardias()
                + " Rinzler (" + esc.getHpGuardias() + " HP • " + esc.getDanioGuardias() + " daño) • " + ubicacion);
    }

    private TipoEscenario obtenerEscenarioSeleccionado() {
        int idx = cmbEscenario.getSelectedIndex();
        if (idx == 1) {
            return TipoEscenario.DESIERTO;
        }
        if (idx == 2) {
            return TipoEscenario.FUEGO;
        }
        return TipoEscenario.HIELO;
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
        return "#F59E0B";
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
        lblEstado.setForeground(CORAL_ARCADE);
    }

    public void mostrarMensajeInfo(String mensaje) {
        lblEstado.setText(mensaje);
        lblEstado.setForeground(new Color(186, 230, 253));
    }

    /**
     * Tarjeta redondeada seleccionable estilo Arcade Neón para cada héroe (igual que la maqueta).
     */
    private class TarjetaHeroeOpcion extends JPanel {
        private final String textoBase;
        private final JLabel lbl;
        private boolean seleccionado;

        TarjetaHeroeOpcion(String texto, TipoHeroe tipo) {
            super(new BorderLayout());
            this.textoBase = texto;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));

            lbl = new JLabel("○  " + textoBase);
            lbl.setFont(new Font("Monospaced", Font.BOLD, 12));
            lbl.setForeground(new Color(203, 230, 255));
            add(lbl, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    seleccionarHeroe(tipo);
                }
            });
        }

        void setSeleccionado(boolean sel) {
            this.seleccionado = sel;
            lbl.setText((sel ? "●  " : "○  ") + textoBase);
            lbl.setForeground(sel ? Color.WHITE : new Color(180, 215, 245));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (seleccionado) {
                g2.setColor(new Color(0, 240, 255, 58));
                g2.fillRoundRect(1, 1, w - 2, h - 2, 12, 12);
                g2.setColor(CIAN_NEON);
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 12, 12);
            } else {
                g2.setColor(new Color(4, 16, 56, 175));
                g2.fillRoundRect(1, 1, w - 2, h - 2, 12, 12);
                g2.setColor(new Color(0, 240, 255, 65));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class PanelVisorHeroe extends JPanel {
        private TipoHeroe heroe = TipoHeroe.TIRADOR;
        private int tick = 0;

        PanelVisorHeroe() {
            setPreferredSize(new Dimension(106, 122));
            setBackground(new Color(3, 10, 36));
            setBorder(BorderFactory.createLineBorder(new Color(0, 240, 255, 130), 1));
            new Timer(60, e -> {
                if (isShowing()) {
                    tick++;
                    repaint();
                }
            }).start();
        }

        void setHeroe(TipoHeroe heroe) {
            this.heroe = (heroe != null) ? heroe : TipoHeroe.TIRADOR;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color tema = EstilosUI.parsearColorHex(heroe.getColorTemaHex(), CIAN_NEON);
            g2.setColor(new Color(tema.getRed(), tema.getGreen(), tema.getBlue(), 34));
            for (int x = 0; x < getWidth(); x += 16) {
                g2.drawLine(x, 0, x, getHeight());
            }
            for (int y = 0; y < getHeight(); y += 16) {
                g2.drawLine(0, y, getWidth(), y);
            }

            int cx = getWidth() / 2;
            int base = getHeight() - 18;
            g2.setColor(new Color(tema.getRed(), tema.getGreen(), tema.getBlue(), 175));
            g2.drawOval(cx - 34, base - 7, 68, 14);
            g2.drawOval(cx - 20, base - 4, 40, 8);

            int bob = (int) Math.round(Math.sin(tick * 0.25) * 3.0);
            BufferedImage sp = SpritesPixelArt.getSpriteHeroe(heroe);
            SpritesPixelArt.dibujarCentrado(g2, sp, cx, getHeight() / 2 - 8 + bob, 76);
            g2.dispose();
        }
    }
}
