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
import modelo.mapa.TipoEscenario;
import modelo.modos.EstrategiaVictoria;
import modelo.modos.ModoExtraccion;
import modelo.modos.ModoSupervivencia;
import modelo.modos.ResultadoVictoria;
import modelo.modos.TipoModoJuego;
import modelo.mecanicas.GestorColisiones;
import red.protocolo.EstadoJuegoDTO;

/**
 * Motor autoritativo de Crystal Heist 2D.
 * Integra los 3 escenarios por dificultad (HIELO, DESIERTO, FUEGO), héroes,
 * colisiones, consumibles, Guardias IA Rinzler, puntuación dinámica y estrategia de victoria.
 */
public class MotorJuego {

    public static final int MAX_JUGADORES = 3;
    public static final double COOLDOWN_DISPARO_PRIMARIO = 0.35;
    public static final double INTERVALO_ATAQUE_NUCLEO_SUPERVIVENCIA = 5.0;
    public static final int DANIO_HORDA_NUCLEO = 10;

    public static final int PTS_RECOGER_CRISTAL = 50;
    public static final int PTS_DEPOSITAR_CRISTAL = 150;
    public static final int PTS_USAR_HABILIDAD = 100;
    public static final int PTS_CONSUMIBLE = 25;
    public static final int PTS_ELIMINAR_GUARDIA = 200;
    public static final double RADIO_IMPACTO_GUARDIA = 0.72;

    private TipoEscenario escenarioActual;
    private Mapa mapa;
    private GestorConsumibles gestorConsumibles;
    private GestorColisiones gestorColisiones;
    private EstrategiaVictoria estrategiaVictoria;

