package modelo.modos;

/**
 * Modalidades de victoria configurables al inicio de la partida.
 */
public enum TipoModoJuego {
    EXTRACCION("Modo Extracción (Competitivo)", "Primer jugador en depositar 10 cristales y resistir la cuenta regresiva"),
    SUPERVIVENCIA("Modo Supervivencia (Cooperativo)", "Extraer 25 cristales en equipo antes del tiempo límite o caída del Núcleo");

    private final String nombreMostrar;
    private final String descripcion;

    TipoModoJuego(String nombreMostrar, String descripcion) {
        this.nombreMostrar = nombreMostrar;
        this.descripcion = descripcion;
    }

    public String getNombreMostrar() {
        return nombreMostrar;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static TipoModoJuego desdeTexto(String texto) {
        if (texto == null) {
            return EXTRACCION;
        }
        String normalizado = texto.trim().toUpperCase();
        for (TipoModoJuego modo : values()) {
            if (modo.name().equals(normalizado)) {
                return modo;
            }
        }
        return EXTRACCION;
    }
}
