package modelo.mapa;

/**
 * Define los tres escenarios jugables de Crystal Heist 2D ordenados por dificultad.
 * Cada escenario posee su propio layout de laberinto, bioma visual (Hielo, Desierto, Fuego)
 * y parámetros de dificultad para los Guardias IA Rinzler.
 */
public enum TipoEscenario {
    HIELO(
            "Estación Criogénica (Hielo)",
            "FÁCIL",
            2,
            0.14,
            4.5,
            20,
            85,
            "Reactor centrado y pasillos amplios con bloques de hielo translúcido.",
            "SISTEMA DE LA RED > Estación Criogénica cargada. Circuitos glaciares estables."
    ),
    DESIERTO(
            "Dunas de Datos (Desierto)",
            "MEDIO",
            3,
            0.168,
            5.5,
            25,
            118,
            "Cañón asimétrico en S con paredes de arena y Reactor al noreste.",
            "SISTEMA DE LA RED > Dunas de Datos activas. Tormenta digital detectada."
    ),
    FUEGO(
            "Caldera Volcánica (Fuego)",
            "DIFÍCIL",
            3,
            0.196,
            6.5,
            35,
            142,
            "Bóveda volcánica con llamas vivas y Reactor atrincherado al suroeste.",
            "SISTEMA DE LA RED > ¡PELIGRO! Caldera Volcánica activa. Ejecutores Rinzler en alerta."
    );

    private final String nombreMostrar;
    private final String etiquetaDificultad;
    private final int cantidadGuardias;
    private final double velocidadGuardias;
    private final double radioVisionGuardias;
    private final int danioGuardias;
    private final int opacidadNiebla;
    private final String descripcion;
    private final String dialogoEntrada;

    TipoEscenario(String nombreMostrar, String etiquetaDificultad, int cantidadGuardias,
                  double velocidadGuardias, double radioVisionGuardias, int danioGuardias,
                  int opacidadNiebla, String descripcion, String dialogoEntrada) {
        this.nombreMostrar = nombreMostrar;
        this.etiquetaDificultad = etiquetaDificultad;
        this.cantidadGuardias = cantidadGuardias;
        this.velocidadGuardias = velocidadGuardias;
        this.radioVisionGuardias = radioVisionGuardias;
        this.danioGuardias = danioGuardias;
        this.opacidadNiebla = opacidadNiebla;
        this.descripcion = descripcion;
        this.dialogoEntrada = dialogoEntrada;
    }

    public String getNombreMostrar() {
        return nombreMostrar;
    }

    public String getEtiquetaDificultad() {
        return etiquetaDificultad;
    }

    public int getCantidadGuardias() {
        return cantidadGuardias;
    }

    public double getVelocidadGuardias() {
        return velocidadGuardias;
    }

    public double getRadioVisionGuardias() {
        return radioVisionGuardias;
    }

    public int getDanioGuardias() {
        return danioGuardias;
    }

    public int getOpacidadNiebla() {
        return opacidadNiebla;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getDialogoEntrada() {
        return dialogoEntrada;
    }

    public static TipoEscenario desdeTexto(String texto) {
        if (texto == null) {
            return HIELO;
        }
        String norm = texto.trim().toUpperCase();
        for (TipoEscenario esc : values()) {
            if (esc.name().equals(norm)) {
                return esc;
            }
        }
        return HIELO;
    }
}
