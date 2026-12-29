package modelo.fabrica;

/**
 * Enumeración de las clases de héroes seleccionables en Crystal Heist 2D.
 */
public enum TipoHeroe {
    TIRADOR("Tirador", "Disparo perforante que atraviesa bloques destructibles"),
    TANQUE("Tanque", "Escudo temporal que absorbe daño y embiste bloques"),
    SABOTEADOR("Saboteador", "Coloca trampas/muros para bloquear rivales y guardias");

    private final String nombreMostrar;
    private final String descripcionHabilidad;

    TipoHeroe(String nombreMostrar, String descripcionHabilidad) {
        this.nombreMostrar = nombreMostrar;
        this.descripcionHabilidad = descripcionHabilidad;
    }

    public String getNombreMostrar() {
        return nombreMostrar;
    }

    public String getDescripcionHabilidad() {
        return descripcionHabilidad;
    }

    /**
     * Convierte texto recibido por red o interfaz a TipoHeroe de forma segura.
     */
    public static TipoHeroe desdeTexto(String texto) {
        if (texto == null) {
            return TIRADOR;
        }
        String normalizado = texto.trim().toUpperCase();
        for (TipoHeroe tipo : values()) {
            if (tipo.name().equals(normalizado)) {
                return tipo;
            }
        }
        return TIRADOR;
    }
}
