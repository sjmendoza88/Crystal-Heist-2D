package red.servidor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import modelo.entidades.Direccion;
import modelo.entidades.Jugador;
import modelo.fabrica.TipoHeroe;
import modelo.mapa.TipoEscenario;
import modelo.modos.TipoModoJuego;
import modelo.motor.AccionJugador;
import red.protocolo.Protocolo;

/**
 * Hilo dedicado a gestionar la comunicación TCP de un cliente conectado al servidor.
 */
public class ManejadorCliente implements Runnable {

    private final Socket socket;
    private final ServidorJuego servidor;
    private BufferedReader entrada;
    private PrintWriter salida;
    private volatile boolean conectado;
    private int jugadorId = -1;

    public ManejadorCliente(Socket socket, ServidorJuego servidor) {
        this.socket = socket;
        this.servidor = servidor;
        this.conectado = true;
    }

    @Override
    public void run() {
        try {
            socket.setTcpNoDelay(true);
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            String linea;
            while (conectado && (linea = entrada.readLine()) != null) {
                procesarMensaje(linea.trim());
            }
        } catch (IOException e) {
            if (conectado) {
                servidor.registrarLog("Cliente desconectado (P" + jugadorId + "): " + e.getMessage());
            }
        } finally {
            cerrar();
            servidor.desconectarCliente(this);
        }
    }

    private void procesarMensaje(String linea) {
        if (linea.isEmpty()) {
            return;
        }
        String[] partes = linea.split("\\|", -1);
        String comando = partes[0].toUpperCase();

        switch (comando) {
            case Protocolo.CMD_UNIRSE:
                procesarUnion(partes);
                break;
            case Protocolo.CMD_ACCION:
                procesarAccion(partes);
                break;
            case Protocolo.CMD_CONFIG_MODO:
                if (partes.length >= 2) {
                    TipoModoJuego modo = TipoModoJuego.desdeTexto(partes[1]);
                    servidor.cambiarModoJuego(modo);
                }
                break;
            case Protocolo.CMD_CONFIG_ESCENARIO:
                if (partes.length >= 2) {
                    TipoEscenario esc = TipoEscenario.desdeTexto(partes[1]);
                    servidor.cambiarEscenario(esc);
                }
                break;
            case Protocolo.CMD_INICIAR:
                servidor.iniciarPartidaManual();
                break;
            case Protocolo.CMD_REINICIAR:
                servidor.reiniciarPartida();
                break;
            case Protocolo.CMD_SALIR:
                conectado = false;
                break;
            default:
                enviar(Protocolo.MSG_ERROR + "|Comando desconocido: " + comando);
                break;
        }
    }

    private void procesarUnion(String[] partes) {
        if (jugadorId != -1) {
            return;
        }
        String nombre = (partes.length >= 2 && !partes[1].trim().isEmpty()) ? partes[1].trim() : "Jugador";
        TipoHeroe tipo = (partes.length >= 3) ? TipoHeroe.desdeTexto(partes[2]) : TipoHeroe.TIRADOR;
        String colorHex = (partes.length >= 4) ? partes[3].trim() : "";

        Jugador registrado = servidor.registrarClienteComoJugador(this, nombre, tipo, colorHex);
        if (registrado == null) {
            enviar(Protocolo.MSG_ERROR + "|La sala está llena (máximo 3 jugadores).");
            conectado = false;
            return;
        }

        this.jugadorId = registrado.getId();
        enviar(Protocolo.MSG_BIENVENIDO + "|" + jugadorId + "|"
                + servidor.getMotor().getEstrategiaVictoria().getTipoModo().name() + "|"
                + servidor.getMotor().getJugadores().size());

        // Enviar inmediatamente un snapshot del estado actual (lobby o partida en curso)
        enviar(Protocolo.MSG_ESTADO + "|" + servidor.getMotor().construirEstadoDTO().serializar());
    }

    private void procesarAccion(String[] partes) {
        if (jugadorId == -1 || partes.length < 2) {
            return;
        }
        String tipoAccion = partes[1].toUpperCase();
        if ("MOVER".equals(tipoAccion) && partes.length >= 3) {
            Direccion dir = parsearDireccion(partes[2]);
            if (dir != null) {
                servidor.getMotor().encolarAccion(
                        new AccionJugador(jugadorId, AccionJugador.TipoAccion.MOVER, dir));
            }
        } else if ("DISPARAR".equals(tipoAccion)) {
            servidor.getMotor().encolarAccion(
                    new AccionJugador(jugadorId, AccionJugador.TipoAccion.DISPARAR, null));
        } else if ("HABILIDAD".equals(tipoAccion)) {
            servidor.getMotor().encolarAccion(
                    new AccionJugador(jugadorId, AccionJugador.TipoAccion.HABILIDAD, null));
        }
    }

    private Direccion parsearDireccion(String texto) {
        if (texto == null) {
            return null;
        }
        try {
            return Direccion.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public synchronized void enviar(String mensaje) {
        if (conectado && salida != null) {
            salida.println(mensaje);
        }
    }

    public void cerrar() {
        conectado = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
    }

    public int getJugadorId() {
        return jugadorId;
    }

    public boolean isConectado() {
        return conectado;
    }
}
