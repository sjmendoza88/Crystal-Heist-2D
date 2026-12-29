package modelo.modos;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.entidades.Jugador;

/**
 * Modo Supervivencia (Cooperativo - Valor Agregado):
 * Los tres jugadores colaboran para extraer un total combinado de 25 cristales
 * antes de que el temporizador global llegue a cero o de que los Guardias IA
 * destruyan el Núcleo de Energía central.
 */
public class ModoSupervivencia implements EstrategiaVictoria {

    public static final int OBJETIVO_CRISTALES_EQUIPO = 25;
    public static final double TIEMPO_GLOBAL_SEGUNDOS = 180.0;
    public static final int HP_MAX_NUCLEO = 200;

    private final Map<Integer, Integer> depositadosPorJugador;
    private int cristalesTotalesEquipo;
    private double tiempoGlobalRestante;
    private int hpNucleo;
    private boolean terminado;
    private int ganadorId; // 0 = victoria cooperativa, -1 = derrota
    private String mensajeActual;

    public ModoSupervivencia() {
        this.depositadosPorJugador = new HashMap<>();
        reiniciar();
    }

    @Override
    public void reiniciar() {
        depositadosPorJugador.clear();
        cristalesTotalesEquipo = 0;
        tiempoGlobalRestante = TIEMPO_GLOBAL_SEGUNDOS;
        hpNucleo = HP_MAX_NUCLEO;
        terminado = false;
        ganadorId = -1;
        mensajeActual = "Cooperativo: extraigan " + OBJETIVO_CRISTALES_EQUIPO
                + " cristales juntos y protejan el Núcleo de Energía.";
    }

    @Override
    public void registrarDeposito(Jugador jugador, int cantidad) {
        if (terminado || jugador == null || cantidad <= 0) {
            return;
        }
        int id = jugador.getId();
        depositadosPorJugador.put(id, depositadosPorJugador.getOrDefault(id, 0) + cantidad);
        cristalesTotalesEquipo += cantidad;

        if (cristalesTotalesEquipo >= OBJETIVO_CRISTALES_EQUIPO) {
            terminado = true;
            ganadorId = 0;
            mensajeActual = "¡VICTORIA COOPERATIVA! El equipo extrajo " + cristalesTotalesEquipo + " cristales.";
        }
    }

    @Override
    public void registrarMuerteJugador(Jugador jugador) {
        // En cooperativo el jugador solo entra en respawn de 5s y derrama los cristales cargados.
    }

    @Override
    public void registrarDanioNucleo(int cantidad) {
        if (terminado || cantidad <= 0) {
            return;
        }
        hpNucleo = Math.max(0, hpNucleo - cantidad);
        if (hpNucleo == 0) {
            terminado = true;
            ganadorId = -1;
            mensajeActual = "¡DERROTA! La horda de Guardias IA destruyó el Núcleo de Energía.";
        }
    }

    @Override
    public ResultadoVictoria evaluar(List<Jugador> jugadores, double deltaTime) {
        if (!terminado && deltaTime > 0.0) {
            tiempoGlobalRestante = Math.max(0.0, tiempoGlobalRestante - deltaTime);
            if (tiempoGlobalRestante <= 0.0) {
                terminado = true;
                ganadorId = -1;
                mensajeActual = "¡DERROTA! Se agotó el tiempo global (" + cristalesTotalesEquipo
                        + "/" + OBJETIVO_CRISTALES_EQUIPO + " cristales).";
            }
        }

        return new ResultadoVictoria(
                terminado,
                ganadorId,
                mensajeActual,
                false,
                -1,
                0.0,
                tiempoGlobalRestante,
                hpNucleo,
                HP_MAX_NUCLEO,
                OBJETIVO_CRISTALES_EQUIPO,
                cristalesTotalesEquipo
        );
    }

    @Override
    public TipoModoJuego getTipoModo() {
        return TipoModoJuego.SUPERVIVENCIA;
    }

    @Override
    public int getCristalesDepositados(int jugadorId) {
        return depositadosPorJugador.getOrDefault(jugadorId, 0);
    }

    @Override
    public int getCristalesObjetivo() {
        return OBJETIVO_CRISTALES_EQUIPO;
    }

    @Override
    public int getCristalesTotalesEquipo() {
        return cristalesTotalesEquipo;
    }

    public int getHpNucleo() {
        return hpNucleo;
    }

    public double getTiempoGlobalRestante() {
        return tiempoGlobalRestante;
    }
}
