package red.protocolo;

/**
 * Constantes y utilidades del protocolo de mensajes de texto sobre TCP
 * entre el Cliente y el Servidor de Crystal Heist 2D.
 */
public final class Protocolo {

    public static final int PUERTO_DEFECTO = 5555;
    public static final int TICKS_POR_SEGUNDO = 20;

    // Comandos Cliente -> Servidor
    public static final String CMD_UNIRSE = "UNIRSE";
    public static final String CMD_ACCION = "ACCION";
    public static final String CMD_CONFIG_MODO = "CONFIG_MODO";
    public static final String CMD_CONFIG_ESCENARIO = "CONFIG_ESCENARIO";
    public static final String CMD_INICIAR = "INICIAR_PARTIDA";
    public static final String CMD_REINICIAR = "REINICIAR_PARTIDA";
    public static final String CMD_SALIR = "SALIR";

    // Mensajes Servidor -> Cliente
    public static final String MSG_BIENVENIDO = "BIENVENIDO";
    public static final String MSG_ESTADO = "ESTADO";
    public static final String MSG_EVENTO = "EVENTO";
    public static final String MSG_FIN = "FIN";
    public static final String MSG_ERROR = "ERROR";

    private Protocolo() {
    }

    public static String sanitizarCampo(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("|", " ").replace("\n", " ").replace("\r", " ").trim();
    }
}
