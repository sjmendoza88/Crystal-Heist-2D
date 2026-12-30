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
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import modelo.fabrica.TipoHeroe;
import modelo.mapa.TipoEscenario;
import modelo.modos.TipoModoJuego;
import red.protocolo.Protocolo;

/**
 * Pantalla 1 de Crystal Heist 2D — Menú START NEW GAME limpio, espaciado y moderno.
 * Fiel a la maqueta aprobada:
 * - Título arcade "START NEW GAME" centrado y tipografía Sans-Serif limpia en los controles.
 * - Tarjeta de héroe con chips de estadísticas limpios + 3 pastillas redondeadas seleccionables.
 * - Selector visual por pastillas para los 3 mundos (Hielo, Desierto, Fuego) y la modalidad.
 * - Campos redondeados para Nombre, Aura, IP y Puerto sin sobrecarga visual.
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
    private final JComboBox<String> cmbColor;
    private final PanelPuntoColor puntoColor;
    private final JLabel lblInfoEscenario;
    private final JLabel lblEstado;

    private TipoHeroe heroeSeleccionado = TipoHeroe.TIRADOR;
    private TipoEscenario escenarioSeleccionado = TipoEscenario.HIELO;
    private TipoModoJuego modoSeleccionado = TipoModoJuego.EXTRACCION;

    private final PastillaOpcion pillTirador;
    private final PastillaOpcion pillTanque;
    private final PastillaOpcion pillSaboteador;

    private final PastillaMapa pillHielo;
    private final PastillaMapa pillDesierto;
    private final PastillaMapa pillFuego;

    private final PastillaOpcion pillExtraccion;
    private final PastillaOpcion pillSupervivencia;

    private final PanelVisorHeroe visorHeroe;
    private final JLabel lblNombreHeroe;
    private final JLabel lblPoderHeroe;
    private final JLabel lblStatHp;
    private final JLabel lblStatVel;
    private final JLabel lblStatCd;

    public PanelMenuInicio(AccionesMenu acciones) {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel contenedor = new JPanel(new BorderLayout(0, 18));
        contenedor.setOpaque(false);
        contenedor.setPreferredSize(new Dimension(980, 560));
        contenedor.setMaximumSize(new Dimension(1020, 600));

        // --- 1. ENCABEZADO CENTRADO LIMPIO ---
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setOpaque(false);

        JLabel titulo = new JLabel("START NEW GAME", SwingConstants.CENTER);
        titulo.setFont(new Font("Monospaced", Font.BOLD, 34));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("Elige tu personaje, selecciona el mapa y entra a La Red", SwingConstants.CENTER);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setForeground(TEXTO_SUAVE);

        header.add(titulo);
        header.add(subtitulo);
        contenedor.add(header, BorderLayout.NORTH);

        // --- 2. DOS TARJETAS NEÓN LIMPIAS Y EQUILIBRADAS ---
        JPanel centro = new JPanel(new GridLayout(1, 2, 20, 0));
        centro.setOpaque(false);

        // ==================== COLUMNA IZQUIERDA: TU PERSONAJE ====================
        JPanel tarjetaJugador = crearTarjetaSeccion("1. TU PERSONAJE");
        JPanel cuerpoIzq = new JPanel();
        cuerpoIzq.setLayout(new BoxLayout(cuerpoIzq, BoxLayout.Y_AXIS));
        cuerpoIzq.setOpaque(false);

        // Tarjeta limpia del héroe con chips de estadísticas
        JPanel cardHeroe = crearTarjetaInterna(new BorderLayout(14, 0), 10, 12, new Color(0, 240, 255, 115));
        cardHeroe.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));
        visorHeroe = new PanelVisorHeroe();
        cardHeroe.add(visorHeroe, BorderLayout.WEST);

        JPanel infoHeroe = new JPanel(new BorderLayout(0, 8));
        infoHeroe.setOpaque(false);

        JPanel textosHeroe = new JPanel(new GridLayout(2, 1, 0, 2));
        textosHeroe.setOpaque(false);
        lblNombreHeroe = new JLabel("Daft Gold • Tirador");
        lblNombreHeroe.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblNombreHeroe.setForeground(EstilosUI.ORO_NUCLEO);

        lblPoderHeroe = new JLabel("Disco de Luz Perforante");
        lblPoderHeroe.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPoderHeroe.setForeground(TEXTO_SUAVE);

        textosHeroe.add(lblNombreHeroe);
        textosHeroe.add(lblPoderHeroe);
        infoHeroe.add(textosHeroe, BorderLayout.NORTH);

        JPanel chipsStats = new JPanel(new GridLayout(1, 3, 8, 0));
        chipsStats.setOpaque(false);
        lblStatHp = new JLabel("90 HP", SwingConstants.CENTER);
        lblStatVel = new JLabel("Alta", SwingConstants.CENTER);
        lblStatCd = new JLabel("6.0s", SwingConstants.CENTER);
        chipsStats.add(crearChipStat("Vida", lblStatHp, EstilosUI.VERDE_SALUD));
        chipsStats.add(crearChipStat("Agilidad", lblStatVel, CIAN_NEON));
        chipsStats.add(crearChipStat("Recarga", lblStatCd, EstilosUI.ORO_NUCLEO));
        infoHeroe.add(chipsStats, BorderLayout.SOUTH);

        cardHeroe.add(infoHeroe, BorderLayout.CENTER);
        cuerpoIzq.add(cardHeroe);
        cuerpoIzq.add(Box.createVerticalStrut(14));

        // 3 Pastillas horizontales redondeadas para elegir héroe
        JPanel filaPillsHeroe = new JPanel(new GridLayout(1, 3, 9, 0));
        filaPillsHeroe.setOpaque(false);
        filaPillsHeroe.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        pillTirador = new PastillaOpcion("Daft Gold", "Tirador", CIAN_NEON, () -> seleccionarHeroe(TipoHeroe.TIRADOR));
        pillTanque = new PastillaOpcion("Daft Silver", "Tanque", CIAN_NEON, () -> seleccionarHeroe(TipoHeroe.TANQUE));
        pillSaboteador = new PastillaOpcion("Sam Flynn", "Saboteador", CIAN_NEON, () -> seleccionarHeroe(TipoHeroe.SABOTEADOR));

        filaPillsHeroe.add(pillTirador);
        filaPillsHeroe.add(pillTanque);
        filaPillsHeroe.add(pillSaboteador);
        cuerpoIzq.add(filaPillsHeroe);
        cuerpoIzq.add(Box.createVerticalStrut(16));

        // Nombre y Color del Aura lado a lado (campos redondeados limpios)
        JPanel filaPerfil = new JPanel(new GridLayout(1, 2, 12, 0));
        filaPerfil.setOpaque(false);
        filaPerfil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        txtNombre = crearCampoTextoRedondeado("Sebastian");
        filaPerfil.add(crearGrupoCampo("Nombre", txtNombre));

        String[] nombresColores = new String[COLORES_DISPONIBLES.length];
        for (int i = 0; i < COLORES_DISPONIBLES.length; i++) {
            nombresColores[i] = COLORES_DISPONIBLES[i][0];
        }
        cmbColor = new JComboBox<>(nombresColores);
        estilizarComboArcade(cmbColor);
        puntoColor = new PanelPuntoColor(Color.decode(COLORES_DISPONIBLES[0][1]));
        cmbColor.addActionListener(e -> {
            int idx = cmbColor.getSelectedIndex();
            if (idx >= 0 && idx < COLORES_DISPONIBLES.length) {
                puntoColor.setColor(Color.decode(COLORES_DISPONIBLES[idx][1]));
            }
        });

        JPanel panelComboColor = new JPanel(new BorderLayout(8, 0));
        panelComboColor.setOpaque(false);
        panelComboColor.add(puntoColor, BorderLayout.WEST);
        panelComboColor.add(cmbColor, BorderLayout.CENTER);
        filaPerfil.add(crearGrupoCampo("Color del Aura", panelComboColor));

        cuerpoIzq.add(filaPerfil);
        cuerpoIzq.add(Box.createVerticalGlue());

        tarjetaJugador.add(cuerpoIzq, BorderLayout.CENTER);
        centro.add(tarjetaJugador);

        // ==================== COLUMNA DERECHA: ESCENARIO Y SALA ====================
        JPanel tarjetaRed = crearTarjetaSeccion("2. ESCENARIO Y SALA");
        JPanel cuerpoDer = new JPanel();
        cuerpoDer.setLayout(new BoxLayout(cuerpoDer, BoxLayout.Y_AXIS));
        cuerpoDer.setOpaque(false);

        // Selector visual de los 3 mapas
        cuerpoDer.add(crearFilaEtiquetaIzquierda("Mapa y Dificultad"));
        cuerpoDer.add(Box.createVerticalStrut(6));

        JPanel filaMapas = new JPanel(new GridLayout(1, 3, 9, 0));
        filaMapas.setOpaque(false);
        filaMapas.setAlignmentX(LEFT_ALIGNMENT);
        filaMapas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        pillHielo = new PastillaMapa(TipoEscenario.HIELO, "Hielo", "Fácil • 2 IA", CIAN_NEON,
                () -> seleccionarEscenario(TipoEscenario.HIELO));
        pillDesierto = new PastillaMapa(TipoEscenario.DESIERTO, "Desierto", "Medio • 3 IA", EstilosUI.ORO_NUCLEO,
                () -> seleccionarEscenario(TipoEscenario.DESIERTO));
        pillFuego = new PastillaMapa(TipoEscenario.FUEGO, "Fuego", "Difícil • 3 IA", CORAL_ARCADE,
                () -> seleccionarEscenario(TipoEscenario.FUEGO));

        filaMapas.add(pillHielo);
        filaMapas.add(pillDesierto);
        filaMapas.add(pillFuego);
        cuerpoDer.add(filaMapas);
        cuerpoDer.add(Box.createVerticalStrut(8));

        lblInfoEscenario = new JLabel();
        lblInfoEscenario.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblInfoEscenario.setForeground(TEXTO_SUAVE);
        JPanel wrapDesc = new JPanel(new BorderLayout());
        wrapDesc.setOpaque(false);
        wrapDesc.setAlignmentX(LEFT_ALIGNMENT);
        wrapDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        wrapDesc.add(lblInfoEscenario, BorderLayout.WEST);
        cuerpoDer.add(wrapDesc);
        cuerpoDer.add(Box.createVerticalStrut(16));

        // Modalidad en 2 pastillas limpias
        cuerpoDer.add(crearFilaEtiquetaIzquierda("Modalidad de Victoria"));
        cuerpoDer.add(Box.createVerticalStrut(6));

        JPanel filaModos = new JPanel(new GridLayout(1, 2, 10, 0));
        filaModos.setOpaque(false);
        filaModos.setAlignmentX(LEFT_ALIGNMENT);
        filaModos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        pillExtraccion = new PastillaOpcion("Extracción", "PvP • 10 cristales", CIAN_NEON,
                () -> seleccionarModo(TipoModoJuego.EXTRACCION));
        pillSupervivencia = new PastillaOpcion("Supervivencia", "Coop • 25 cristales", CIAN_NEON,
                () -> seleccionarModo(TipoModoJuego.SUPERVIVENCIA));

        filaModos.add(pillExtraccion);
        filaModos.add(pillSupervivencia);
        cuerpoDer.add(filaModos);
        cuerpoDer.add(Box.createVerticalStrut(18));

        // IP del Servidor (2/3) + Puerto (1/3) lado a lado, limpios y redondeados
        JPanel filaRed = new JPanel(new GridBagLayout());
        filaRed.setOpaque(false);
        filaRed.setAlignmentX(LEFT_ALIGNMENT);
        filaRed.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        txtHost = crearCampoTextoRedondeado("127.0.0.1");
        txtPuerto = crearCampoTextoRedondeado(String.valueOf(Protocolo.PUERTO_DEFECTO));

        GridBagConstraints gbcRed = new GridBagConstraints();
        gbcRed.gridy = 0;
        gbcRed.fill = GridBagConstraints.HORIZONTAL;
        gbcRed.gridx = 0;
        gbcRed.weightx = 0.66;
        gbcRed.insets = new Insets(0, 0, 0, 12);
        filaRed.add(crearGrupoCampo("IP del Servidor", txtHost), gbcRed);

        gbcRed.gridx = 1;
        gbcRed.weightx = 0.34;
        gbcRed.insets = new Insets(0, 0, 0, 0);
        filaRed.add(crearGrupoCampo("Puerto", txtPuerto), gbcRed);

        cuerpoDer.add(filaRed);
        cuerpoDer.add(Box.createVerticalGlue());

        tarjetaRed.add(cuerpoDer, BorderLayout.CENTER);
        centro.add(tarjetaRed);

        contenedor.add(centro, BorderLayout.CENTER);

        // --- 3. BOTONES LIMPIOS Y REDONDEADOS ---
        JPanel pie = new JPanel(new BorderLayout(0, 8));
        pie.setOpaque(false);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        panelBotones.setOpaque(false);

        lblEstado = new JLabel("Abre varias ventanas en 127.0.0.1 para jugar hasta 3 jugadores a la vez", SwingConstants.CENTER);
        lblEstado.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblEstado.setForeground(TEXTO_SUAVE);

        JButton btnCrearSala = crearBotonArcade(
                "▶  Crear Sala (Host + Play)",
                CORAL_ARCADE,
                new Color(8, 18, 53),
                new Font("SansSerif", Font.BOLD, 14)
        );
        JButton btnUnirse = crearBotonArcade(
                "⚡  Unirse a Sala",
                CIAN_NEON,
                new Color(4, 18, 74),
                new Font("SansSerif", Font.BOLD, 14)
        );
        JButton btnInstrucciones = crearBotonArcade(
                "?  Instrucciones",
                new Color(4, 18, 59, 210),
                TEXTO_SUAVE,
                new Font("SansSerif", Font.BOLD, 13),
                new Color(0, 240, 255, 135)
        );

        btnCrearSala.addActionListener(e -> {
            Integer puerto = parsearPuerto();
            if (puerto == null) {
                return;
            }
            lblEstado.setText("Iniciando servidor en " + escenarioSeleccionado.getNombreMostrar() + "...");
            lblEstado.setForeground(CIAN_NEON);
            acciones.onCrearSala(
                    puerto,
                    modoSeleccionado,
                    escenarioSeleccionado,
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
        actualizarEscenarioVisual();
        actualizarModoVisual();
    }

    private JPanel crearTarjetaSeccion(String tituloTexto) {
        JPanel tarjeta = crearTarjetaNeon(new BorderLayout(0, 12), 12, 16);
        JLabel lbl = new JLabel(tituloTexto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(CIAN_NEON);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0, 240, 255, 65)),
                BorderFactory.createEmptyBorder(0, 0, 6, 0)
        ));
        tarjeta.add(lbl, BorderLayout.NORTH);
        return tarjeta;
    }

    private JPanel crearChipStat(String etiqueta, JLabel lblValor, Color colorValor) {
        JPanel chip = new JPanel(new GridLayout(2, 1, 0, 1)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        chip.setOpaque(false);
        chip.setBorder(BorderFactory.createEmptyBorder(5, 6, 5, 6));

        JLabel lblTit = new JLabel(etiqueta, SwingConstants.CENTER);
        lblTit.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lblTit.setForeground(new Color(180, 205, 235));

        lblValor.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblValor.setForeground(colorValor);

        chip.add(lblTit);
        chip.add(lblValor);
        return chip;
    }

    private JPanel crearFilaEtiquetaIzquierda(String texto) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(TEXTO_SUAVE);
        p.add(lbl, BorderLayout.WEST);
        return p;
    }

    private JPanel crearGrupoCampo(String etiqueta, java.awt.Component campo) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(TEXTO_SUAVE);
        p.add(lbl, BorderLayout.NORTH);
        p.add(campo, BorderLayout.CENTER);
        return p;
    }

    private void seleccionarHeroe(TipoHeroe tipo) {
        this.heroeSeleccionado = tipo;
        actualizarPresentacionHeroe();
    }

    private void seleccionarEscenario(TipoEscenario esc) {
        this.escenarioSeleccionado = esc;
        actualizarEscenarioVisual();
    }

    private void seleccionarModo(TipoModoJuego modo) {
        this.modoSeleccionado = modo;
        actualizarModoVisual();
    }

    private void actualizarPresentacionHeroe() {
        TipoHeroe h = heroeSeleccionado;
        pillTirador.setSeleccionado(h == TipoHeroe.TIRADOR);
        pillTanque.setSeleccionado(h == TipoHeroe.TANQUE);
        pillSaboteador.setSeleccionado(h == TipoHeroe.SABOTEADOR);

        visorHeroe.setHeroe(h);
        String rol = (h == TipoHeroe.TIRADOR) ? "Tirador" : (h == TipoHeroe.TANQUE) ? "Tanque" : "Saboteador";
        String persona = (h == TipoHeroe.TIRADOR) ? "Daft Gold" : (h == TipoHeroe.TANQUE) ? "Daft Silver" : "Sam Flynn";
        lblNombreHeroe.setText(persona + " • " + rol);
        lblNombreHeroe.setForeground(EstilosUI.parsearColorHex(h.getColorTemaHex(), CIAN_NEON));
        lblPoderHeroe.setText(h.getNombrePoder());

        lblStatHp.setText(h.getHpBase() + " HP");
        lblStatVel.setText(h == TipoHeroe.SABOTEADOR ? "Máxima" : (h == TipoHeroe.TIRADOR ? "Alta" : "Media"));
        lblStatCd.setText(h.getCooldownSegundos() + "s");
    }

    private void actualizarEscenarioVisual() {
        pillHielo.setSeleccionado(escenarioSeleccionado == TipoEscenario.HIELO);
        pillDesierto.setSeleccionado(escenarioSeleccionado == TipoEscenario.DESIERTO);
        pillFuego.setSeleccionado(escenarioSeleccionado == TipoEscenario.FUEGO);

        if (escenarioSeleccionado == TipoEscenario.HIELO) {
            lblInfoEscenario.setText("Estación Criogénica • Reactor centro • 2 Rinzler (60 HP)");
        } else if (escenarioSeleccionado == TipoEscenario.DESIERTO) {
            lblInfoEscenario.setText("Dunas de Datos • Reactor noreste • 3 Rinzler (75 HP)");
        } else {
            lblInfoEscenario.setText("Caldera Volcánica • Reactor suroeste • 3 Rinzler (90 HP)");
        }
    }

    private void actualizarModoVisual() {
        pillExtraccion.setSeleccionado(modoSeleccionado == TipoModoJuego.EXTRACCION);
        pillSupervivencia.setSeleccionado(modoSeleccionado == TipoModoJuego.SUPERVIVENCIA);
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
        lblEstado.setForeground(TEXTO_SUAVE);
    }

    /**
     * Pastilla redondeada limpia para seleccionar Héroes y Modalidad de juego.
     */
    private static class PastillaOpcion extends JPanel {
        private final Color acento;
        private final JLabel lblTitulo;
        private final JLabel lblSub;
        private boolean seleccionado;

        PastillaOpcion(String titulo, String subtitulo, Color acento, Runnable onClick) {
            super(new GridLayout(2, 1, 0, 1));
            this.acento = acento;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

            lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
            lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblTitulo.setForeground(Color.WHITE);

            lblSub = new JLabel(subtitulo, SwingConstants.CENTER);
            lblSub.setFont(new Font("SansSerif", Font.PLAIN, 10));
            lblSub.setForeground(TEXTO_SUAVE);

            add(lblTitulo);
            add(lblSub);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (onClick != null) {
                        onClick.run();
                    }
                }
            });
        }

        void setSeleccionado(boolean sel) {
            this.seleccionado = sel;
            lblTitulo.setForeground(sel ? Color.WHITE : new Color(205, 222, 245));
            lblSub.setForeground(sel ? TEXTO_SUAVE : new Color(148, 175, 210));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (seleccionado) {
                g2.setColor(new Color(acento.getRed(), acento.getGreen(), acento.getBlue(), 52));
                g2.fillRoundRect(1, 1, w - 2, h - 2, 14, 14);
                g2.setColor(acento);
                g2.setStroke(new BasicStroke(2.0f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);
            } else {
                g2.setColor(new Color(4, 18, 59, 185));
                g2.fillRoundRect(1, 1, w - 2, h - 2, 14, 14);
                g2.setColor(new Color(255, 255, 255, 42));
                g2.setStroke(new BasicStroke(1.1f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Pastilla redondeada con mini-icono vectorial para cada escenario (Hielo, Desierto, Fuego).
     */
    private static class PastillaMapa extends JPanel {
        private final TipoEscenario escenario;
        private final Color acento;
        private final JLabel lblNombre;
        private final JLabel lblDif;
        private boolean seleccionado;

        PastillaMapa(TipoEscenario esc, String nombre, String dificultad, Color acento, Runnable onClick) {
            super(new BorderLayout(0, 2));
            this.escenario = esc;
            this.acento = acento;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

            JPanel filaSup = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
            filaSup.setOpaque(false);

            JPanel icono = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (escenario == TipoEscenario.HIELO) {
                        g2.setColor(CIAN_NEON);
                        Polygon rombo = new Polygon(new int[]{6, 11, 6, 1}, new int[]{1, 6, 11, 6}, 4);
                        g2.fillPolygon(rombo);
                    } else if (escenario == TipoEscenario.DESIERTO) {
                        g2.setColor(EstilosUI.ORO_NUCLEO);
                        g2.fillOval(2, 2, 8, 8);
                        g2.drawOval(1, 1, 10, 10);
                    } else {
                        g2.setColor(new Color(249, 115, 22));
                        Polygon llama = new Polygon(new int[]{6, 11, 9, 6, 3, 1}, new int[]{0, 7, 11, 12, 11, 7}, 6);
                        g2.fillPolygon(llama);
                        g2.setColor(new Color(253, 224, 71));
                        g2.fillOval(4, 6, 4, 4);
                    }
                    g2.dispose();
                }
            };
            icono.setOpaque(false);
            icono.setPreferredSize(new Dimension(12, 12));

            lblNombre = new JLabel(nombre);
            lblNombre.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblNombre.setForeground(Color.WHITE);

            filaSup.add(icono);
            filaSup.add(lblNombre);

            lblDif = new JLabel(dificultad, SwingConstants.CENTER);
            lblDif.setFont(new Font("SansSerif", Font.PLAIN, 10));
            lblDif.setForeground(acento);

            add(filaSup, BorderLayout.CENTER);
            add(lblDif, BorderLayout.SOUTH);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (onClick != null) {
                        onClick.run();
                    }
                }
            });
        }

        void setSeleccionado(boolean sel) {
            this.seleccionado = sel;
            lblNombre.setForeground(sel ? Color.WHITE : new Color(205, 222, 245));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (seleccionado) {
                g2.setColor(new Color(acento.getRed(), acento.getGreen(), acento.getBlue(), 50));
                g2.fillRoundRect(1, 1, w - 2, h - 2, 14, 14);
                g2.setColor(acento);
                g2.setStroke(new BasicStroke(2.0f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);
            } else {
                g2.setColor(new Color(4, 18, 59, 185));
                g2.fillRoundRect(1, 1, w - 2, h - 2, 14, 14);
                g2.setColor(new Color(255, 255, 255, 42));
                g2.setStroke(new BasicStroke(1.1f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Círculo luminoso para mostrar el color del aura seleccionado.
     */
    private static class PanelPuntoColor extends JPanel {
        private Color color;

        PanelPuntoColor(Color inicial) {
            this.color = inicial;
            setOpaque(false);
            setPreferredSize(new Dimension(24, 34));
        }

        void setColor(Color c) {
            this.color = c;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int d = 16;
            int x = (getWidth() - d) / 2;
            int y = (getHeight() - d) / 2;
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 85));
            g2.fillOval(x - 3, y - 3, d + 6, d + 6);
            g2.setColor(color);
            g2.fillOval(x, y, d, d);
            g2.setColor(new Color(255, 255, 255, 190));
            g2.drawOval(x, y, d, d);
            g2.dispose();
        }
    }

    private static class PanelVisorHeroe extends JPanel {
        private TipoHeroe heroe = TipoHeroe.TIRADOR;
        private int tick = 0;

        PanelVisorHeroe() {
            setOpaque(false);
            setPreferredSize(new Dimension(86, 98));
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
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(3, 11, 38));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.setColor(new Color(0, 240, 255, 85));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

            Color tema = EstilosUI.parsearColorHex(heroe.getColorTemaHex(), CIAN_NEON);
            int cx = getWidth() / 2;
            int base = getHeight() - 13;
            g2.setColor(new Color(tema.getRed(), tema.getGreen(), tema.getBlue(), 145));
            g2.drawOval(cx - 26, base - 5, 52, 10);

            int bob = (int) Math.round(Math.sin(tick * 0.22) * 2.5);
            BufferedImage sp = SpritesPixelArt.getSpriteHeroe(heroe);
            SpritesPixelArt.dibujarCentrado(g2, sp, cx, getHeight() / 2 - 4 + bob, 66);
            g2.dispose();
        }
    }
}
