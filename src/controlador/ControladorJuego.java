package controlador;

import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import modelo.entidades.Direccion;
import modelo.fabrica.TipoHeroe;
import modelo.mapa.TipoEscenario;
import modelo.modos.TipoModoJuego;
import red.cliente.ClienteRed;
import red.cliente.ObservadorRed;
import red.protocolo.EstadoJuegoDTO;
import red.servidor.ServidorJuego;

/**
 * Controlador MVC del cliente gráfico de Crystal Heist 2D.
 * Coordina la conexión TCP ({@link ClienteRed}), un servidor embebido opcional
 * cuando el usuario actúa como Host, y la captura continua de teclado (20 Hz).
 */
public class ControladorJuego implements ObservadorRed {

    public interface VistaListener {
        void onConexionExitosa(int jugadorId, String modoJuego, boolean esHost);
        void onActualizarEstado(EstadoJuegoDTO estado);
        void onNuevoEvento(String mensaje);
        void onFinPartida(int ganadorId, String mensaje);
        void onError(String mensajeError);
        void onDesconexion(String motivo);
    }

    private final VistaListener vistaListener;
    private ClienteRed clienteRed;
    private ServidorJuego servidorEmbebido;
    private boolean esHost;

    private final Set<Integer> teclasPresionadas;
    private final Timer temporizadorInput;
    private volatile boolean partidaEnCurso;

    public ControladorJuego(VistaListener vistaListener) {
        this.vistaListener = vistaListener;
        this.teclasPresionadas = Collections.synchronizedSet(new HashSet<>());
        this.partidaEnCurso = false;
        this.esHost = false;

        // 50 ms = 20 Hz, sincronizado con el tick rate del servidor
        this.temporizadorInput = new Timer(50, e -> enviarMovimientoContinuo());
        this.temporizadorInput.start();
    }

    /**
     * Inicia un servidor local TCP en el puerto y escenario indicados y conecta al jugador como Host.
     */
    public void crearSalaYConectar(int puerto, TipoModoJuego modo, TipoEscenario escenario,
                                   String nombre, TipoHeroe tipoHeroe, String colorHex) {
        desconectarTodo();
        try {
            servidorEmbebido = new ServidorJuego(puerto, modo, escenario, true);
            servidorEmbebido.iniciar();
            esHost = true;
            conectarCliente("127.0.0.1", servidorEmbebido.getPuertoLocal(), nombre, tipoHeroe, colorHex);
        } catch (IOException e) {
            detenerServidorEmbebido();
            esHost = false;
            notificarError("No se pudo crear la sala en el puerto " + puerto + ": " + e.getMessage());
        }
    }

    /**
     * Conecta como cliente a un servidor ya existente (local o en red LAN).
     */
    public void unirseASala(String host, int puerto, String nombre,
                            TipoHeroe tipoHeroe, String colorHex) {
        desconectarTodo();
        esHost = false;
        conectarCliente(host, puerto, nombre, tipoHeroe, colorHex);
    }

    private void conectarCliente(String host, int puerto, String nombre,
                                 TipoHeroe tipoHeroe, String colorHex) {
        try {
            clienteRed = new ClienteRed();
            clienteRed.agregarObservador(this);
            clienteRed.conectar(host, puerto, nombre, tipoHeroe, colorHex);
        } catch (IOException e) {
            notificarError("No se pudo conectar a " + host + ":" + puerto + " (" + e.getMessage() + ")");
            desconectarTodo();
        }
    }

    public void solicitarIniciarPartida() {
        if (clienteRed != null && clienteRed.isConectado()) {
            clienteRed.enviarIniciarPartida();
        }
    }

    public void solicitarReiniciarPartida() {
        if (clienteRed != null && clienteRed.isConectado()) {
            clienteRed.enviarReiniciarPartida();
        }
    }

    public void solicitarCambioModo(TipoModoJuego modo) {
        if (clienteRed != null && clienteRed.isConectado() && modo != null) {
            clienteRed.enviarConfigModo(modo);
        }
    }

