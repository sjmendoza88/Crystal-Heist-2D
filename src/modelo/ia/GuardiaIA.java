package modelo.ia;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import modelo.entidades.Direccion;
import modelo.entidades.Entidad;
import modelo.entidades.Jugador;
import modelo.mapa.Mapa;
import modelo.mapa.TipoCelda;

/**
 * Entidad hostil autónoma controlada por Inteligencia Artificial en el servidor.
 * Hereda de {@link Entidad} y aplica los patrones State ({@link EstadoGuardia})
 * y Strategy ({@link EstrategiaRuta}).
 */
public class GuardiaIA extends Entidad {

    public static final double VELOCIDAD_BASE_DEFECTO = 0.14;
    public static final int DANIO_COLISION_DEFECTO = 25;
    public static final double RADIO_VISION_DEFECTO = 4.5;
    public static final double RADIO_COLISION = 0.75;
    public static final double COOLDOWN_ATAQUE_SEGUNDOS = 1.0;

    private final int id;
    private Direccion direccion;
    private double velocidadBase;
    private int danioColision;
    private double radioVisionBase;
    private EstadoGuardia estadoActual;
    private EstrategiaRuta estrategiaRuta;
    private final List<Point> rutaPatrulla;
    private int indiceWaypoint;
    private double cooldownAtaqueRestante;

    public GuardiaIA(int id, double x, double y, List<Point> rutaPatrulla) {
        this(id, x, y, rutaPatrulla, new BuscadorRutaBFS());
    }

    public GuardiaIA(int id, double x, double y, List<Point> rutaPatrulla, EstrategiaRuta estrategiaRuta) {
        super(x, y);
        this.id = id;
        this.direccion = Direccion.DERECHA;
        this.velocidadBase = VELOCIDAD_BASE_DEFECTO;
        this.danioColision = DANIO_COLISION_DEFECTO;
        this.radioVisionBase = RADIO_VISION_DEFECTO;
        this.estrategiaRuta = (estrategiaRuta != null) ? estrategiaRuta : new BuscadorRutaBFS();
        this.estadoActual = new EstadoPatrullaje();
        this.rutaPatrulla = new ArrayList<>();
        if (rutaPatrulla != null && !rutaPatrulla.isEmpty()) {
            for (Point p : rutaPatrulla) {
                this.rutaPatrulla.add(new Point(p.x, p.y));
            }
        } else {
            this.rutaPatrulla.add(new Point((int) Math.round(x), (int) Math.round(y)));
        }
        this.indiceWaypoint = 0;
        this.cooldownAtaqueRestante = 0.0;
    }

    /**
     * Ejecuta un tick de la IA del guardia delegando en su estado actual.
     */
    public void actualizar(Mapa mapa, List<Jugador> jugadores, double deltaTime) {
        if (!activa || mapa == null) {
            return;
        }
        if (cooldownAtaqueRestante > 0.0 && deltaTime > 0.0) {
            cooldownAtaqueRestante = Math.max(0.0, cooldownAtaqueRestante - deltaTime);
        }
        estadoActual.actualizar(this, mapa, jugadores, deltaTime);
    }

    /**
     * Transición del patrón State.
     */
    public void cambiarEstado(EstadoGuardia nuevoEstado) {
        if (nuevoEstado != null) {
            this.estadoActual = nuevoEstado;
        }
    }

    /**
     * Detecta al jugador vivo y no camuflado más cercano dentro del campo de visión
     * o cuyo resplandor de cristales lo delate en el rango ampliado.
     */
    public Jugador detectarJugadorMasCercano(Mapa mapa, List<Jugador> jugadores) {
        if (jugadores == null || mapa == null) {
            return null;
        }

        Jugador mejorObjetivo = null;
        double mejorDistancia = Double.MAX_VALUE;

        for (Jugador jugador : jugadores) {
            if (jugador == null || !jugador.isVivo() || jugador.esInvisible()) {
                continue;
            }

            double distancia = distanciaA(jugador);
            double radioDeteccionTotal = radioVisionBase + jugador.getNivelResplandor();

            if (distancia > radioDeteccionTotal) {
                continue;
            }

            // Detecta por resplandor de cristales (delata posición exacta) o por visión directa sin muros
            boolean detectadoPorBrillo = jugador.getNivelResplandor() > 0.0 && distancia <= radioDeteccionTotal;
            boolean detectadoPorVision = distancia <= radioVisionBase
                    && (distancia <= 1.8 || tieneLineaDeVision(mapa, getCeldaX(), getCeldaY(),
                    jugador.getCeldaX(), jugador.getCeldaY()));

            if ((detectadoPorBrillo || detectadoPorVision) && distancia < mejorDistancia) {
                mejorDistancia = distancia;
                mejorObjetivo = jugador;
            }
        }

        return mejorObjetivo;
    }

    /**
     * Comprueba mediante trazado de línea (Bresenham) si no hay obstáculos opacos
     * entre la celda del guardia y la celda del jugador.
     */
    public boolean tieneLineaDeVision(Mapa mapa, int x0, int y0, int x1, int y1) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        int cx = x0;
        int cy = y0;

