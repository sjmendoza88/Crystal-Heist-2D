package modelo.mapa;

/**
 * Define los tres escenarios jugables de Crystal Heist 2D ordenados por dificultad.
 * Incluye velocidad balanceada, radio de visión, daño y puntos de vida (HP) de los Guardias IA Rinzler.
 */
public enum TipoEscenario {
    HIELO(
            "Estación Criogénica (Hielo)",
            "FÁCIL",
            2,
            0.068,
            3.8,
            15,
            60,
            80,
            "Reactor centrado, hielo cristalino y 2 Guardias Rinzler fáciles de combatir.",
            "SISTEMA DE LA RED > Estación Criogénica cargada. Circuitos glaciares estables."
    ),
    DESIERTO(
            "Dunas de Datos (Desierto)",
            "MEDIO",
            3,
            0.082,
            4.5,
            20,
            75,
            110,
            "Cañón asimétrico en S con muros de arena, Reactor al noreste y 3 Rinzler.",
            "SISTEMA DE LA RED > Dunas de Datos activas. Tormenta digital detectada."
    ),
    FUEGO(
            "Caldera Volcánica (Fuego)",
            "DIFÍCIL",
            3,
            0.096,
            5.2,
            28,
            90,
            132,
            "Bóveda con llamas vivas, Reactor al suroeste y 3 Ejecutores Rinzler.",
            "SISTEMA DE LA RED > ¡PELIGRO! Caldera Volcánica activa. Ejecutores Rinzler desplegados."
    );

    private final String nombreMostrar;
    private final String etiquetaDificultad;
    private final int cantidadGuardias;
    private final double velocidadGuardias;
    private final double radioVisionGuardias;
    private final int danioGuardias;
    private final int hpGuardias;
    private final int opacidadNiebla;
    private final String descripcion;
    private final String dialogoEntrada;

    TipoEscenario(String nombreMostrar, String etiquetaDificultad, int cantidadGuardias,
                  double velocidadGuardias, double radioVisionGuardias, int danioGuardias,
                  int hpGuardias, int opacidadNiebla, String descripcion, String dialogoEntrada) {
        this.nombreMostrar = nombreMostrar;
        this.etiquetaDificultad = etiquetaDificultad;
        this.cantidadGuardias = cantidadGuardias;
        this.velocidadGuardias = velocidadGuardias;
        this.radioVisionGuardias = radioVisionGuardias;
        this.danioGuardias = danioGuardias;
        this.hpGuardias = hpGuardias;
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

    public int getHpGuardias() {
        return hpGuardias;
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
