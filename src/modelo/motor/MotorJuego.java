package modelo.motor;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import modelo.consumibles.Consumible;
import modelo.consumibles.GestorConsumibles;
import modelo.entidades.Entidad;
import modelo.entidades.Jugador;
import modelo.entidades.Proyectil;
import modelo.entidades.Tanque;
import modelo.fabrica.FabricaHeroes;
import modelo.fabrica.TipoHeroe;
import modelo.ia.GuardiaIA;
import modelo.mapa.Cristal;
import modelo.mapa.Mapa;
import modelo.mapa.TipoCelda;
import modelo.modos.EstrategiaVictoria;
import modelo.modos.ModoExtraccion;
import modelo.modos.ModoSupervivencia;
import modelo.modos.ResultadoVictoria;
import modelo.modos.TipoModoJuego;
import modelo.mecanicas.GestorColisiones;
import red.protocolo.EstadoJuegoDTO;

/**
 * Motor autoritativo de Crystal Heist 2D.
 * Integra el modelo del mapa, héroes, colisiones, consumibles, Guardias IA
 * y estrategia de victoria, notificando a los observadores (Patrón Observer)
 * en cada tick del Game Loop.
 */
public class MotorJuego {

    public static final int MAX_JUGADORES = 3;
    public static final double COOLDOWN_DISPARO_PRIMARIO = 0.35;
    public static final double INTERVALO_ATAQUE_NUCLEO_SUPERVIVENCIA = 5.0;
    public static final int DANIO_HORDA_NUCLEO = 10;

    private Mapa mapa;
    private GestorConsumibles gestorConsumibles;
    private GestorColisiones gestorColisiones;
    private EstrategiaVictoria estrategiaVictoria;

    private final List<Jugador> jugadores;
    private final Map<Integer, String> coloresPersonalizados;
    private final Map<Integer, Double> cooldownDisparoPrimario;
    private final Map<Integer, Boolean> estadoVivoAnterior;
    private final List<Proyectil> proyectiles;
    private final List<GuardiaIA> guardias;
    private final Queue<AccionJugador> colaAcciones;
    private final List<ObservadorPartida> observadores;

    private long contadorTicks;
    private boolean enCurso;
    private boolean finalizadoNotificado;
    private double acumuladorAtaqueNucleo;
    private ResultadoVictoria ultimoResultado;

    public MotorJuego() {
        this(TipoModoJuego.EXTRACCION);
    }

    public MotorJuego(TipoModoJuego modoInicial) {
        this.jugadores = new ArrayList<>();
        this.coloresPersonalizados = new HashMap<>();
        this.cooldownDisparoPrimario = new HashMap<>();
        this.estadoVivoAnterior = new HashMap<>();
        this.proyectiles = new ArrayList<>();
        this.guardias = new ArrayList<>();
        this.colaAcciones = new ConcurrentLinkedQueue<>();
        this.observadores = new CopyOnWriteArrayList<>();
        configurarModo(modoInicial);
        reiniciarEntorno();
    }

    /**
     * Cambia la estrategia de victoria (Patrón Strategy) antes o al reiniciar una partida.
     */
    public synchronized void configurarModo(TipoModoJuego modo) {
        TipoModoJuego modoSeguro = (modo != null) ? modo : TipoModoJuego.EXTRACCION;
        if (modoSeguro == TipoModoJuego.SUPERVIVENCIA) {
            this.estrategiaVictoria = new ModoSupervivencia();
        } else {
            this.estrategiaVictoria = new ModoExtraccion();
        }
    }

