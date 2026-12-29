package modelo.motor;

import modelo.modos.ResultadoVictoria;
import red.protocolo.EstadoJuegoDTO;

/**
 * Patrón Observer: permite desacoplar el {@link MotorJuego} de sus suscriptores
 * (el Servidor TCP que difunde el estado, la interfaz gráfica 2D o el logger de pruebas).
 */
public interface ObservadorPartida {

    /**
     * Notifica un nuevo snapshot del estado global del juego en cada tick.
     */
    void onEstadoActualizado(EstadoJuegoDTO estado);

    /**
     * Notifica un evento relevante de la partida (depósito, eliminación, cuenta regresiva, etc.).
     */
    void onEvento(String mensajeEvento);

    /**
     * Notifica la finalización de la partida junto con el resultado de victoria/derrota.
     */
    void onPartidaFinalizada(ResultadoVictoria resultado);
}
