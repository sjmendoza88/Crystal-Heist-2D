package modelo.ia;

import java.awt.Point;
import java.util.List;
import modelo.entidades.Direccion;
import modelo.entidades.Jugador;
import modelo.mapa.Mapa;

/**
 * Estado concreto de Patrullaje del Guardia IA.
 * Recorre puntos de patrulla mediante búsqueda de caminos (BFS) mientras escanea
 * jugadores dentro de su campo de visión o que emitan resplandor por cristales.
 */
public class EstadoPatrullaje implements EstadoGuardia {

    @Override
    public void actualizar(GuardiaIA guardia, Mapa mapa, List<Jugador> jugadores, double deltaTime) {
        if (guardia == null || mapa == null) {
            return;
        }

        // 1. Escanear si algún jugador es visible o detectable por resplandor
        Jugador detectado = guardia.detectarJugadorMasCercano(mapa, jugadores);
        if (detectado != null) {
            guardia.cambiarEstado(new EstadoPersecucion(detectado));
            return;
        }

        // 2. Continuar patrullaje por los waypoints asignados
        Point destino = guardia.obtenerWaypointActual();
        if (destino == null) {
            return;
        }

        if (guardia.getCeldaX() == destino.x && guardia.getCeldaY() == destino.y) {
            guardia.avanzarSiguienteWaypoint();
            destino = guardia.obtenerWaypointActual();
        }

        if (destino == null) {
            return;
        }

        Direccion paso = guardia.getEstrategiaRuta().calcularSiguientePaso(
                mapa,
                guardia.getCeldaX(),
                guardia.getCeldaY(),
                destino.x,
                destino.y
        );

        if (paso != null) {
            guardia.moverEnDireccion(paso, mapa, getMultiplicadorVelocidad());
        } else {
            // Si la ruta actual fue bloqueada (por ej. una trampa), avanzar al siguiente waypoint
            guardia.avanzarSiguienteWaypoint();
        }
    }

    @Override
    public String getNombreEstado() {
        return "PATRULLAJE";
    }

    @Override
    public double getMultiplicadorVelocidad() {
        return 1.0;
    }
}