    /**
     * Inicializa o reinicia el laberinto, los gestores, los Guardias IA y los contadores.
     */
    public synchronized void reiniciarEntorno() {
        this.mapa = new Mapa();
        this.gestorConsumibles = new GestorConsumibles();
        this.gestorColisiones = new GestorColisiones(gestorConsumibles);
        this.proyectiles.clear();
        this.colaAcciones.clear();
        this.cooldownDisparoPrimario.clear();
        this.estadoVivoAnterior.clear();
        this.contadorTicks = 0;
        this.enCurso = false;
        this.finalizadoNotificado = false;
        this.acumuladorAtaqueNucleo = 0.0;

        this.estrategiaVictoria.reiniciar();
        inicializarGuardiasIA();

        // Reubicar jugadores ya registrados en sus nuevos Spawn Points si existían
        List<Jugador> existentes = new ArrayList<>(jugadores);
        jugadores.clear();
        for (Jugador j : existentes) {
            Point spawn = mapa.getSpawnPoint(j.getId());
            double sx = (spawn != null) ? spawn.x : 1.0;
            double sy = (spawn != null) ? spawn.y : 1.0;
            Jugador nuevo = FabricaHeroes.crearHeroe(
                    FabricaHeroes.obtenerTipo(j), j.getId(), j.getNombre(), sx, sy);
            jugadores.add(nuevo);
            cooldownDisparoPrimario.put(nuevo.getId(), 0.0);
            estadoVivoAnterior.put(nuevo.getId(), true);
        }

        this.ultimoResultado = estrategiaVictoria.evaluar(jugadores, 0.0);
    }

    /**
     * Crea los Guardias IA en rutas de patrullaje transitables del laberinto.
     */
    private void inicializarGuardiasIA() {
        guardias.clear();

        List<Point> rutaNorte = Arrays.asList(
                new Point(1, 1),
                new Point(5, 1),
                new Point(5, 3),
                new Point(3, 3),
                new Point(3, 5),
                new Point(1, 5)
        );
        guardias.add(new GuardiaIA(1, 1.0, 1.0, rutaNorte));

        List<Point> rutaSur = Arrays.asList(
                new Point(1, 13),
                new Point(10, 13),
                new Point(19, 13),
                new Point(19, 9),
                new Point(15, 9),
                new Point(15, 13),
                new Point(5, 13),
                new Point(1, 9)
        );
        guardias.add(new GuardiaIA(2, 1.0, 13.0, rutaSur));

        // En Modo Supervivencia se añade un tercer guardia patrullando el anillo central
        if (estrategiaVictoria.getTipoModo() == TipoModoJuego.SUPERVIVENCIA) {
            List<Point> rutaCentral = Arrays.asList(
                    new Point(7, 5),
                    new Point(13, 5),
                    new Point(13, 9),
                    new Point(7, 9)
            );
            guardias.add(new GuardiaIA(3, 13.0, 5.0, rutaCentral));
        }
    }

    /**
     * Registra un nuevo jugador (1..3) utilizando el patrón Factory Method ({@link FabricaHeroes}).
     * Permite guardar desde ya su nombre y color personalizado para la interfaz gráfica.
     */
    public synchronized Jugador registrarJugador(String nombre, TipoHeroe tipoHeroe, String colorHex) {
        if (jugadores.size() >= MAX_JUGADORES) {
            return null;
        }
        int nuevoId = asignarSiguienteIdLibre();
        if (nuevoId == -1) {
            return null;
        }

        Point spawn = mapa.getSpawnPoint(nuevoId);
        double sx = (spawn != null) ? spawn.x : 1.0;
        double sy = (spawn != null) ? spawn.y : 1.0;

        Jugador jugador = FabricaHeroes.crearHeroe(tipoHeroe, nuevoId, nombre, sx, sy);
        jugadores.add(jugador);
        coloresPersonalizados.put(nuevoId, (colorHex != null && !colorHex.trim().isEmpty())
                ? colorHex.trim()
                : colorPorDefecto(nuevoId));
        cooldownDisparoPrimario.put(nuevoId, 0.0);
        estadoVivoAnterior.put(nuevoId, true);

        notificarEvento(jugador.getNombre() + " se unió como " + tipoHeroe.getNombreMostrar() + " (P" + nuevoId + ").");
        return jugador;
    }