    private final List<Jugador> jugadores;
    private final Map<Integer, String> coloresPersonalizados;
    private final Map<Integer, Integer> puntosPorJugador;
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
        this(TipoModoJuego.EXTRACCION, TipoEscenario.HIELO);
    }

    public MotorJuego(TipoModoJuego modoInicial) {
        this(modoInicial, TipoEscenario.HIELO);
    }

    public MotorJuego(TipoModoJuego modoInicial, TipoEscenario escenarioInicial) {
        this.jugadores = new ArrayList<>();
        this.coloresPersonalizados = new HashMap<>();
        this.puntosPorJugador = new HashMap<>();
        this.cooldownDisparoPrimario = new HashMap<>();
        this.estadoVivoAnterior = new HashMap<>();
        this.proyectiles = new ArrayList<>();
        this.guardias = new ArrayList<>();
        this.colaAcciones = new ConcurrentLinkedQueue<>();
        this.observadores = new CopyOnWriteArrayList<>();
        this.escenarioActual = (escenarioInicial != null) ? escenarioInicial : TipoEscenario.HIELO;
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
     * Cambia el escenario/dificultad (HIELO, DESIERTO o FUEGO).
     */
    public synchronized void configurarEscenario(TipoEscenario escenario) {
        this.escenarioActual = (escenario != null) ? escenario : TipoEscenario.HIELO;
    }

    /**
     * Inicializa o reinicia el laberinto del escenario actual, gestores, Guardias IA y puntos.
     */
    public synchronized void reiniciarEntorno() {
        this.mapa = new Mapa(escenarioActual);
        this.gestorConsumibles = new GestorConsumibles();
        this.gestorColisiones = new GestorColisiones(gestorConsumibles);
        this.proyectiles.clear();
        this.colaAcciones.clear();
        this.cooldownDisparoPrimario.clear();
        this.estadoVivoAnterior.clear();
        this.puntosPorJugador.clear();
        this.contadorTicks = 0;
        this.enCurso = false;
        this.finalizadoNotificado = false;
        this.acumuladorAtaqueNucleo = 0.0;

        this.estrategiaVictoria.reiniciar();
        inicializarGuardiasIA();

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
            puntosPorJugador.put(nuevo.getId(), 0);
        }

        this.ultimoResultado = estrategiaVictoria.evaluar(jugadores, 0.0);
    }

    /**
     * Configura los Guardias IA Rinzler con rutas verificadas y dificultad acorde al escenario.
     */
    private void inicializarGuardiasIA() {
        guardias.clear();

        if (escenarioActual == TipoEscenario.DESIERTO) {
            agregarGuardiaConfigurado(1, 8, 1, Arrays.asList(
                    new Point(8, 1), new Point(13, 1), new Point(13, 3), new Point(8, 3)));
            agregarGuardiaConfigurado(2, 6, 5, Arrays.asList(
                    new Point(6, 5), new Point(13, 5), new Point(13, 7), new Point(15, 7), new Point(15, 5)));
            agregarGuardiaConfigurado(3, 12, 13, Arrays.asList(
                    new Point(12, 13), new Point(19, 13), new Point(19, 8), new Point(17, 9)));
        } else if (escenarioActual == TipoEscenario.FUEGO) {
            agregarGuardiaConfigurado(1, 7, 1, Arrays.asList(
                    new Point(7, 1), new Point(7, 5), new Point(13, 5), new Point(13, 1)));
            agregarGuardiaConfigurado(2, 7, 7, Arrays.asList(
                    new Point(7, 7), new Point(13, 7), new Point(13, 11), new Point(17, 11)));
            agregarGuardiaConfigurado(3, 1, 7, Arrays.asList(
                    new Point(1, 7), new Point(1, 13), new Point(7, 13), new Point(3, 11)));
        } else {
            // HIELO (Fácil)
            agregarGuardiaConfigurado(1, 1, 1, Arrays.asList(
                    new Point(1, 1), new Point(5, 1), new Point(5, 3),
                    new Point(3, 3), new Point(3, 5), new Point(1, 5)));
            agregarGuardiaConfigurado(2, 1, 13, Arrays.asList(
                    new Point(1, 13), new Point(10, 13), new Point(19, 13),
                    new Point(19, 9), new Point(15, 9), new Point(15, 13), new Point(5, 13), new Point(1, 9)));
            if (estrategiaVictoria.getTipoModo() == TipoModoJuego.SUPERVIVENCIA) {
                agregarGuardiaConfigurado(3, 13, 5, Arrays.asList(
                        new Point(7, 5), new Point(13, 5), new Point(13, 9), new Point(7, 9)));
            }
        }
    }

    private void agregarGuardiaConfigurado(int id, int x, int y, List<Point> ruta) {
        GuardiaIA guardia = new GuardiaIA(id, x, y, ruta);
        guardia.setVelocidadBase(escenarioActual.getVelocidadGuardias());
        guardia.setRadioVisionBase(escenarioActual.getRadioVisionGuardias());
        guardia.setDanioColision(escenarioActual.getDanioGuardias());
        guardia.setHpMax(escenarioActual.getHpGuardias());
        guardias.add(guardia);
    }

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

        TipoHeroe tipoSeguro = (tipoHeroe != null) ? tipoHeroe : TipoHeroe.TIRADOR;
        Jugador jugador = FabricaHeroes.crearHeroe(tipoSeguro, nuevoId, nombre, sx, sy);
        jugadores.add(jugador);
        coloresPersonalizados.put(nuevoId, (colorHex != null && !colorHex.trim().isEmpty())
                ? colorHex.trim()
                : tipoSeguro.getColorTemaHex());
        cooldownDisparoPrimario.put(nuevoId, 0.0);
        estadoVivoAnterior.put(nuevoId, true);
        puntosPorJugador.put(nuevoId, 0);

        notificarEvento("P" + nuevoId + " " + jugador.getNombre() + " [" + tipoSeguro.getNombreClave()
                + "] ingresó a La Red: " + tipoSeguro.getFraseEntrada());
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
                puntosPorJugador.remove(jugadorId);
                notificarEvento("P" + jugadorId + " " + eliminado.getNombre() + " se desconectó de La Red.");
                break;
            }
        }
    }

    private void sumarPuntos(int jugadorId, int puntos) {
        if (puntos > 0) {
            puntosPorJugador.put(jugadorId, puntosPorJugador.getOrDefault(jugadorId, 0) + puntos);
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

    public synchronized void iniciarPartida() {
        if (enCurso) {
            return;
        }
        this.enCurso = true;
        this.finalizadoNotificado = false;
        notificarEvento(escenarioActual.getDialogoEntrada());
        notificarEvento("Modalidad: " + estrategiaVictoria.getTipoModo().getNombreMostrar());
    }

    public void encolarAccion(AccionJugador accion) {
        if (accion != null) {
            colaAcciones.offer(accion);
        }
    }

    public synchronized EstadoJuegoDTO actualizarTick(double deltaTime) {
        if (!enCurso || (ultimoResultado != null && ultimoResultado.isTerminado())) {
            EstadoJuegoDTO snapshot = construirEstadoDTO();
            notificarEstado(snapshot);
            return snapshot;
        }

        contadorTicks++;

        // 1. Procesar cola de acciones
        procesarAccionesEncoladas();

        // 2. Actualizar temporizadores de jugadores
        for (Jugador jugador : jugadores) {
            double cdDisparo = cooldownDisparoPrimario.getOrDefault(jugador.getId(), 0.0);
            if (cdDisparo > 0.0) {
                cooldownDisparoPrimario.put(jugador.getId(), Math.max(0.0, cdDisparo - deltaTime));
            }

            boolean reaparecio = jugador.actualizarRespawn(deltaTime);
            if (reaparecio) {
                estadoVivoAnterior.put(jugador.getId(), true);
                notificarEvento("P" + jugador.getId() + " " + jugador.getNombre() + " reapareció en su Portal P" + jugador.getId() + ".");
            }
            jugador.actualizarCooldown(deltaTime);
            if (jugador instanceof Tanque) {
                ((Tanque) jugador).actualizarEscudo(deltaTime);
            }
        }
        gestorConsumibles.actualizarEfectos(jugadores, deltaTime);

        // 3. Núcleo de Energía
        mapa.actualizar();

        // 4. Proyectiles y colisiones (contra bloques, rivales y Guardias IA Rinzler)
        gestorColisiones.actualizarProyectiles(proyectiles, mapa, jugadores);
        procesarColisionesProyectilesConGuardias();

        // 5. Guardias IA Rinzler (movimiento, ataques y respawn de 10s si fueron eliminados)
        for (GuardiaIA guardia : guardias) {
            boolean estabaEliminado = !guardia.isVivo();
            guardia.actualizar(mapa, jugadores, deltaTime);
            if (estabaEliminado && guardia.isVivo()) {
                notificarEvento("Un Centinela Rinzler ha reaparecido en La Red.");
            }
        }

        if (estrategiaVictoria.getTipoModo() == TipoModoJuego.SUPERVIVENCIA) {
            acumuladorAtaqueNucleo += deltaTime;
            if (acumuladorAtaqueNucleo >= INTERVALO_ATAQUE_NUCLEO_SUPERVIVENCIA) {
                acumuladorAtaqueNucleo -= INTERVALO_ATAQUE_NUCLEO_SUPERVIVENCIA;
                estrategiaVictoria.registrarDanioNucleo(DANIO_HORDA_NUCLEO);
            }
        }

        // 6. Transiciones de eliminación
        for (Jugador jugador : jugadores) {
            boolean estabaVivo = estadoVivoAnterior.getOrDefault(jugador.getId(), true);
            if (estabaVivo && !jugador.isVivo()) {
                estadoVivoAnterior.put(jugador.getId(), false);
                estrategiaVictoria.registrarMuerteJugador(jugador);
                notificarEvento("¡PROGRAMA ELIMINADO! P" + jugador.getId() + " " + jugador.getNombre() + " en respawn (5s).");
            }
        }

        // 7. Recolección de cristales y consumibles (con puntuación)
        for (Jugador jugador : jugadores) {
            Cristal recogido = gestorColisiones.procesarColisionJugadorCristal(jugador, mapa);
            if (recogido != null) {
                sumarPuntos(jugador.getId(), PTS_RECOGER_CRISTAL);
            }
            Consumible bonus = gestorConsumibles.procesarRecoleccion(jugador);
            if (bonus != null) {
                sumarPuntos(jugador.getId(), PTS_CONSUMIBLE);
                notificarEvento("P" + jugador.getId() + " recogió " + bonus.getTipo().name() + " (+" + PTS_CONSUMIBLE + " pts).");
            }
        }
        procesarEntregasEnZonasDeEscape();

        // 8. Evaluar condición de victoria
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

    private void procesarColisionesProyectilesConGuardias() {
        for (int i = proyectiles.size() - 1; i >= 0; i--) {
            Proyectil p = proyectiles.get(i);
            if (p == null || !p.isActiva()) {
                continue;
            }
            for (GuardiaIA guardia : guardias) {
                if (guardia == null || !guardia.isVivo()) {
                    continue;
                }
                boolean mismaCelda = (p.getCeldaX() == guardia.getCeldaX() && p.getCeldaY() == guardia.getCeldaY());
                double dist = Math.hypot(p.getX() - guardia.getX(), p.getY() - guardia.getY());
                if (mismaCelda || dist <= RADIO_IMPACTO_GUARDIA) {
                    boolean eliminado = guardia.recibirDanio(p.getDanio());
                    if (eliminado) {
                        sumarPuntos(p.getIdDueno(), PTS_ELIMINAR_GUARDIA);
                        notificarEvento("¡RINZLER ELIMINADO por P" + p.getIdDueno()
                                + " (+" + PTS_ELIMINAR_GUARDIA + " pts)! Reaparece en 10s.");
                    }
                    if (!p.esPerforante()) {
                        p.destruir();
                        proyectiles.remove(i);
                    }
                    break;
                }
            }
        }
    }

    private void procesarAccionesEncoladas() {
        Map<Integer, modelo.entidades.Direccion> ultimoMovimientoPorJugador = new HashMap<>();
        AccionJugador accion;
        while ((accion = colaAcciones.poll()) != null) {
            Jugador jugador = buscarJugadorPorId(accion.getJugadorId());
            if (jugador == null || !jugador.isVivo()) {
                continue;
            }

            if (accion.getTipo() == AccionJugador.TipoAccion.MOVER && accion.getDireccion() != null) {
                // Evita saltos dobles por jitter de red: aplica un paso suave por tick
                ultimoMovimientoPorJugador.put(jugador.getId(), accion.getDireccion());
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
                    sumarPuntos(jugador.getId(), PTS_USAR_HABILIDAD);
                    TipoHeroe tipo = FabricaHeroes.obtenerTipo(jugador);
                    notificarEvento("P" + jugador.getId() + " " + tipo.getNombreClave()
                            + " activó " + tipo.getNombrePoder() + " (+" + PTS_USAR_HABILIDAD + " pts)!");
                }
            }
        }

        // Ejecutar el movimiento suave con asistencia en esquinas de pasillo
        for (Map.Entry<Integer, modelo.entidades.Direccion> entry : ultimoMovimientoPorJugador.entrySet()) {
            Jugador jugador = buscarJugadorPorId(entry.getKey());
            modelo.entidades.Direccion dir = entry.getValue();
            if (jugador == null || !jugador.isVivo() || dir == null) {
                continue;
            }

            aplicarAsistenciaEsquina(jugador, dir);

            int destinoPrevX = (int) Math.round(jugador.getX() + dir.getDeltaX() * jugador.getVelocidadActual());
            int destinoPrevY = (int) Math.round(jugador.getY() + dir.getDeltaY() * jugador.getVelocidadActual());
            boolean eraBloque = mapa.esCoordenadaValida(destinoPrevX, destinoPrevY)
                    && mapa.getCelda(destinoPrevX, destinoPrevY) == TipoCelda.BLOQUE_DESTRUCTIBLE;

            jugador.mover(dir, mapa);

            if (eraBloque && mapa.getCelda(destinoPrevX, destinoPrevY) == TipoCelda.PASILLO) {
                gestorConsumibles.intentarGenerarAlRomperBloque(destinoPrevX, destinoPrevY);
            }
        }
    }

    /**
     * Alinea suavemente al jugador al centro del pasillo perpendicular para que
     * girar en esquinas sea fluido y nunca se atasque contra los bordes de los muros.
     */
    private void aplicarAsistenciaEsquina(Jugador jugador, modelo.entidades.Direccion dir) {
        double vel = jugador.getVelocidadActual();
        if (dir.getDeltaY() != 0) {
            double centroX = Math.round(jugador.getX());
            int nextY = (int) Math.round(jugador.getY() + dir.getDeltaY() * vel);
            if (mapa.esTransitable((int) centroX, nextY)) {
                double diff = centroX - jugador.getX();
                if (Math.abs(diff) <= 0.42) {
                    double ajuste = Math.signum(diff) * Math.min(Math.abs(diff), vel * 0.85);
                    jugador.setX(jugador.getX() + ajuste);
                }
            }
        } else if (dir.getDeltaX() != 0) {
            double centroY = Math.round(jugador.getY());
            int nextX = (int) Math.round(jugador.getX() + dir.getDeltaX() * vel);
            if (mapa.esTransitable(nextX, (int) centroY)) {
                double diff = centroY - jugador.getY();
                if (Math.abs(diff) <= 0.42) {
                    double ajuste = Math.signum(diff) * Math.min(Math.abs(diff), vel * 0.85);
                    jugador.setY(jugador.getY() + ajuste);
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
                    int ganancia = entregados * PTS_DEPOSITAR_CRISTAL;
                    sumarPuntos(jugador.getId(), ganancia);
                    int total = estrategiaVictoria.getCristalesDepositados(jugador.getId());
                    int faltan = Math.max(0, estrategiaVictoria.getCristalesObjetivo() - total);
                    notificarEvento("P" + jugador.getId() + " depositó " + entregados
                            + " ♦ en Portal P" + jugador.getId() + " (+" + ganancia + " pts) • Faltan " + faltan + ".");
                }
            }
        }
    }

    public synchronized EstadoJuegoDTO construirEstadoDTO() {
        EstadoJuegoDTO dto = new EstadoJuegoDTO();
        dto.tick = contadorTicks;
        dto.modoJuego = estrategiaVictoria.getTipoModo().name();
        dto.escenario = escenarioActual.name();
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
            TipoHeroe tipo = FabricaHeroes.obtenerTipo(j);
            jdto.tipoHeroe = tipo.name();
            jdto.colorHex = coloresPersonalizados.getOrDefault(j.getId(), tipo.getColorTemaHex());
            jdto.x = j.getX();
            jdto.y = j.getY();
            jdto.direccion = j.getDireccion().name();
            jdto.hp = j.getHp();
            jdto.hpMax = j.getHpMax();
            jdto.cristalesInventario = j.getCristalesInventario();
            jdto.cristalesDepositados = estrategiaVictoria.getCristalesDepositados(j.getId());
            jdto.puntos = puntosPorJugador.getOrDefault(j.getId(), 0);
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
            gdto.hp = g.getHp();
            gdto.hpMax = g.getHpMax();
            gdto.vivo = g.isVivo();
            gdto.tiempoRespawn = g.getTiempoRespawn();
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

    public TipoEscenario getEscenarioActual() {
        return escenarioActual;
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
