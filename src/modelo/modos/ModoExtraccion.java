package modelo.modos;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.entidades.Jugador;

/**
 * Modo Extracción (Competitivo - Requisito Obligatorio):
 * El primer jugador que deposite 10 cristales en su Zona de Escape personal
 * inicia una cuenta regresiva final. Si mantiene la posesión (sobrevive sin perderlos)
 * hasta que el contador llegue a cero, gana la partida.
 */
public class ModoExtraccion implements EstrategiaVictoria {

    public static final int OBJETIVO_CRISTALES = 10;
    public static final double DURACION_CUENTA_REGRESIVA = 10.0;
    public static final int PENALIZACION_MUERTE_LIDER = 2;

    private final Map<Integer, Integer> depositadosPorJugador;
    private boolean enCuentaRegresiva;
    private int idLider;
    private String nombreLider;
    private double tiempoCuentaRegresiva;
    private boolean terminado;
    private int ganadorId;
    private String mensajeActual;

    public ModoExtraccion() {
        this.depositadosPorJugador = new HashMap<>();
        reiniciar();
    }

    @Override
    public void reiniciar() {
        depositadosPorJugador.clear();
        enCuentaRegresiva = false;
        idLider = -1;
        nombreLider = "";
        tiempoCuentaRegresiva = 0.0;
        terminado = false;
        ganadorId = -1;
        mensajeActual = "Deposita " + OBJETIVO_CRISTALES + " cristales en tu Zona de Escape para iniciar la extracción.";
    }

    @Override
    public void registrarDeposito(Jugador jugador, int cantidad) {
        if (terminado || jugador == null || cantidad <= 0) {
            return;
        }
        int id = jugador.getId();
        int total = depositadosPorJugador.getOrDefault(id, 0) + cantidad;
        depositadosPorJugador.put(id, total);

        if (!enCuentaRegresiva && total >= OBJETIVO_CRISTALES) {
            enCuentaRegresiva = true;
            idLider = id;
            nombreLider = jugador.getNombre();
            tiempoCuentaRegresiva = DURACION_CUENTA_REGRESIVA;
            mensajeActual = "¡" + nombreLider + " alcanzó " + OBJETIVO_CRISTALES
                    + " cristales! Cuenta regresiva final iniciada.";
        }
    }

    @Override
    public void registrarMuerteJugador(Jugador jugador) {
        if (terminado || jugador == null) {
            return;
        }
        if (enCuentaRegresiva && jugador.getId() == idLider) {
            int actual = depositadosPorJugador.getOrDefault(idLider, 0);
            int nuevoTotal = Math.max(0, actual - PENALIZACION_MUERTE_LIDER);
            depositadosPorJugador.put(idLider, nuevoTotal);
            enCuentaRegresiva = false;
            tiempoCuentaRegresiva = 0.0;
            mensajeActual = "¡" + jugador.getNombre() + " fue eliminado durante la extracción! "
                    + "Perdió " + PENALIZACION_MUERTE_LIDER + " cristales depositados.";
            idLider = -1;
            nombreLider = "";
        }
    }

    @Override
    public void registrarDanioNucleo(int cantidad) {
        // En Modo Extracción el Núcleo de Energía es indestructible.
    }

    @Override
    public ResultadoVictoria evaluar(List<Jugador> jugadores, double deltaTime) {
        if (!terminado && enCuentaRegresiva && deltaTime > 0.0) {
            tiempoCuentaRegresiva -= deltaTime;
            if (tiempoCuentaRegresiva <= 0.0) {
                tiempoCuentaRegresiva = 0.0;
                terminado = true;
                ganadorId = idLider;
                mensajeActual = "¡VICTORIA! " + nombreLider + " completó la extracción con "
                        + getCristalesDepositados(idLider) + " cristales.";
            }
        }

        // Si nadie tiene cuenta regresiva activa pero alguien ya tiene >= objetivo y está vivo, activarla
        if (!terminado && !enCuentaRegresiva && jugadores != null) {
            for (Jugador j : jugadores) {
                if (j != null && j.isVivo() && getCristalesDepositados(j.getId()) >= OBJETIVO_CRISTALES) {
                    enCuentaRegresiva = true;
                    idLider = j.getId();
                    nombreLider = j.getNombre();
                    tiempoCuentaRegresiva = DURACION_CUENTA_REGRESIVA;
                    mensajeActual = "¡" + nombreLider + " retomó la extracción final!";
                    break;
                }
            }
        }

        return new ResultadoVictoria(
                terminado,
                ganadorId,
                mensajeActual,
                enCuentaRegresiva,
                idLider,
                tiempoCuentaRegresiva,
                0.0,
                100,
                100,
                OBJETIVO_CRISTALES,
                getCristalesTotalesEquipo()
        );
    }

    @Override
    public TipoModoJuego getTipoModo() {
        return TipoModoJuego.EXTRACCION;
    }

    @Override
    public int getCristalesDepositados(int jugadorId) {
        return depositadosPorJugador.getOrDefault(jugadorId, 0);
    }

    @Override
    public int getCristalesObjetivo() {
        return OBJETIVO_CRISTALES;
    }

    @Override
    public int getCristalesTotalesEquipo() {
        int suma = 0;
        for (int valor : depositadosPorJugador.values()) {
            suma += valor;
        }
        return suma;
    }
}