    public void teclaPresionada(int keyCode) {
        teclasPresionadas.add(keyCode);

        if (clienteRed == null || !clienteRed.isConectado()) {
            return;
        }

        if (keyCode == KeyEvent.VK_SPACE || keyCode == KeyEvent.VK_J) {
            clienteRed.enviarDisparo();
        } else if (keyCode == KeyEvent.VK_E || keyCode == KeyEvent.VK_K || keyCode == KeyEvent.VK_SHIFT) {
            clienteRed.enviarHabilidadEspecial();
        } else if (keyCode == KeyEvent.VK_F2) {
            solicitarIniciarPartida();
        }
    }

    public void teclaSoltada(int keyCode) {
        teclasPresionadas.remove(keyCode);
    }

    public void limpiarTeclas() {
        teclasPresionadas.clear();
    }

    private void enviarMovimientoContinuo() {
        if (!partidaEnCurso || clienteRed == null || !clienteRed.isConectado()) {
            return;
        }

        Direccion dir = resolverDireccionTeclado();
        if (dir != null) {
            clienteRed.enviarMovimiento(dir);
        }
    }

    private Direccion resolverDireccionTeclado() {
        if (teclasPresionadas.contains(KeyEvent.VK_W) || teclasPresionadas.contains(KeyEvent.VK_UP)) {
            return Direccion.ARRIBA;
        }
        if (teclasPresionadas.contains(KeyEvent.VK_S) || teclasPresionadas.contains(KeyEvent.VK_DOWN)) {
            return Direccion.ABAJO;
        }
        if (teclasPresionadas.contains(KeyEvent.VK_A) || teclasPresionadas.contains(KeyEvent.VK_LEFT)) {
            return Direccion.IZQUIERDA;
        }
        if (teclasPresionadas.contains(KeyEvent.VK_D) || teclasPresionadas.contains(KeyEvent.VK_RIGHT)) {
            return Direccion.DERECHA;
        }
        return null;
    }

    public void desconectarTodo() {
        partidaEnCurso = false;
        teclasPresionadas.clear();
        if (clienteRed != null) {
            clienteRed.removerObservador(this);
            clienteRed.desconectar();
            clienteRed = null;
        }
        detenerServidorEmbebido();
        esHost = false;
    }

    public void cerrarRecursos() {
        temporizadorInput.stop();
        desconectarTodo();
    }

    private void detenerServidorEmbebido() {
        if (servidorEmbebido != null) {
            servidorEmbebido.detener();
            servidorEmbebido = null;
        }
    }

    public int getMiJugadorId() {
        return (clienteRed != null) ? clienteRed.getMiJugadorId() : -1;
    }

    public boolean isEsHost() {
        return esHost;
    }

    // --- ObservadorRed (redirige al hilo EDT de Swing) ---

    @Override
    public void onConectado(int jugadorId, String modoJuego, int jugadoresConectados) {
        SwingUtilities.invokeLater(() -> {
            if (vistaListener != null) {
                vistaListener.onConexionExitosa(jugadorId, modoJuego, esHost);
            }
        });
    }

    @Override
    public void onEstadoRecibido(EstadoJuegoDTO estado) {
        this.partidaEnCurso = (estado != null && estado.enCurso && !estado.terminado);
        SwingUtilities.invokeLater(() -> {
            if (vistaListener != null) {
                vistaListener.onActualizarEstado(estado);
            }
        });
    }

    @Override
    public void onEventoRecibido(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            if (vistaListener != null) {
                vistaListener.onNuevoEvento(mensaje);
            }
        });
    }

    @Override
    public void onFinPartidaRecibido(int ganadorId, String mensaje) {
        this.partidaEnCurso = false;
        SwingUtilities.invokeLater(() -> {
            if (vistaListener != null) {
                vistaListener.onFinPartida(ganadorId, mensaje);
            }
        });
    }

    @Override
    public void onErrorRecibido(String mensajeError) {
        notificarError(mensajeError);
    }

    @Override
    public void onDesconectado(String motivo) {
        this.partidaEnCurso = false;
        SwingUtilities.invokeLater(() -> {
            if (vistaListener != null) {
                vistaListener.onDesconexion(motivo);
            }
        });
    }

    private void notificarError(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            if (vistaListener != null) {
                vistaListener.onError(mensaje);
            }
        });
    }
}
