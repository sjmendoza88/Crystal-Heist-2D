package modelo.ia;

import java.util.List;
import modelo.entidades.Direccion;
import modelo.entidades.Jugador;
import modelo.mapa.Mapa;

/**
 * Estado concreto de Persecución del Guardia IA.
 * Incrementa la velocidad del guardia, persigue activamente al jugador detectado
 * usando BFS y le inflige daño al colisionar con él.
 */
public class EstadoPersecucion implements EstadoGuardia {

    public static final double MULTIPLICADOR_PERSECUCION = 1.45;
    public static final double MARGEN_PERDIDA_DETECCION = 3.0;

    private Jugador objetivo;

    public EstadoPersecucion(Jugador objetivo) {
        this.objetivo = objetivo;
    }

    public Jugador getObjetivo() {
        return objetivo;
    }

    @Override
    public void actualizar(GuardiaIA guardia, Mapa mapa, List<Jugador> jugadores, double deltaTime) {
        if (guardia == null || mapa == null) {
            return;
        }

        // Si el objetivo murió, se camufló o escapó del radio de detección extendido
        if (!esObjetivoValido(guardia, objetivo)) {
            Jugador nuevoObjetivo = guardia.detectarJugadorMasCercano(mapa, jugadores);
            if (nuevoObjetivo != null) {
                this.objetivo = nuevoObjetivo;
            } else {
                guardia.cambiarEstado(new EstadoPatrullaje());
                return;
            }
        }

        // Verificar si hay un jugador más cercano o más brillante en rango
        Jugador masCercano = guardia.detectarJugadorMasCercano(mapa, jugadores);
        if (masCercano != null && masCercano.getId() != objetivo.getId()) {
            double distActual = guardia.distanciaA(objetivo);
            double distNuevo = guardia.distanciaA(masCercano);
            if (distNuevo + 1.0 < distActual) {
                this.objetivo = masCercano;
            }
        }

        // Moverse hacia el objetivo usando la estrategia de búsqueda de caminos (BFS)
        Direccion paso = guardia.getEstrategiaRuta().calcularSiguientePaso(
                mapa,
                guardia.getCeldaX(),
                guardia.getCeldaY(),
                objetivo.getCeldaX(),
                objetivo.getCeldaY()
        );

        if (paso != null) {
            guardia.moverEnDireccion(paso, mapa, getMultiplicadorVelocidad());
        } else {
            // Si estamos en la misma celda, aproximarse directamente al centro del objetivo
            guardia.aproximarA(objetivo.getX(), objetivo.getY(), mapa, getMultiplicadorVelocidad());
        }

        // Evaluar colisión directa para causar daño
        guardia.intentarAtacarObjetivo(objetivo, mapa);
    }

    private boolean esObjetivoValido(GuardiaIA guardia, Jugador jugador) {
        if (jugador == null || !jugador.isVivo() || jugador.esInvisible()) {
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
