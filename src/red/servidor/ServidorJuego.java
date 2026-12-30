package red.servidor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import modelo.entidades.Jugador;
import modelo.fabrica.TipoHeroe;
import modelo.mapa.TipoEscenario;
import modelo.modos.ResultadoVictoria;
import modelo.modos.TipoModoJuego;
import modelo.motor.MotorJuego;
import modelo.motor.ObservadorPartida;
import red.protocolo.EstadoJuegoDTO;
import red.protocolo.Protocolo;

/**
 * Servidor TCP multihilo autoritativo de Crystal Heist 2D.
 * Gestiona hasta 3 conexiones simultáneas, ejecuta el Game Loop a 20 TPS
 * y difunde el estado global mediante el patrón Observer ({@link ObservadorPartida}).
 */
public class ServidorJuego implements ObservadorPartida {

    private final int puertoConfigurado;
    private final MotorJuego motor;
    private final List<ManejadorCliente> clientes;
    private final boolean autoIniciarConTres;

    private ServerSocket serverSocket;
    private Thread hiloAceptacion;
    private Thread hiloGameLoop;
    private volatile boolean ejecutando;
    private volatile boolean silencioso;

    public ServidorJuego() {
        this(Protocolo.PUERTO_DEFECTO, TipoModoJuego.EXTRACCION, TipoEscenario.HIELO, true);
    }

    public ServidorJuego(int puerto, TipoModoJuego modoInicial, boolean autoIniciarConTres) {
        this(puerto, modoInicial, TipoEscenario.HIELO, autoIniciarConTres);
    }

    public ServidorJuego(int puerto, TipoModoJuego modoInicial, TipoEscenario escenarioInicial, boolean autoIniciarConTres) {
        this.puertoConfigurado = puerto;
        this.motor = new MotorJuego(modoInicial, escenarioInicial);
        this.motor.agregarObservador(this);
        this.clientes = new CopyOnWriteArrayList<>();
        this.autoIniciarConTres = autoIniciarConTres;
        this.ejecutando = false;
        this.silencioso = false;
    }

    /**
     * Inicia el ServerSocket, el hilo de aceptación de clientes y el Game Loop a 20 TPS.
     */
    public void iniciar() throws IOException {
        if (ejecutando) {
            return;
        }
        serverSocket = new ServerSocket(puertoConfigurado);
        ejecutando = true;
        registrarLog("Servidor Crystal Heist 2D escuchando en puerto " + getPuertoLocal()
                + " | Modo: " + motor.getEstrategiaVictoria().getTipoModo().getNombreMostrar());

        hiloAceptacion = new Thread(this::bucleAceptacion, "Hilo-Aceptacion-TCP");
        hiloAceptacion.start();

        hiloGameLoop = new Thread(this::bucleJuego, "Hilo-GameLoop-Servidor");
        hiloGameLoop.start();
    }

    private void bucleAceptacion() {
        while (ejecutando) {
            try {
                Socket socketCliente = serverSocket.accept();
                ManejadorCliente manejador = new ManejadorCliente(socketCliente, this);
                clientes.add(manejador);
                Thread hiloCliente = new Thread(manejador, "Hilo-Cliente-" + clientes.size());
                hiloCliente.setDaemon(true);
                hiloCliente.start();
                registrarLog("Nueva conexión TCP desde " + socketCliente.getRemoteSocketAddress());
            } catch (IOException e) {
                if (ejecutando) {
                    registrarLog("Error aceptando conexión: " + e.getMessage());
                }
            }
        }
    }