    public synchronized void removerJugador(int jugadorId) {
        for (int i = jugadores.size() - 1; i >= 0; i--) {
            if (jugadores.get(i).getId() == jugadorId) {
                Jugador eliminado = jugadores.remove(i);
                eliminado.derramarCristales(mapa);
                coloresPersonalizados.remove(jugadorId);
                cooldownDisparoPrimario.remove(jugadorId);
                estadoVivoAnterior.remove(jugadorId);
                notificarEvento(eliminado.getNombre() + " abandonó la partida.");
                break;
            }
        }
    }

    private int asignarSiguienteIdLibre() {
        for (int candidato = 1; candidato <= MAX_JUGADORES; candidato++) {
            boolean usado = false;
            for (Jugador j : jugadores) {
                if (j.getId() == candidato) {
                    usado = true;
                    break;
                }
            }
            if (!usado) {
                return candidato;
            }
        }
        return -1;
    }

    private String colorPorDefecto(int id) {
        if (id == 1) {
            return "#3B82F6"; // Azul
        } else if (id == 2) {
            return "#10B981"; // Verde
        }
        return "#A855F7"; // Morado
    }

    public synchronized void iniciarPartida() {
        if (enCurso) {
            return;
        }
        this.enCurso = true;
        this.finalizadoNotificado = false;
        notificarEvento("¡Partida iniciada en " + estrategiaVictoria.getTipoModo().getNombreMostrar() + "!");
    }

    /**
     * Encola una acción proveniente de cualquier hilo de red de forma thread-safe.
     */
    public void encolarAccion(AccionJugador accion) {
        if (accion != null) {
            colaAcciones.offer(accion);
        }
    }

    /**
     * Avanza la simulación un tick completo (ej. deltaTime = 0.05s a 20 TPS).
     */
    public synchronized EstadoJuegoDTO actualizarTick(double deltaTime) {
        if (!enCurso || (ultimoResultado != null && ultimoResultado.isTerminado())) {
            EstadoJuegoDTO snapshot = construirEstadoDTO();
            notificarEstado(snapshot);
            return snapshot;
        }

        contadorTicks++;

        // 1. Procesar cola de acciones de los clientes
        procesarAccionesEncoladas();

        // 2. Actualizar temporizadores de jugadores (respawn, cooldown, escudo, consumibles)
        for (Jugador jugador : jugadores) {
            double cdDisparo = cooldownDisparoPrimario.getOrDefault(jugador.getId(), 0.0);
            if (cdDisparo > 0.0) {
                cooldownDisparoPrimario.put(jugador.getId(), Math.max(0.0, cdDisparo - deltaTime));
            }

            boolean reaparecio = jugador.actualizarRespawn(deltaTime);
            if (reaparecio) {
                estadoVivoAnterior.put(jugador.getId(), true);
                notificarEvento(jugador.getNombre() + " ha reaparecido en su base.");
            }
            jugador.actualizarCooldown(deltaTime);
            if (jugador instanceof Tanque) {
                ((Tanque) jugador).actualizarEscudo(deltaTime);
            }
        }
        gestorConsumibles.actualizarEfectos(jugadores, deltaTime);

        // 3. Actualizar Núcleo de Energía (generación periódica de cristales)
        mapa.actualizar();

        // 4. Actualizar proyectiles y colisiones
        gestorColisiones.actualizarProyectiles(proyectiles, mapa, jugadores);

        // 5. Actualizar Guardias IA (Patrullaje / Persecución / Colisiones)
        for (GuardiaIA guardia : guardias) {
            guardia.actualizar(mapa, jugadores, deltaTime);
        }

        // En Modo Supervivencia, los guardias cercanos al núcleo (o la horda periódica) desgastan el Núcleo
        if (estrategiaVictoria.getTipoModo() == TipoModoJuego.SUPERVIVENCIA) {
            acumuladorAtaqueNucleo += deltaTime;
            if (acumuladorAtaqueNucleo >= INTERVALO_ATAQUE_NUCLEO_SUPERVIVENCIA) {
                acumuladorAtaqueNucleo -= INTERVALO_ATAQUE_NUCLEO_SUPERVIVENCIA;
                estrategiaVictoria.registrarDanioNucleo(DANIO_HORDA_NUCLEO);
            }
        }

        // 6. Detectar transiciones de muerte para notificar a la Estrategia de Victoria
        for (Jugador jugador : jugadores) {
            boolean estabaVivo = estadoVivoAnterior.getOrDefault(jugador.getId(), true);
            if (estabaVivo && !jugador.isVivo()) {
                estadoVivoAnterior.put(jugador.getId(), false);
                estrategiaVictoria.registrarMuerteJugador(jugador);
                notificarEvento(jugador.getNombre() + " fue eliminado (Respawn: 5s).");
            }
        }

        // 7. Recolección de cristales, consumibles y entrega en Zona de Escape
        gestorColisiones.procesarRecoleccionCristales(jugadores, mapa);
        gestorConsumibles.procesarRecoleccionTodos(jugadores);
        procesarEntregasEnZonasDeEscape();

        // 8. Evaluar condición de victoria (Patrón Strategy)
        ultimoResultado = estrategiaVictoria.evaluar(jugadores, deltaTime);

        EstadoJuegoDTO snapshot = construirEstadoDTO();
        notificarEstado(snapshot);

        if (ultimoResultado.isTerminado() && !finalizadoNotificado) {
            finalizadoNotificado = true;
            enCurso = false;
            notificarFinPartida(ultimoResultado);
        }

        return snapshot;
    }

