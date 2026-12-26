package modelo.entidades;

import modelo.mapa.Mapa;
import modelo.mapa.TipoCelda;

/**
 * Representa un proyectil disparado por un jugador.
 * Puede ser un disparo primario normal o un disparo perforante del Tirador.
 */
public class Proyectil extends Entidad {

    private final int idPropietario;
    private final Direccion direccion;
    private final double velocidad;
    private final int danio;
    private final boolean perforante;
    private int bloquesAtravesados;

    public Proyectil(int idPropietario, double x, double y, Direccion direccion,
                     double velocidad, int danio, boolean perforante) {
        super(x, y);
        this.idPropietario = idPropietario;
        this.direccion = direccion;
        this.velocidad = velocidad;
        this.danio = danio;
        this.perforante = perforante;
        this.bloquesAtravesados = 0;
    }

    /**
     * Avanza el proyectil un paso y evalúa colisiones con los muros y bloques del mapa.
     * Si es perforante, destruye múltiples bloques destructibles sin detenerse al primer impacto.
     *
     * @param mapa Referencia al mapa del juego.
     */
    public void actualizar(Mapa mapa) {
        if (!activa || mapa == null || direccion == null) {
            return;
        }

        x = x + direccion.getDeltaX() * velocidad;
        y = y + direccion.getDeltaY() * velocidad;

        int celdaX = getCeldaX();
        int celdaY = getCeldaY();

        if (!mapa.esCoordenadaValida(celdaX, celdaY)) {
            activa = false;
            return;
        }

        TipoCelda celda = mapa.getCelda(celdaX, celdaY);
        if (celda == TipoCelda.MURO_FIJO || celda == TipoCelda.NUCLEO_ENERGIA) {
            activa = false;
        } else if (celda != null && celda.esDestructible()) {
            mapa.destruirBloque(celdaX, celdaY);
            bloquesAtravesados++;
            if (!perforante) {
                activa = false;
            }
        }
    }

    public int getIdPropietario() {
        return idPropietario;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public double getVelocidad() {
        return velocidad;
    }

    public int getDanio() {
        return danio;
    }

    public boolean isPerforante() {
        return perforante;
    }

    public int getBloquesAtravesados() {
        return bloquesAtravesados;
    }
}
