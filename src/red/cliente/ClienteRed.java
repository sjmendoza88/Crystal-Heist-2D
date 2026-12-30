package red.cliente;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import modelo.entidades.Direccion;
import modelo.fabrica.TipoHeroe;
import modelo.mapa.TipoEscenario;
import modelo.modos.TipoModoJuego;
import red.protocolo.EstadoJuegoDTO;
import red.protocolo.Protocolo;

/**
 * Cliente TCP ligero que se conecta a {@link red.servidor.ServidorJuego},
 * envía las acciones del usuario y notifica los estados recibidos a sus observadores.
 */
public class ClienteRed {

    private Socket socket;
    private BufferedReader entrada;
    private PrintWriter salida;
    private Thread hiloEscucha;
    private volatile boolean conectado;
    private volatile int miJugadorId = -1;
    private volatile EstadoJuegoDTO ultimoEstado;
    private final List<ObservadorRed> observadores = new CopyOnWriteArrayList<>();

    public void agregarObservador(ObservadorRed obs) {
        if (obs != null && !observadores.contains(obs)) {
            observadores.add(obs);
        }
    }

    public void removerObservador(ObservadorRed obs) {
        observadores.remove(obs);
    }

    /**
     * Abre la conexión TCP con el servidor y envía el comando UNIRSE con los datos del jugador.
     */
    public void conectar(String host, int puerto, String nombreJugador,
                         TipoHeroe tipoHeroe, String colorHex) throws IOException {
        socket = new Socket(host, puerto);
        socket.setTcpNoDelay(true);
        entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        conectado = true;

        hiloEscucha = new Thread(this::bucleEscucha, "Hilo-Escucha-Cliente");
        hiloEscucha.setDaemon(true);
        hiloEscucha.start();

        String nombreLimpio = Protocolo.sanitizarCampo(nombreJugador);
        String colorLimpio = Protocolo.sanitizarCampo(colorHex);
        TipoHeroe tipoSeguro = (tipoHeroe != null) ? tipoHeroe : TipoHeroe.TIRADOR;
        enviar(Protocolo.CMD_UNIRSE + "|" + nombreLimpio + "|" + tipoSeguro.name() + "|" + colorLimpio);
    }

    private void bucleEscucha() {
        try {
            String linea;
            while (conectado && (linea = entrada.readLine()) != null) {
                procesarLineaServidor(linea);
            }
        } catch (IOException e) {
            if (conectado) {
                notificarDesconexion("Conexión perdida: " + e.getMessage());
            }
        } finally {
            conectado = false;
        }
    }

    private void procesarLineaServidor(String linea) {
        if (linea == null || linea.isEmpty()) {
            return;
        }
        int sep = linea.indexOf('|');
        String tipo = (sep >= 0) ? linea.substring(0, sep) : linea;
        String payload = (sep >= 0) ? linea.substring(sep + 1) : "";

        switch (tipo) {
            case Protocolo.MSG_BIENVENIDO: {
                String[] partes = payload.split("\\|", -1);
                if (partes.length >= 3) {
                    miJugadorId = Integer.parseInt(partes[0]);
                    String modo = partes[1];
                    int total = Integer.parseInt(partes[2]);
                    for (ObservadorRed obs : observadores) {
                        obs.onConectado(miJugadorId, modo, total);
                    }
                }
                break;
            }
            case Protocolo.MSG_ESTADO: {
                EstadoJuegoDTO dto = EstadoJuegoDTO.deserializar(payload);
                if (dto != null) {
                    ultimoEstado = dto;
                    for (ObservadorRed obs : observadores) {
                        obs.onEstadoRecibido(dto);
                    }
                }
                break;
            }
            case Protocolo.MSG_EVENTO: {
                for (ObservadorRed obs : observadores) {
                    obs.onEventoRecibido(payload);
                }
                break;
            }
            case Protocolo.MSG_FIN: {
                String[] partes = payload.split("\\|", 2);
                int ganadorId = partes.length >= 1 ? Integer.parseInt(partes[0]) : -1;
                String msg = partes.length >= 2 ? partes[1] : "Partida finalizada";
                for (ObservadorRed obs : observadores) {
                    obs.onFinPartidaRecibido(ganadorId, msg);
                }
                break;
            }
            case Protocolo.MSG_ERROR: {
                for (ObservadorRed obs : observadores) {
                    obs.onErrorRecibido(payload);
                }
                break;
            }
            default:
                break;
        }
    }

    public void enviarMovimiento(Direccion direccion) {
        if (direccion != null) {
            enviar(Protocolo.CMD_ACCION + "|MOVER|" + direccion.name());
        }
    }

    public void enviarDisparo() {
        enviar(Protocolo.CMD_ACCION + "|DISPARAR");
    }

    public void enviarHabilidadEspecial() {
        enviar(Protocolo.CMD_ACCION + "|HABILIDAD");
    }

    public void enviarConfigModo(TipoModoJuego modo) {
        if (modo != null) {
            enviar(Protocolo.CMD_CONFIG_MODO + "|" + modo.name());
        }
    }

    public void enviarConfigEscenario(TipoEscenario escenario) {
        if (escenario != null) {
            enviar(Protocolo.CMD_CONFIG_ESCENARIO + "|" + escenario.name());
        }
    }

    public void enviarIniciarPartida() {
        enviar(Protocolo.CMD_INICIAR);
    }

    public void enviarReiniciarPartida() {
        enviar(Protocolo.CMD_REINICIAR);
    }

    private synchronized void enviar(String linea) {
        if (conectado && salida != null) {
            salida.println(linea);
        }
    }

    public void desconectar() {
        if (!conectado) {
            return;
        }
        enviar(Protocolo.CMD_SALIR);
        conectado = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
        notificarDesconexion("Desconectado por el usuario.");
    }

    private void notificarDesconexion(String motivo) {
        for (ObservadorRed obs : observadores) {
            obs.onDesconectado(motivo);
        }
    }

    public boolean isConectado() {
        return conectado;
    }

    public int getMiJugadorId() {
        return miJugadorId;
    }

    public EstadoJuegoDTO getUltimoEstado() {
        return ultimoEstado;
    }
}