    private void procesarAccionesEncoladas() {
        AccionJugador accion;
        while ((accion = colaAcciones.poll()) != null) {
            Jugador jugador = buscarJugadorPorId(accion.getJugadorId());
            if (jugador == null || !jugador.isVivo()) {
                continue;
            }

            if (accion.getTipo() == AccionJugador.TipoAccion.MOVER && accion.getDireccion() != null) {
                int destinoPrevX = (int) Math.round(jugador.getX() + accion.getDireccion().getDeltaX() * jugador.getVelocidadActual());
                int destinoPrevY = (int) Math.round(jugador.getY() + accion.getDireccion().getDeltaY() * jugador.getVelocidadActual());
                boolean eraBloque = mapa.esCoordenadaValida(destinoPrevX, destinoPrevY)
                        && mapa.getCelda(destinoPrevX, destinoPrevY) == TipoCelda.BLOQUE_DESTRUCTIBLE;

                jugador.mover(accion.getDireccion(), mapa);

                // Si el Tanque embistió y destruyó un bloque, puede aparecer un consumible
                if (eraBloque && mapa.getCelda(destinoPrevX, destinoPrevY) == TipoCelda.PASILLO) {
                    gestorConsumibles.intentarGenerarAlRomperBloque(destinoPrevX, destinoPrevY);
                }
            } else if (accion.getTipo() == AccionJugador.TipoAccion.DISPARAR) {
                double cd = cooldownDisparoPrimario.getOrDefault(jugador.getId(), 0.0);
                if (cd <= 0.0) {
                    Proyectil p = jugador.dispararPrimario();
                    if (p != null) {
                        proyectiles.add(p);
                        cooldownDisparoPrimario.put(jugador.getId(), COOLDOWN_DISPARO_PRIMARIO);
                    }
                }
            } else if (accion.getTipo() == AccionJugador.TipoAccion.HABILIDAD) {
                List<Entidad> nuevasEntidades = new ArrayList<>();
                boolean activada = jugador.usarHabilidadEspecial(mapa, nuevasEntidades);
                if (activada) {
                    for (Entidad e : nuevasEntidades) {
                        if (e instanceof Proyectil) {
                            proyectiles.add((Proyectil) e);
                        }
                    }
                    notificarEvento(jugador.getNombre() + " activó su habilidad especial.");
                }
            }
        }
    }

