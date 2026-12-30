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
 * Entidad hostil autónoma (Centinela Rinzler) controlada por IA en el servidor.
 * Soporta HP, eliminación por disparos de jugadores con respawn de 10 segundos,
 * patrones State y Strategy (BFS) y respeto estricto de las Zonas Seguras (P1/P2/P3).
 */
public class GuardiaIA extends Entidad {

    public static final double VELOCIDAD_BASE_DEFECTO = 0.095;
    public static final int DANIO_COLISION_DEFECTO = 15;
    public static final double RADIO_VISION_DEFECTO = 3.8;
    public static final int HP_MAX_DEFECTO = 60;
    public static final double DURACION_RESPAWN_SEGUNDOS = 10.0;
    public static final double RADIO_COLISION = 0.72;
    public static final double COOLDOWN_ATAQUE_SEGUNDOS = 1.2;

    private final int id;
    private final double spawnX;
    private final double spawnY;
    private Direccion direccion;
    private double velocidadBase;
    private int danioColision;
    private double radioVisionBase;
    private int hpMax;
    private int hp;
    private boolean vivo;
    private double tiempoRespawn;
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
        this.spawnX = x;
        this.spawnY = y;
        this.direccion = Direccion.DERECHA;
        this.velocidadBase = VELOCIDAD_BASE_DEFECTO;
        this.danioColision = DANIO_COLISION_DEFECTO;
        this.radioVisionBase = RADIO_VISION_DEFECTO;
        this.hpMax = HP_MAX_DEFECTO;
        this.hp = HP_MAX_DEFECTO;
        this.vivo = true;
        this.tiempoRespawn = 0.0;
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
     * Ejecuta un tick del Guardia IA: actualiza respawn si está eliminado, o delega al estado actual.
     */
    public void actualizar(Mapa mapa, List<Jugador> jugadores, double deltaTime) {
        if (mapa == null) {
            return;
        }
        if (!vivo) {
            actualizarRespawn(deltaTime);
            return;
        }
        if (!activa) {
            return;
        }
        if (cooldownAtaqueRestante > 0.0 && deltaTime > 0.0) {
            cooldownAtaqueRestante = Math.max(0.0, cooldownAtaqueRestante - deltaTime);
        }
        estadoActual.actualizar(this, mapa, jugadores, deltaTime);
    }

    /**
     * Aplica daño de un disparo de jugador al guardia.
     *
     * @param cantidad Daño recibido.
     * @return true si el guardia fue eliminado en este impacto.
     */
    public boolean recibirDanio(int cantidad) {
        if (!vivo || cantidad <= 0) {
            return false;
        }
        hp = Math.max(0, hp - cantidad);
        if (hp == 0) {
            vivo = false;
            activa = false;
            tiempoRespawn = DURACION_RESPAWN_SEGUNDOS;
            cambiarEstado(new EstadoPatrullaje());
            return true;
        }
        return false;
    }

    /**
     * Actualiza el temporizador de reaparición del guardia cuando fue eliminado.
     */
    public boolean actualizarRespawn(double deltaTime) {
        if (vivo || deltaTime <= 0.0) {
            return false;
        }
        tiempoRespawn = Math.max(0.0, tiempoRespawn - deltaTime);
        if (tiempoRespawn <= 0.0) {
            vivo = true;
            activa = true;
            hp = hpMax;
            x = spawnX;
            y = spawnY;
            indiceWaypoint = 0;
            cooldownAtaqueRestante = 0.0;
            cambiarEstado(new EstadoPatrullaje());
            return true;
        }
        return false;
    }

    public void cambiarEstado(EstadoGuardia nuevoEstado) {
        if (nuevoEstado != null) {
            this.estadoActual = nuevoEstado;
        }
    }

    /**
     * Comprueba si un jugador se encuentra resguardado en una Zona de Escape (P1/P2/P3).
     */
    public boolean estaJugadorEnZonaSegura(Mapa mapa, Jugador jugador) {
        if (mapa == null || jugador == null) {
            return false;
        }
        TipoCelda celda = mapa.getCelda(jugador.getCeldaX(), jugador.getCeldaY());
        return celda != null && celda.esZonaEscape();
    }

