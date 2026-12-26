package modelo.entidades;

import java.util.List;
import modelo.mapa.Cristal;
import modelo.mapa.Mapa;
import modelo.mapa.TipoCelda;

/**
 * Clase abstracta que modela a los jugadores (héroes) de Crystal Heist 2D.
 * Define el comportamiento común de movimiento, disparo primario, daño, respawn
 * y el contrato polimórfico de la habilidad especial.
 */
public abstract class Jugador extends Entidad {

    public static final double DURACION_RESPAWN = 5.0;
    public static final double PENALIZACION_POR_CRISTAL = 0.06;
    public static final double FACTOR_VELOCIDAD_MINIMA = 0.35;
    public static final double VELOCIDAD_PROYECTIL_PRIMARIO = 0.45;
    public static final int DANIO_PROYECTIL_PRIMARIO = 15;

    protected final int id;
    protected String nombre;
    protected Direccion direccion;
    protected int hp;
    protected int hpMax;
    protected double velocidadBase;
    protected int cristalesInventario;
    protected double nivelResplandor;
    protected boolean enCooldown;
    protected double tiempoCooldownRestante;
    protected double duracionCooldown;
    protected double tiempoRespawn;
    protected boolean vivo;
    protected double spawnX;
    protected double spawnY;

    public Jugador(int id, String nombre, double spawnX, double spawnY,
                   int hpMax, double velocidadBase, double duracionCooldown) {
        super(spawnX, spawnY);
        this.id = id;
        this.nombre = nombre;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.direccion = Direccion.ABAJO;
        this.hpMax = hpMax;
        this.hp = hpMax;
        this.velocidadBase = velocidadBase;
        this.cristalesInventario = 0;
        this.nivelResplandor = 0.0;
        this.enCooldown = false;
        this.tiempoCooldownRestante = 0.0;
        this.duracionCooldown = duracionCooldown;
        this.tiempoRespawn = 0.0;
        this.vivo = true;
    }

    /**
     * Desplaza al jugador en la dirección indicada verificando colisiones con el mapa.
     * La velocidad efectiva disminuye proporcionalmente a los cristales cargados.
     *
     * @param direccion Dirección de desplazamiento.
     * @param mapa      Mapa actual del juego.
     * @return true si el jugador logró moverse, false en caso contrario.
     */
    public boolean mover(Direccion direccion, Mapa mapa) {
        if (!vivo || direccion == null || mapa == null) {
            return false;
        }

        this.direccion = direccion;

        double velocidadActual = calcularVelocidadActual();
        double nuevaX = x + direccion.getDeltaX() * velocidadActual;
        double nuevaY = y + direccion.getDeltaY() * velocidadActual;

        int celdaX = (int) Math.round(nuevaX);
        int celdaY = (int) Math.round(nuevaY);

        if (!mapa.esCoordenadaValida(celdaX, celdaY)) {
            return false;
        }

        if (mapa.esTransitable(celdaX, celdaY)) {
            this.x = nuevaX;
            this.y = nuevaY;
            return true;
        } else if (puedeEmbestirBloques() && mapa.getCelda(celdaX, celdaY) == TipoCelda.BLOQUE_DESTRUCTIBLE) {
            mapa.destruirBloque(celdaX, celdaY);
            this.x = nuevaX;
            this.y = nuevaY;
            return true;
        }

        return false;
    }

    /**
     * Dispara un proyectil primario estándar en la dirección actual del jugador.
     *
     * @return El objeto Proyectil creado, o null si el jugador no está vivo.
     */
    public Proyectil dispararPrimario() {
        if (!vivo || direccion == null) {
            return null;
        }

        double origenX = x + direccion.getDeltaX() * 0.5;
        double origenY = y + direccion.getDeltaY() * 0.5;

        return new Proyectil(
            id,
            origenX,
            origenY,
            direccion,
            VELOCIDAD_PROYECTIL_PRIMARIO,
            DANIO_PROYECTIL_PRIMARIO,
            false
        );
    }

    /**
     * Aplica daño al jugador. Si su HP llega a 0, queda incapacitado e inicia
     * el temporizador de reaparición de 5 segundos.
     *
     * @param cantidad Puntos de daño entrantes.
     */
    public void recibirDanio(int cantidad) {
        if (!vivo || cantidad <= 0) {
            return;
        }

        int danioFinal = procesarDanioEntrante(cantidad);
        if (danioFinal <= 0) {
            return;
        }

        hp = hp - danioFinal;
        if (hp <= 0) {
            hp = 0;
            vivo = false;
            activa = false;
            tiempoRespawn = DURACION_RESPAWN;
        }
    }

