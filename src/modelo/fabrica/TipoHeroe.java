package modelo.fabrica;

/**
 * Enumeración de las clases de héroes seleccionables en Crystal Heist 2D,
 * junto con su identidad visual TRON, nombre clave, poder temático y frase de entrada.
 */
public enum TipoHeroe {
    TIRADOR(
            "Daft Gold (Tirador)",
            "DAFT GOLD",
            "Disco de Luz Perforante",
            "Dispara un disco luminoso de alta velocidad que atraviesa múltiples bloques destructibles.",
            "\"Frecuencia sincronizada. El disco abrirá paso hasta el Reactor.\"",
            90, 0.25, 6.0, "#F59E0B"
    ),
    TANQUE(
            "Daft Silver (Tanque)",
            "DAFT SILVER",
            "Bóveda Hexagonal + Embestida",
            "Despliega un escudo geométrico hexagonal (60 absorción) que pulveriza bloques al embestir.",
            "\"Blindaje cromado activo. Nadie detiene mi extracción.\"",
            150, 0.20, 8.0, "#10B981"
    ),
    SABOTEADOR(
            "Sam Flynn (Saboteador)",
            "SAM FLYNN",
            "Estela Sólida Light-Ribbon",
            "Proyecta una barrera de luz estilo Moto TRON para bloquear rivales y desviar a Rinzler.",
            "\"Es hora de salir de La Red. ¡Estela de luz activada!\"",
            100, 0.28, 7.0, "#00E5FF"
    );

    private final String nombreMostrar;
    private final String nombreClave;
    private final String nombrePoder;
    private final String descripcionHabilidad;
    private final String fraseEntrada;
    private final int hpBase;
    private final double velocidadBase;
    private final double cooldownSegundos;
    private final String colorTemaHex;

    TipoHeroe(String nombreMostrar, String nombreClave, String nombrePoder,
              String descripcionHabilidad, String fraseEntrada,
              int hpBase, double velocidadBase, double cooldownSegundos, String colorTemaHex) {
        this.nombreMostrar = nombreMostrar;
        this.nombreClave = nombreClave;
        this.nombrePoder = nombrePoder;
        this.descripcionHabilidad = descripcionHabilidad;
        this.fraseEntrada = fraseEntrada;
        this.hpBase = hpBase;
        this.velocidadBase = velocidadBase;
        this.cooldownSegundos = cooldownSegundos;
        this.colorTemaHex = colorTemaHex;
    }

    public String getNombreMostrar() {
        return nombreMostrar;
    }

    public String getNombreClave() {
        return nombreClave;
    }

    public String getNombrePoder() {
        return nombrePoder;
    }

    public String getDescripcionHabilidad() {
        return descripcionHabilidad;
    }

    public String getFraseEntrada() {
        return fraseEntrada;
    }

    public int getHpBase() {
        return hpBase;
    }

    public double getVelocidadBase() {
        return velocidadBase;
    }

    public double getCooldownSegundos() {
        return cooldownSegundos;
    }

    public String getColorTemaHex() {
        return colorTemaHex;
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
