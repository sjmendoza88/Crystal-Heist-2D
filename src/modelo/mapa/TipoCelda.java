package modelo.mapa;

/**
 * Representa los distintos tipos de celdas que componen la matriz del mapa
 * en Crystal Heist 2D.
 */
public enum TipoCelda {
    PASILLO,
    MURO_FIJO,
    BLOQUE_DESTRUCTIBLE,
    NUCLEO_ENERGIA,
    ZONA_ESCAPE_Z1,
    ZONA_ESCAPE_Z2,
    ZONA_ESCAPE_Z3,
    TRAMPA_MURO;

    /**
     * Indica si una entidad móvil (jugador o guardia IA) puede caminar sobre esta celda.
     *
     * @return true si la celda es transitable, false en caso contrario.
     */
    public boolean esTransitable() {
        if (this == PASILLO) {
            return true;
        } else if (this == ZONA_ESCAPE_Z1) {
            return true;
        } else if (this == ZONA_ESCAPE_Z2) {
            return true;
        } else if (this == ZONA_ESCAPE_Z3) {
            return true;
        }
        return false;
    }

    /**
     * Indica si la celda puede ser destruida por proyectiles o habilidades especiales.
     *
     * @return true si es un bloque destructible o una trampa/muro artificial.
     */
    public boolean esDestructible() {
        if (this == BLOQUE_DESTRUCTIBLE) {
            return true;
        } else if (this == TRAMPA_MURO) {
            return true;
        }
        return false;
    }

    /**
     * Indica si la celda corresponde a alguna de las zonas de escape.
     *
     * @return true si es Z1, Z2 o Z3.
     */
    public boolean esZonaEscape() {
        if (this == ZONA_ESCAPE_Z1) {
            return true;
        } else if (this == ZONA_ESCAPE_Z2) {
            return true;
        } else if (this == ZONA_ESCAPE_Z3) {
            return true;
        }
        return false;
    }
}