    /**
     * Derrama los cristales del inventario en el suelo al ser eliminado el jugador.
     *
     * @param mapa Referencia al mapa donde caerán los cristales.
     */
    public void derramarCristales(Mapa mapa) {
        if (mapa == null || cristalesInventario <= 0) {
            return;
        }

        int centroX = getCeldaX();
        int centroY = getCeldaY();

        for (int i = 0; i < cristalesInventario; i++) {
            mapa.agregarCristal(new Cristal(centroX, centroY));
        }

        cristalesInventario = 0;
        actualizarNivelResplandor();
    }

    /**
     * Actualiza el temporizador de respawn cuando el jugador está eliminado.
     * Al llegar a 0, reaparece en su Spawn Point con vida completa.
     *
     * @param deltaTime Tiempo transcurrido en segundos desde el último tick.
     * @return true si el jugador reapareció en este tick, false en caso contrario.
     */
    public boolean actualizarRespawn(double deltaTime) {
        if (vivo || deltaTime <= 0) {
            return false;
        }

        tiempoRespawn = tiempoRespawn - deltaTime;
        if (tiempoRespawn <= 0.0) {
            tiempoRespawn = 0.0;
            vivo = true;
            activa = true;
            hp = hpMax;
            x = spawnX;
            y = spawnY;
            cristalesInventario = 0;
            actualizarNivelResplandor();
            return true;
        }

        return false;
    }

    /**
     * Actualiza el temporizador de cooldown de la habilidad especial.
     *
     * @param deltaTime Tiempo transcurrido en segundos.
     */
    public void actualizarCooldown(double deltaTime) {
        if (!enCooldown || deltaTime <= 0) {
            return;
        }

        tiempoCooldownRestante = tiempoCooldownRestante - deltaTime;
        if (tiempoCooldownRestante <= 0.0) {
            tiempoCooldownRestante = 0.0;
            enCooldown = false;
        }
    }

    /**
     * Habilidad especial polimórfica que implementa cada subclase de héroe.
     *
     * @param mapa      Referencia al mapa del juego.
     * @param entidades Lista de entidades activas en la partida (jugadores, proyectiles, etc.).
     * @return true si la habilidad se activó correctamente, false si no pudo usarse.
     */
    public abstract boolean usarHabilidadEspecial(Mapa mapa, List<Entidad> entidades);

    /**
     * Hook polimórfico para modificar el daño entrante (ej. escudo del Tanque).
     */
    protected int procesarDanioEntrante(int cantidad) {
        return cantidad;
    }

    /**
     * Hook polimórfico que indica si el jugador puede embestir bloques destructibles.
     */
    protected boolean puedeEmbestirBloques() {
        return false;
    }

    protected void iniciarCooldown() {
        enCooldown = true;
        tiempoCooldownRestante = duracionCooldown;
    }

    /**
     * Calcula la velocidad real considerando el peso de los cristales transportados.
     */
    public double calcularVelocidadActual() {
        double factor = 1.0 - (cristalesInventario * PENALIZACION_POR_CRISTAL);
        if (factor < FACTOR_VELOCIDAD_MINIMA) {
            factor = FACTOR_VELOCIDAD_MINIMA;
        }
        return velocidadBase * factor;
    }

    public void agregarCristalInventario() {
        cristalesInventario++;
        actualizarNivelResplandor();
    }

    public int entregarCristales() {
        int entregados = cristalesInventario;
        cristalesInventario = 0;
        actualizarNivelResplandor();
        return entregados;
    }

    protected void actualizarNivelResplandor() {
        this.nivelResplandor = cristalesInventario * 1.5;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public void setDireccion(Direccion direccion) {
        if (direccion != null) {
            this.direccion = direccion;
        }
    }

    public int getHp() {
        return hp;
    }

    public int getHpMax() {
        return hpMax;
    }

    public double getVelocidadBase() {
        return velocidadBase;
    }

    public int getCristalesInventario() {
        return cristalesInventario;
    }

    public double getNivelResplandor() {
        return nivelResplandor;
    }

    public boolean isEnCooldown() {
        return enCooldown;
    }

    public double getTiempoCooldownRestante() {
        return tiempoCooldownRestante;
    }

    public double getDuracionCooldown() {
        return duracionCooldown;
    }

    public double getTiempoRespawn() {
        return tiempoRespawn;
    }

    public boolean isVivo() {
        return vivo;
    }

    public double getSpawnX() {
        return spawnX;
    }

    public double getSpawnY() {
        return spawnY;
    }
}
