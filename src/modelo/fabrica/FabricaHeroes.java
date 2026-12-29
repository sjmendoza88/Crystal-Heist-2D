package modelo.fabrica;

import modelo.entidades.Jugador;
import modelo.entidades.Saboteador;
import modelo.entidades.Tanque;
import modelo.entidades.Tirador;

/**
 * Patrón Factory Method para instanciar de forma polimórfica
 * las distintas subclases de {@link Jugador} sin acoplar el servidor
 * ni el motor de juego a los constructores concretos.
 */
public class FabricaHeroes {

    /**
     * Crea una instancia concreta de héroe según el tipo solicitado.
     *
     * @param tipo   Tipo de héroe seleccionado por el usuario.
     * @param id     Identificador único del jugador (1, 2 o 3).
     * @param nombre Nombre personalizado del jugador.
     * @param spawnX Coordenada X del punto de aparición.
     * @param spawnY Coordenada Y del punto de aparición.
     * @return Instancia polimórfica de {@link Jugador}.
     */
    public static Jugador crearHeroe(TipoHeroe tipo, int id, String nombre, double spawnX, double spawnY) {
        TipoHeroe tipoSeguro = (tipo != null) ? tipo : TipoHeroe.TIRADOR;
        String nombreSeguro = (nombre != null && !nombre.trim().isEmpty())
                ? nombre.trim()
                : "Jugador " + id;

        switch (tipoSeguro) {
            case TANQUE:
                return new Tanque(id, nombreSeguro, spawnX, spawnY);
            case SABOTEADOR:
                return new Saboteador(id, nombreSeguro, spawnX, spawnY);
            case TIRADOR:
            default:
                return new Tirador(id, nombreSeguro, spawnX, spawnY);
        }
    }

    /**
     * Identifica el {@link TipoHeroe} correspondiente a una instancia concreta.
     */
    public static TipoHeroe obtenerTipo(Jugador jugador) {
        if (jugador instanceof Tanque) {
            return TipoHeroe.TANQUE;
        }
        if (jugador instanceof Saboteador) {
            return TipoHeroe.SABOTEADOR;
        }
        return TipoHeroe.TIRADOR;
    }
}
