package red.cliente;

import red.protocolo.EstadoJuegoDTO;

/**
 * Patrón Observer en el lado Cliente:
 * Desacopla la comunicación por Sockets TCP ({@link ClienteRed})
 * de la futura interfaz gráfica 2D y del HUD.
 */
public interface ObservadorRed {

    void onConectado(int jugadorId, String modoJuego, int jugadoresConectados);

    void onEstadoRecibido(EstadoJuegoDTO estado);

    void onEventoRecibido(String mensaje);

    void onFinPartidaRecibido(int ganadorId, String mensaje);

    void onErrorRecibido(String mensajeError);

    void onDesconectado(String motivo);
}