    private void procesarEntregasEnZonasDeEscape() {
        for (Jugador jugador : jugadores) {
            if (!jugador.isVivo() || jugador.getCristalesInventario() <= 0) {
                continue;
            }
            TipoCelda celdaActual = mapa.getCelda(jugador.getCeldaX(), jugador.getCeldaY());
            TipoCelda zonaPropia = mapa.getZonaEscapeJugador(jugador.getId());
            if (celdaActual != null && celdaActual == zonaPropia) {
                int entregados = jugador.entregarCristales();
                if (entregados > 0) {
                    estrategiaVictoria.registrarDeposito(jugador, entregados);
                    notificarEvento(jugador.getNombre() + " depositó " + entregados
                            + " cristal(es). Total: " + estrategiaVictoria.getCristalesDepositados(jugador.getId()));
                }
            }
        }
    }

    public synchronized EstadoJuegoDTO construirEstadoDTO() {
        EstadoJuegoDTO dto = new EstadoJuegoDTO();
        dto.tick = contadorTicks;
        dto.modoJuego = estrategiaVictoria.getTipoModo().name();
        dto.enCurso = enCurso;

        ResultadoVictoria res = (ultimoResultado != null)
                ? ultimoResultado
                : estrategiaVictoria.evaluar(jugadores, 0.0);

        dto.terminado = res.isTerminado();
        dto.ganadorId = res.getGanadorId();
        dto.mensajeEstado = res.getMensaje();
        dto.enCuentaRegresiva = res.isEnCuentaRegresiva();
        dto.idLiderCuentaRegresiva = res.getIdLiderCuentaRegresiva();
        dto.tiempoCuentaRegresiva = res.getTiempoCuentaRegresiva();
        dto.tiempoGlobalRestante = res.getTiempoGlobalRestante();
        dto.hpNucleo = res.getHpNucleo();
        dto.hpNucleoMax = res.getHpNucleoMax();
        dto.cristalesObjetivo = res.getCristalesObjetivo();
        dto.cristalesTotalesEquipo = res.getCristalesTotalesEquipo();
        dto.columnas = mapa.getColumnas();
        dto.filas = mapa.getFilas();
        dto.mapaCodificado = codificarMapa();

        for (Jugador j : jugadores) {
            EstadoJuegoDTO.JugadorDTO jdto = new EstadoJuegoDTO.JugadorDTO();
            jdto.id = j.getId();
            jdto.nombre = j.getNombre();
            jdto.tipoHeroe = FabricaHeroes.obtenerTipo(j).name();
            jdto.colorHex = coloresPersonalizados.getOrDefault(j.getId(), colorPorDefecto(j.getId()));
            jdto.x = j.getX();
            jdto.y = j.getY();
            jdto.direccion = j.getDireccion().name();
            jdto.hp = j.getHp();
            jdto.hpMax = j.getHpMax();
            jdto.cristalesInventario = j.getCristalesInventario();
            jdto.cristalesDepositados = estrategiaVictoria.getCristalesDepositados(j.getId());
            jdto.nivelResplandor = j.getNivelResplandor();
            jdto.vivo = j.isVivo();
            jdto.enCooldown = j.isEnCooldown();
            jdto.tiempoCooldown = j.getTiempoCooldownRestante();
            jdto.tiempoRespawn = j.getTiempoRespawn();
            jdto.escudoActivo = (j instanceof Tanque) && ((Tanque) j).isEscudoActivo();
            jdto.propulsorActivo = j.isPropulsorActivo();
            jdto.supercargadorActivo = j.isSupercargadorActivo();
            jdto.camuflajeActivo = j.isCamuflajeActivo();
            dto.jugadores.add(jdto);
        }

        for (GuardiaIA g : guardias) {
            EstadoJuegoDTO.GuardiaDTO gdto = new EstadoJuegoDTO.GuardiaDTO();
            gdto.id = g.getId();
            gdto.x = g.getX();
            gdto.y = g.getY();
            gdto.direccion = g.getDireccion().name();
            gdto.estado = g.getNombreEstado();
            gdto.idObjetivo = g.getIdObjetivoActual();
            dto.guardias.add(gdto);
        }

        for (Proyectil p : proyectiles) {
            if (!p.isActiva()) {
                continue;
            }
            EstadoJuegoDTO.ProyectilDTO pdto = new EstadoJuegoDTO.ProyectilDTO();
            pdto.idDueno = p.getIdDueno();
            pdto.x = p.getX();
            pdto.y = p.getY();
            pdto.direccion = p.getDireccion().name();
            pdto.perforante = p.esPerforante();
            dto.proyectiles.add(pdto);
        }

        for (Cristal c : mapa.getCristalesEnSuelo()) {
            EstadoJuegoDTO.CristalDTO cdto = new EstadoJuegoDTO.CristalDTO();
            cdto.id = c.getId();
            cdto.x = c.getX();
            cdto.y = c.getY();
            dto.cristales.add(cdto);
        }

        for (Consumible c : gestorConsumibles.getConsumiblesActivos()) {
            EstadoJuegoDTO.ConsumibleDTO cdto = new EstadoJuegoDTO.ConsumibleDTO();
            cdto.id = c.getId();
            cdto.x = c.getX();
            cdto.y = c.getY();
            cdto.tipo = c.getTipo().name();
            dto.consumibles.add(cdto);
        }

        return dto;
    }

