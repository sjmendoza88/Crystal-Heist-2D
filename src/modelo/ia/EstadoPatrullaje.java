package modelo.ia;

import java.awt.Point;
import java.util.List;
import modelo.entidades.Direccion;
import modelo.entidades.Jugador;
import modelo.mapa.Mapa;

/**
 * Estado concreto de Patrullaje del Guardia IA Rinzler.
 * Recorre waypoints evitando los Portales de Escape (Zonas Seguras) y escanea
 * jugadores visibles o brillantes que estén fuera de zona segura.
 */
public class EstadoPatrullaje implements EstadoGuardia {

    @Override
    public void actualizar(GuardiaIA guardia, Mapa mapa, List<Jugador> jugadores, double deltaTime) {
        if (guardia == null || mapa == null || !guardia.isVivo()) {
            return;
        }

        Jugador detectado = guardia.detectarJugadorMasCercano(mapa, jugadores);
        if (detectado != null) {
            guardia.cambiarEstado(new EstadoPersecucion(detectado));
            return;
        }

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

        Direccion paso = guardia.calcularPasoSeguro(mapa, destino.x, destino.y);
        if (paso != null) {
            guardia.moverEnDireccion(paso, mapa, getMultiplicadorVelocidad());
        } else {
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
