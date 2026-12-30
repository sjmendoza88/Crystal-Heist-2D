package modelo.ia;

import java.util.List;
import modelo.entidades.Direccion;
import modelo.entidades.Jugador;
import modelo.mapa.Mapa;

/**
 * Estado concreto de Persecución del Guardia IA Rinzler.
 * Incrementa moderadamente la velocidad (1.25x), persigue al objetivo por BFS
 * y abandona inmediatamente la persecución si el jugador entra en una Zona Segura (Portal P1/P2/P3),
 * usa Camuflaje o queda eliminado.
 */
public class EstadoPersecucion implements EstadoGuardia {

    public static final double MULTIPLICADOR_PERSECUCION = 1.25;
    public static final double MARGEN_PERDIDA_DETECCION = 2.5;

    private Jugador objetivo;

    public EstadoPersecucion(Jugador objetivo) {
        this.objetivo = objetivo;
    }

    public Jugador getObjetivo() {
        return objetivo;
    }

    @Override
    public void actualizar(GuardiaIA guardia, Mapa mapa, List<Jugador> jugadores, double deltaTime) {
        if (guardia == null || mapa == null || !guardia.isVivo()) {
            return;
        }

        // Si el objetivo murió, se camufló, entró a Zona Segura o escapó del rango -> volver a patrullar
        if (!esObjetivoValido(guardia, mapa, objetivo)) {
            Jugador nuevoObjetivo = guardia.detectarJugadorMasCercano(mapa, jugadores);
            if (nuevoObjetivo != null) {
                this.objetivo = nuevoObjetivo;
            } else {
                guardia.avanzarSiguienteWaypoint();
                guardia.cambiarEstado(new EstadoPatrullaje());
                return;
            }
        }

        Jugador masCercano = guardia.detectarJugadorMasCercano(mapa, jugadores);
        if (masCercano != null && masCercano.getId() != objetivo.getId()) {
            if (guardia.distanciaA(masCercano) + 1.0 < guardia.distanciaA(objetivo)) {
                this.objetivo = masCercano;
            }
        }

        Direccion paso = guardia.calcularPasoSeguro(mapa, objetivo.getCeldaX(), objetivo.getCeldaY());
        if (paso != null) {
            guardia.moverEnDireccion(paso, mapa, getMultiplicadorVelocidad());
        } else {
            guardia.aproximarA(objetivo.getX(), objetivo.getY(), mapa, getMultiplicadorVelocidad());
        }

        guardia.intentarAtacarObjetivo(objetivo, mapa);
    }

    private boolean esObjetivoValido(GuardiaIA guardia, Mapa mapa, Jugador jugador) {
        if (jugador == null || !jugador.isVivo() || jugador.esInvisible()) {
            return false;
        }
        if (guardia.estaJugadorEnZonaSegura(mapa, jugador)) {
            return false;
        }
        double radioMaximo = guardia.getRadioVisionBase()
                + jugador.getNivelResplandor()
                + MARGEN_PERDIDA_DETECCION;
        return guardia.distanciaA(jugador) <= radioMaximo;
    }

    @Override
    public String getNombreEstado() {
        return "PERSECUCION";
    }

    @Override
    public double getMultiplicadorVelocidad() {
        return MULTIPLICADOR_PERSECUCION;
    }
}