    private String codificarMapa() {
        StringBuilder sb = new StringBuilder(mapa.getFilas() * mapa.getColumnas());
        for (int fila = 0; fila < mapa.getFilas(); fila++) {
            for (int col = 0; col < mapa.getColumnas(); col++) {
                TipoCelda celda = mapa.getCelda(col, fila);
                if (celda == TipoCelda.MURO_FIJO) {
                    sb.append('#');
                } else if (celda == TipoCelda.BLOQUE_DESTRUCTIBLE) {
                    sb.append('B');
                } else if (celda == TipoCelda.NUCLEO_ENERGIA) {
                    sb.append('N');
                } else if (celda == TipoCelda.ZONA_ESCAPE_Z1) {
                    sb.append('1');
                } else if (celda == TipoCelda.ZONA_ESCAPE_Z2) {
                    sb.append('2');
                } else if (celda == TipoCelda.ZONA_ESCAPE_Z3) {
                    sb.append('3');
                } else if (celda == TipoCelda.TRAMPA_MURO) {
                    sb.append('T');
                } else {
                    sb.append('.');
                }
            }
        }
        return sb.toString();
    }

    public void agregarObservador(ObservadorPartida observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void removerObservador(ObservadorPartida observador) {
        observadores.remove(observador);
    }

    private void notificarEstado(EstadoJuegoDTO estado) {
        for (ObservadorPartida obs : observadores) {
            obs.onEstadoActualizado(estado);
        }
    }

    private void notificarEvento(String mensaje) {
        for (ObservadorPartida obs : observadores) {
            obs.onEvento(mensaje);
        }
    }

    private void notificarFinPartida(ResultadoVictoria resultado) {
        for (ObservadorPartida obs : observadores) {
            obs.onPartidaFinalizada(resultado);
        }
    }

    public synchronized Jugador buscarJugadorPorId(int id) {
        for (Jugador j : jugadores) {
            if (j.getId() == id) {
                return j;
            }
        }
        return null;
    }

    public Mapa getMapa() {
        return mapa;
    }

    public List<Jugador> getJugadores() {
        return jugadores;
    }

    public List<GuardiaIA> getGuardias() {
        return guardias;
    }

    public List<Proyectil> getProyectiles() {
        return proyectiles;
    }

    public EstrategiaVictoria getEstrategiaVictoria() {
        return estrategiaVictoria;
    }

    public boolean isEnCurso() {
        return enCurso;
    }

    public long getContadorTicks() {
        return contadorTicks;
    }
}