        while (true) {
            if (cx == x1 && cy == y1) {
                return true;
            }
            if (!(cx == x0 && cy == y0)) {
                TipoCelda celda = mapa.getCelda(cx, cy);
                if (celda == null || !celda.esTransitable()) {
                    return false;
                }
            }
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                cx += sx;
            }
            if (e2 < dx) {
                err += dx;
                cy += sy;
            }
        }
    }

    /**
     * Desplaza suavemente al guardia en la dirección indicada alineándolo al centro del pasillo.
     */
    public boolean moverEnDireccion(Direccion dir, Mapa mapa, double multiplicadorVelocidad) {
        if (dir == null || mapa == null) {
            return false;
        }
        this.direccion = dir;
        double paso = velocidadBase * multiplicadorVelocidad;
        double nuevaX = x + dir.getDeltaX() * paso;
        double nuevaY = y + dir.getDeltaY() * paso;

        // Alineación suave en el eje perpendicular para no atascarse en esquinas de pasillo
        if (dir == Direccion.IZQUIERDA || dir == Direccion.DERECHA) {
            double centroY = Math.round(y);
            nuevaY = acercarValor(y, centroY, paso * 0.6);
        } else {
            double centroX = Math.round(x);
            nuevaX = acercarValor(x, centroX, paso * 0.6);
        }

        int celdaX = (int) Math.round(nuevaX);
        int celdaY = (int) Math.round(nuevaY);

        if (mapa.esTransitable(celdaX, celdaY)) {
            this.x = nuevaX;
            this.y = nuevaY;
            return true;
        }
        return false;
    }

    /**
     * Aproxima al guardia hacia coordenadas exactas dentro de pasillos transitables.
     */
    public void aproximarA(double objetivoX, double objetivoY, Mapa mapa, double multiplicadorVelocidad) {
        double dx = objetivoX - x;
        double dy = objetivoY - y;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < 0.001) {
            return;
        }
        double paso = Math.min(dist, velocidadBase * multiplicadorVelocidad);
        double nuevaX = x + (dx / dist) * paso;
        double nuevaY = y + (dy / dist) * paso;
        if (mapa.esTransitable((int) Math.round(nuevaX), (int) Math.round(nuevaY))) {
            this.x = nuevaX;
            this.y = nuevaY;
        }
    }

    /**
     * Aplica daño por colisión al jugador objetivo si está en rango y el ataque no está en cooldown.
     * Si el jugador muere, derrama sus cristales inmediatamente en el mapa.
     *
     * @return true si el impacto se aplicó en este tick.
     */
    public boolean intentarAtacarObjetivo(Jugador objetivo, Mapa mapa) {
        if (objetivo == null || !objetivo.isVivo() || cooldownAtaqueRestante > 0.0) {
            return false;
        }

        if (distanciaA(objetivo) <= RADIO_COLISION) {
            objetivo.recibirDanio(danioColision);
            if (!objetivo.isVivo() && mapa != null) {
                objetivo.derramarCristales(mapa);
            }
            cooldownAtaqueRestante = COOLDOWN_ATAQUE_SEGUNDOS;
            return true;
        }
        return false;
    }

    private double acercarValor(double actual, double objetivo, double maxDelta) {
        double diff = objetivo - actual;
        if (Math.abs(diff) <= maxDelta) {
            return objetivo;
        }
        return actual + Math.signum(diff) * maxDelta;
    }

    public double distanciaA(Entidad otra) {
        if (otra == null) {
            return Double.MAX_VALUE;
        }
        double dx = otra.getX() - this.x;
        double dy = otra.getY() - this.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public Point obtenerWaypointActual() {
        if (rutaPatrulla.isEmpty()) {
            return null;
        }
        return rutaPatrulla.get(indiceWaypoint);
    }

    public void avanzarSiguienteWaypoint() {
        if (!rutaPatrulla.isEmpty()) {
            indiceWaypoint = (indiceWaypoint + 1) % rutaPatrulla.size();
        }
    }

    public int getId() {
        return id;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public double getVelocidadBase() {
        return velocidadBase;
    }

    public void setVelocidadBase(double velocidadBase) {
        if (velocidadBase > 0) {
            this.velocidadBase = velocidadBase;
        }
    }

    public double getVelocidadActual() {
        return velocidadBase * estadoActual.getMultiplicadorVelocidad();
    }

    public int getDanioColision() {
        return danioColision;
    }

    public void setDanioColision(int danioColision) {
        if (danioColision > 0) {
            this.danioColision = danioColision;
        }
    }

    public double getRadioVisionBase() {
        return radioVisionBase;
    }

    public void setRadioVisionBase(double radioVisionBase) {
        if (radioVisionBase > 0) {
            this.radioVisionBase = radioVisionBase;
        }
    }

    public EstadoGuardia getEstadoActual() {
        return estadoActual;
    }

    public String getNombreEstado() {
        return estadoActual.getNombreEstado();
    }

    public EstrategiaRuta getEstrategiaRuta() {
        return estrategiaRuta;
    }

    public void setEstrategiaRuta(EstrategiaRuta estrategiaRuta) {
        if (estrategiaRuta != null) {
            this.estrategiaRuta = estrategiaRuta;
        }
    }

    public int getIdObjetivoActual() {
        if (estadoActual instanceof EstadoPersecucion) {
            Jugador obj = ((EstadoPersecucion) estadoActual).getObjetivo();
            return (obj != null) ? obj.getId() : -1;
        }
        return -1;
    }
}