    private void bucleJuego() {
        final long intervaloMs = 1000L / Protocolo.TICKS_POR_SEGUNDO;
        final double deltaSegundos = 1.0 / Protocolo.TICKS_POR_SEGUNDO;

        while (ejecutando) {
            long inicio = System.currentTimeMillis();
            if (motor.isEnCurso()) {
                motor.actualizarTick(deltaSegundos);
            }
            long transcurrido = System.currentTimeMillis() - inicio;
            long espera = intervaloMs - transcurrido;
            if (espera > 0) {
                try {
                    Thread.sleep(espera);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    synchronized Jugador registrarClienteComoJugador(ManejadorCliente cliente, String nombre,
                                                     TipoHeroe tipoHeroe, String colorHex) {
        Jugador jugador = motor.registrarJugador(nombre, tipoHeroe, colorHex);
        if (jugador == null) {
            return null;
        }
        registrarLog("Jugador registrado: P" + jugador.getId() + " - " + jugador.getNombre()
                + " (" + tipoHeroe.name() + ")");

        if (autoIniciarConTres && motor.getJugadores().size() >= MotorJuego.MAX_JUGADORES && !motor.isEnCurso()) {
            motor.iniciarPartida();
        }
        return jugador;
    }

    public synchronized void cambiarModoJuego(TipoModoJuego modo) {
        if (!motor.isEnCurso()) {
            motor.configurarModo(modo);
            motor.reiniciarEntorno();
            difundir(Protocolo.MSG_EVENTO + "|Modo cambiado a " + modo.getNombreMostrar());
            difundir(Protocolo.MSG_ESTADO + "|" + motor.construirEstadoDTO().serializar());
        }
    }

    public synchronized void cambiarEscenario(TipoEscenario escenario) {
        if (!motor.isEnCurso()) {
            motor.configurarEscenario(escenario);
            motor.reiniciarEntorno();
            difundir(Protocolo.MSG_EVENTO + "|Escenario cambiado a " + escenario.getNombreMostrar());
            difundir(Protocolo.MSG_ESTADO + "|" + motor.construirEstadoDTO().serializar());
        }
    }

    public synchronized void iniciarPartidaManual() {
        if (!motor.isEnCurso() && !motor.getJugadores().isEmpty()) {
            motor.iniciarPartida();
            difundir(Protocolo.MSG_ESTADO + "|" + motor.construirEstadoDTO().serializar());
        }
    }

    public synchronized void reiniciarPartida() {
        motor.reiniciarEntorno();
        motor.iniciarPartida();
        difundir(Protocolo.MSG_ESTADO + "|" + motor.construirEstadoDTO().serializar());
    }

    void desconectarCliente(ManejadorCliente cliente) {
        clientes.remove(cliente);
        if (cliente.getJugadorId() != -1) {
            motor.removerJugador(cliente.getJugadorId());
            difundir(Protocolo.MSG_ESTADO + "|" + motor.construirEstadoDTO().serializar());
        }
    }

    public void difundir(String mensaje) {
        for (ManejadorCliente c : clientes) {
            if (c.isConectado()) {
                c.enviar(mensaje);
            }
        }
    }

    @Override
    public void onEstadoActualizado(EstadoJuegoDTO estado) {
        difundir(Protocolo.MSG_ESTADO + "|" + estado.serializar());
    }

    @Override
    public void onEvento(String mensajeEvento) {
        registrarLog("[EVENTO] " + mensajeEvento);
        difundir(Protocolo.MSG_EVENTO + "|" + Protocolo.sanitizarCampo(mensajeEvento));
    }

    @Override
    public void onPartidaFinalizada(ResultadoVictoria resultado) {
        registrarLog("[FIN] " + resultado.getMensaje());
        difundir(Protocolo.MSG_FIN + "|" + resultado.getGanadorId() + "|"
                + Protocolo.sanitizarCampo(resultado.getMensaje()));
    }

    public void detener() {
        ejecutando = false;
        for (ManejadorCliente c : clientes) {
            c.cerrar();
        }
        clientes.clear();
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {
        }
        if (hiloGameLoop != null) {
            hiloGameLoop.interrupt();
        }
        registrarLog("Servidor Crystal Heist 2D detenido.");
    }

    void registrarLog(String mensaje) {
        if (!silencioso) {
            System.out.println("[SERVIDOR] " + mensaje);
        }
    }

    public void setSilencioso(boolean silencioso) {
        this.silencioso = silencioso;
    }

    public int getPuertoLocal() {
        return (serverSocket != null) ? serverSocket.getLocalPort() : puertoConfigurado;
    }

    public MotorJuego getMotor() {
        return motor;
    }

    public boolean isEjecutando() {
        return ejecutando;
    }

    public static void main(String[] args) {
        int puerto = Protocolo.PUERTO_DEFECTO;
        TipoModoJuego modo = TipoModoJuego.EXTRACCION;
        if (args.length >= 1) {
            try {
                puerto = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
            }
        }
        if (args.length >= 2) {
            modo = TipoModoJuego.desdeTexto(args[1]);
        }

        ServidorJuego servidor = new ServidorJuego(puerto, modo, true);
        try {
            servidor.iniciar();
            System.out.println("Presiona Ctrl+C para detener el servidor...");
        } catch (IOException e) {
            System.err.println("No se pudo iniciar el servidor en el puerto " + puerto + ": " + e.getMessage());
        }
    }
}
