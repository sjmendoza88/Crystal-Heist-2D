package modelo.modos;

import java.util.List;
import modelo.entidades.Jugador;

/**
 * Patrón Strategy (y Principio Open/Closed + Inversión de Dependencias):
 * Define el contrato para evaluar las condiciones de victoria de la partida
 * según la modalidad configurada al inicio de la sesión.
 */
public interface EstrategiaVictoria {

    /**
     * Reinicia contadores y temporizadores para una nueva partida.
     */
    void reiniciar();

    /**
     * Registra cristales depositados por un jugador en su Zona de Escape.
     */
    void registrarDeposito(Jugador jugador, int cantidad);

    /**
     * Notifica que un jugador ha sido eliminado (relevante para la cuenta regresiva final).
     */
    void registrarMuerteJugador(Jugador jugador);

    /**
     * Registra daño recibido por el Núcleo de Energía central (Modo Supervivencia).
     */
    void registrarDanioNucleo(int cantidad);

    /**
     * Evalúa el progreso del modo de juego en el tick actual.
     */
    ResultadoVictoria evaluar(List<Jugador> jugadores, double deltaTime);

    TipoModoJuego getTipoModo();

    int getCristalesDepositados(int jugadorId);

    int getCristalesObjetivo();

    int getCristalesTotalesEquipo();
}
