package vista;

import controlador.ControladorJuego;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import modelo.fabrica.TipoHeroe;
import modelo.mapa.TipoEscenario;
import modelo.modos.TipoModoJuego;
import red.protocolo.EstadoJuegoDTO;

/**
 * Ventana principal de Crystal Heist 2D.
 * Alterna mediante CardLayout entre el menú de inicio/conexión y la partida 2D con HUD.
 */
public class VentanaPrincipal extends JFrame implements ControladorJuego.VistaListener {

    private static final String CARD_BIENVENIDA = "BIENVENIDA";
    private static final String CARD_MENU = "MENU";
    private static final String CARD_JUEGO = "JUEGO";

    private final CardLayout cardLayout;
    private final JPanel contenedorPrincipal;
    private final PanelBienvenida panelBienvenida;
    private final PanelMenuInicio panelMenu;
    private final PanelBarraSuperiorHUD panelBarraSuperior;
    private final PanelJuego2D panelJuego2D;
    private final PanelHUD panelHUD;
    private final ControladorJuego controlador;

    private boolean enPantallaBienvenida = true;
    private boolean enPantallaJuego = false;
    private boolean desconexionVoluntaria = false;

    public VentanaPrincipal() {
        super("Crystal Heist 2D — Cliente-Servidor POO");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBackground(EstilosUI.FONDO_OSCURO);

        this.controlador = new ControladorJuego(this);
        this.cardLayout = new CardLayout();
        this.contenedorPrincipal = new JPanel(cardLayout);
        this.contenedorPrincipal.setBackground(EstilosUI.FONDO_OSCURO);

        this.panelBienvenida = new PanelBienvenida(this::mostrarMenuPrincipal);

        this.panelMenu = new PanelMenuInicio(new PanelMenuInicio.AccionesMenu() {
            @Override
            public void onCrearSala(int puerto, TipoModoJuego modo, TipoEscenario escenario,
                                    String nombre, TipoHeroe heroe, String colorHex) {
                desconexionVoluntaria = false;
                controlador.crearSalaYConectar(puerto, modo, escenario, nombre, heroe, colorHex);
            }

            @Override
            public void onUnirseSala(String host, int puerto, String nombre, TipoHeroe heroe, String colorHex) {
                desconexionVoluntaria = false;
                controlador.unirseASala(host, puerto, nombre, heroe, colorHex);
            }

            @Override
            public void onVerInstrucciones() {
                enPantallaBienvenida = true;
                enPantallaJuego = false;
                cardLayout.show(contenedorPrincipal, CARD_BIENVENIDA);
            }
        });

        this.panelBarraSuperior = new PanelBarraSuperiorHUD();
        this.panelJuego2D = new PanelJuego2D();
        this.panelHUD = new PanelHUD(new PanelHUD.AccionesHUD() {
            @Override
            public void onIniciarPartida() {
                controlador.solicitarIniciarPartida();
                panelJuego2D.requestFocusInWindow();
            }

            @Override
            public void onReiniciarPartida() {
                controlador.solicitarReiniciarPartida();
                panelJuego2D.requestFocusInWindow();
            }

            @Override
            public void onVolverMenu() {
                volverAlMenu("Saliste de la sala.");
            }
        });

        JPanel panelPartida = new JPanel(new BorderLayout());
        panelPartida.setBackground(EstilosUI.FONDO_OSCURO);
        panelPartida.add(panelBarraSuperior, BorderLayout.NORTH);
        panelPartida.add(panelJuego2D, BorderLayout.CENTER);
        panelPartida.add(panelHUD, BorderLayout.EAST);

        contenedorPrincipal.add(panelBienvenida, CARD_BIENVENIDA);
        contenedorPrincipal.add(panelMenu, CARD_MENU);
        contenedorPrincipal.add(panelPartida, CARD_JUEGO);
        setContentPane(contenedorPrincipal);
        cardLayout.show(contenedorPrincipal, CARD_BIENVENIDA);

        configurarTecladoGlobal();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controlador.cerrarRecursos();
            }

