package modelo.motor;

import modelo.entidades.Direccion;

/**
 * Representa una acción enviada por un cliente (jugador) para ser procesada
 * de forma segura dentro del Game Loop del servidor.
 */
public class AccionJugador {

    public enum TipoAccion {
        MOVER,
        DISPARAR,
        HABILIDAD
    }

    private final int jugadorId;
    private final TipoAccion tipo;
    private final Direccion direccion;

    public AccionJugador(int jugadorId, TipoAccion tipo, Direccion direccion) {
        this.jugadorId = jugadorId;
        this.tipo = tipo;
        this.direccion = direccion;
    }

    public int getJugadorId() {
        return jugadorId;
    }

    public TipoAccion getTipo() {
        return tipo;
    }

    public Direccion getDireccion() {
        return direccion;
    }
}
