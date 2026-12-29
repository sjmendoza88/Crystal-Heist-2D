package modelo.modos;

/**
 * Objeto inmutable que describe el estado actual de la condición de victoria.
 */
public class ResultadoVictoria {

    private final boolean terminado;
    private final int ganadorId; // 1..3 = jugador ganador, 0 = equipo ganador (coop), -1 = ninguno o derrota
    private final String mensaje;
    private final boolean enCuentaRegresiva;
    private final int idLiderCuentaRegresiva;
    private final double tiempoCuentaRegresiva;
    private final double tiempoGlobalRestante;
    private final int hpNucleo;
    private final int hpNucleoMax;
    private final int cristalesObjetivo;
    private final int cristalesTotalesEquipo;

    public ResultadoVictoria(boolean terminado, int ganadorId, String mensaje,
                             boolean enCuentaRegresiva, int idLiderCuentaRegresiva,
                             double tiempoCuentaRegresiva, double tiempoGlobalRestante,
                             int hpNucleo, int hpNucleoMax,
                             int cristalesObjetivo, int cristalesTotalesEquipo) {
        this.terminado = terminado;
        this.ganadorId = ganadorId;
        this.mensaje = (mensaje != null) ? mensaje : "";
        this.enCuentaRegresiva = enCuentaRegresiva;
        this.idLiderCuentaRegresiva = idLiderCuentaRegresiva;
        this.tiempoCuentaRegresiva = Math.max(0.0, tiempoCuentaRegresiva);
        this.tiempoGlobalRestante = Math.max(0.0, tiempoGlobalRestante);
        this.hpNucleo = Math.max(0, hpNucleo);
        this.hpNucleoMax = Math.max(1, hpNucleoMax);
        this.cristalesObjetivo = cristalesObjetivo;
        this.cristalesTotalesEquipo = cristalesTotalesEquipo;
    }

    public boolean isTerminado() {
        return terminado;
    }

    public int getGanadorId() {
        return ganadorId;
    }

    public String getMensaje() {
        return mensaje;
    }

    public boolean isEnCuentaRegresiva() {
        return enCuentaRegresiva;
    }

    public int getIdLiderCuentaRegresiva() {
        return idLiderCuentaRegresiva;
    }

    public double getTiempoCuentaRegresiva() {
        return tiempoCuentaRegresiva;
    }

    public double getTiempoGlobalRestante() {
        return tiempoGlobalRestante;
    }

    public int getHpNucleo() {
        return hpNucleo;
    }

    public int getHpNucleoMax() {
        return hpNucleoMax;
    }

    public int getCristalesObjetivo() {
        return cristalesObjetivo;
    }

    public int getCristalesTotalesEquipo() {
        return cristalesTotalesEquipo;
    }
}