            @Override
            public void windowLostFocus(WindowEvent e) {
                controlador.limpiarTeclas();
            }
        });

        pack();
        setMinimumSize(getPreferredSize());
        setLocationRelativeTo(null);
    }

    /**
     * Captura las teclas del juego de forma global mientras se está en la pantalla
     * de partida para evitar que algún botón del HUD robe el foco del teclado.
     */
    private void configurarTecladoGlobal() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(new KeyEventDispatcher() {
            @Override
            public boolean dispatchKeyEvent(KeyEvent e) {
                if (!isActive()) {
                    return false;
                }
                if (enPantallaBienvenida && e.getID() == KeyEvent.KEY_PRESSED
                        && (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE)) {
                    mostrarMenuPrincipal();
                    return true;
                }
                if (!enPantallaJuego) {
                    return false;
                }
                if (e.getID() == KeyEvent.KEY_PRESSED) {
                    controlador.teclaPresionada(e.getKeyCode());
                } else if (e.getID() == KeyEvent.KEY_RELEASED) {
                    controlador.teclaSoltada(e.getKeyCode());
                }
                return false;
            }
        });
    }

    private void mostrarMenuPrincipal() {
        enPantallaBienvenida = false;
        enPantallaJuego = false;
        cardLayout.show(contenedorPrincipal, CARD_MENU);
    }

    private void volverAlMenu(String mensaje) {
        desconexionVoluntaria = true;
        enPantallaJuego = false;
        controlador.desconectarTodo();
        panelHUD.limpiarEventos();
        panelMenu.mostrarMensajeInfo(mensaje);
        setTitle("Crystal Heist 2D — Cliente-Servidor POO");
        cardLayout.show(contenedorPrincipal, CARD_MENU);
    }

    // --- Implementación de ControladorJuego.VistaListener ---

    @Override
    public void onConexionExitosa(int jugadorId, String modoJuego, boolean esHost) {
        enPantallaBienvenida = false;
        enPantallaJuego = true;
        panelHUD.limpiarEventos();
        panelHUD.agregarEvento("Conectado como P" + jugadorId + (esHost ? " (Host)" : " (Cliente)"));
        setTitle("Crystal Heist 2D — Jugador P" + jugadorId + (esHost ? " [HOST]" : "") + " | " + modoJuego);
        cardLayout.show(contenedorPrincipal, CARD_JUEGO);
        panelJuego2D.requestFocusInWindow();
    }

    @Override
    public void onActualizarEstado(EstadoJuegoDTO estado) {
        int miId = controlador.getMiJugadorId();
        panelBarraSuperior.actualizarEstado(estado, miId);
        panelJuego2D.actualizarEstado(estado, miId);
        panelHUD.actualizarEstado(estado, miId);
    }

    @Override
    public void onNuevoEvento(String mensaje) {
        panelHUD.agregarEvento(mensaje);
    }

    @Override
    public void onFinPartida(int ganadorId, String mensaje) {
        panelHUD.agregarEvento("FIN: " + mensaje);
    }

    @Override
    public void onError(String mensajeError) {
        if (!enPantallaJuego) {
            panelMenu.mostrarMensajeError(mensajeError);
        } else {
            panelHUD.agregarEvento("ERROR: " + mensajeError);
            JOptionPane.showMessageDialog(this, mensajeError, "Crystal Heist 2D", JOptionPane.WARNING_MESSAGE);
        }
    }

    @Override
    public void onDesconexion(String motivo) {
        if (desconexionVoluntaria) {
            return;
        }
        if (enPantallaJuego) {
            enPantallaJuego = false;
            panelMenu.mostrarMensajeError("Desconectado: " + motivo);
            setTitle("Crystal Heist 2D — Cliente-Servidor POO");
            cardLayout.show(contenedorPrincipal, CARD_MENU);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}
