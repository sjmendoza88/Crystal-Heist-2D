package modelo.ia;

import java.util.List;
import modelo.entidades.Jugador;
import modelo.mapa.Mapa;

/**
 * Patrón State para el comportamiento autónomo de los Guardias de Seguridad IA.
 * Permite alternar limpiamente entre "Patrullaje" y "Persecución".
 */
public interface EstadoGuardia {

    /**
     * Ejecuta un tick de comportamiento del guardia en este estado.
     *
     * @param guardia   Instancia del guardia controlado.
     * @param mapa      Mapa actual del laberinto.
     * @param jugadores Lista de jugadores en la partida.
     * @param deltaTime Tiempo transcurrido en segundos desde el último tick.
     */
    void actualizar(GuardiaIA guardia, Mapa mapa, List<Jugador> jugadores, double deltaTime);

    /**
     * Nombre legible del estado ("PATRULLAJE" o "PERSECUCION").
     */
    String getNombreEstado();

    /**
     * Multiplicador de velocidad asociado al estado actual.
     */
    double getMultiplicadorVelocidad();
}