    /**
     * Detecta al jugador vivo, no camuflado y FUERA de Zona Segura más cercano en rango.
     */
    public Jugador detectarJugadorMasCercano(Mapa mapa, List<Jugador> jugadores) {
        if (jugadores == null || mapa == null || !vivo) {
            return null;
        }

        Jugador mejorObjetivo = null;
        double mejorDistancia = Double.MAX_VALUE;

        for (Jugador jugador : jugadores) {
            if (jugador == null || !jugador.isVivo() || jugador.esInvisible()) {
                continue;
            }
            if (estaJugadorEnZonaSegura(mapa, jugador)) {
                continue;
            }

            double distancia = distanciaA(jugador);
            double radioDeteccionTotal = radioVisionBase + jugador.getNivelResplandor();
            if (distancia > radioDeteccionTotal) {
                continue;
            }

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
     * Calcula el siguiente paso BFS evitando explícitamente entrar a Zonas de Escape.
     */
    public Direccion calcularPasoSeguro(Mapa mapa, int destinoX, int destinoY) {
        if (estrategiaRuta instanceof BuscadorRutaBFS) {
            return ((BuscadorRutaBFS) estrategiaRuta).calcularSiguientePaso(
                    mapa, getCeldaX(), getCeldaY(), destinoX, destinoY, true);
        }
        return estrategiaRuta.calcularSiguientePaso(mapa, getCeldaX(), getCeldaY(), destinoX, destinoY);
    }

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

    private boolean esTransitableParaGuardia(Mapa mapa, int cx, int cy) {
        if (!mapa.esTransitable(cx, cy)) {
            return false;
        }
        TipoCelda celda = mapa.getCelda(cx, cy);
        return celda != null && !celda.esZonaEscape();
    }

    public boolean moverEnDireccion(Direccion dir, Mapa mapa, double multiplicadorVelocidad) {
        if (dir == null || mapa == null || !vivo) {
            return false;
        }
        this.direccion = dir;
        double paso = velocidadBase * multiplicadorVelocidad;
        double nuevaX = x + dir.getDeltaX() * paso;
        double nuevaY = y + dir.getDeltaY() * paso;

        if (dir == Direccion.IZQUIERDA || dir == Direccion.DERECHA) {
            nuevaY = acercarValor(y, Math.round(y), paso * 0.6);
        } else {
            nuevaX = acercarValor(x, Math.round(x), paso * 0.6);
        }

        int celdaX = (int) Math.round(nuevaX);
        int celdaY = (int) Math.round(nuevaY);

        if (esTransitableParaGuardia(mapa, celdaX, celdaY)) {
            this.x = nuevaX;
            this.y = nuevaY;
            return true;
        }
        return false;
    }

    public void aproximarA(double objetivoX, double objetivoY, Mapa mapa, double multiplicadorVelocidad) {
        if (!vivo) {
            return;
        }
        double dx = objetivoX - x;
        double dy = objetivoY - y;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < 0.001) {
            return;
        }
        double paso = Math.min(dist, velocidadBase * multiplicadorVelocidad);
        double nuevaX = x + (dx / dist) * paso;
        double nuevaY = y + (dy / dist) * paso;
        if (esTransitableParaGuardia(mapa, (int) Math.round(nuevaX), (int) Math.round(nuevaY))) {
            this.x = nuevaX;
            this.y = nuevaY;
        }
    }

    public boolean intentarAtacarObjetivo(Jugador objetivo, Mapa mapa) {
        if (!vivo || objetivo == null || !objetivo.isVivo() || cooldownAtaqueRestante > 0.0) {
            return false;
        }
        if (estaJugadorEnZonaSegura(mapa, objetivo)) {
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

    public int getHp() {
        return hp;
    }

    public int getHpMax() {
        return hpMax;
    }

    public void setHpMax(int hpMax) {
        if (hpMax > 0) {
            this.hpMax = hpMax;
            this.hp = hpMax;
        }
    }

    public boolean isVivo() {
        return vivo;
    }

    public double getTiempoRespawn() {
        return tiempoRespawn;
    }

    public EstadoGuardia getEstadoActual() {
        return estadoActual;
    }

    public String getNombreEstado() {
        return vivo ? estadoActual.getNombreEstado() : "ELIMINADO";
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
        if (vivo && estadoActual instanceof EstadoPersecucion) {
            Jugador obj = ((EstadoPersecucion) estadoActual).getObjetivo();
            return (obj != null) ? obj.getId() : -1;
        }
        return -1;
    }
}
