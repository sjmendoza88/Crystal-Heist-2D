package pruebas;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import modelo.entidades.Direccion;
import modelo.entidades.Jugador;
import modelo.fabrica.FabricaHeroes;
import modelo.fabrica.TipoHeroe;
import modelo.ia.BuscadorRutaBFS;
import modelo.ia.GuardiaIA;
import modelo.mapa.Mapa;
import modelo.mapa.TipoEscenario;
import modelo.modos.ModoExtraccion;
import modelo.modos.ModoSupervivencia;
import modelo.modos.ResultadoVictoria;
import modelo.motor.MotorJuego;

/**
 * Prueba integral de los patrones Factory Method, Strategy (BFS y Victoria)
 * y State (Guardia IA: Patrullaje <-> Persecución).
 */
public class PruebaIAyVictoria {

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("FALLO EN PRUEBA: " + mensaje);
        }
        System.out.println("  [OK] " + mensaje);
    }

    public static void main(String[] args) {
        System.out.println("===================================================");
        System.out.println("  PRUEBA CRYSTAL HEIST 2D (IA + PATRONES + MODOS)  ");
        System.out.println("===================================================\n");

        Mapa mapa = new Mapa();

        // 1. Factory Method
        System.out.println("[1] Patrón Factory Method (FabricaHeroes):");
        Jugador p1 = FabricaHeroes.crearHeroe(TipoHeroe.TIRADOR, 1, "Sebastian", 10, 1);
        Jugador p2 = FabricaHeroes.crearHeroe(TipoHeroe.TANQUE, 2, "Christian", 1, 7);
        Jugador p3 = FabricaHeroes.crearHeroe(TipoHeroe.SABOTEADOR, 3, "Camila", 19, 7);
        verificar(FabricaHeroes.obtenerTipo(p1) == TipoHeroe.TIRADOR, "P1 creado como TIRADOR");
        verificar(FabricaHeroes.obtenerTipo(p2) == TipoHeroe.TANQUE, "P2 creado como TANQUE");
        verificar(FabricaHeroes.obtenerTipo(p3) == TipoHeroe.SABOTEADOR, "P3 creado como SABOTEADOR");

        // 2. Strategy Pathfinding BFS + desvío por TRAMPA_MURO del Saboteador
        System.out.println("\n[2] Patrón Strategy (BuscadorRutaBFS y desvío por TRAMPA_MURO):");
        BuscadorRutaBFS bfs = new BuscadorRutaBFS();
        List<Point> rutaLibre = bfs.calcularRuta(mapa, 1, 1, 5, 1);
        verificar(rutaLibre.size() == 4, "Ruta directa (1,1)->(5,1) tiene longitud 4");
        verificar(bfs.calcularSiguientePaso(mapa, 1, 1, 5, 1) == Direccion.DERECHA, "Primer paso es DERECHA");

        mapa.colocarTrampaMuro(3, 1);
        List<Point> rutaDesviada = bfs.calcularRuta(mapa, 1, 1, 5, 1);
        verificar(rutaDesviada.size() > 4, "Con TRAMPA_MURO en (3,1), BFS recalcula ruta alterna (" + rutaDesviada.size() + " pasos)");
        verificar(bfs.calcularSiguientePaso(mapa, 1, 1, 5, 1) == Direccion.ABAJO, "BFS esquiva la trampa bajando por (1,2)");

        // 3. State Pattern en GuardiaIA (Patrullaje -> Persecución -> Camuflaje -> Patrullaje)
        System.out.println("\n[3] Patrón State en GuardiaIA (Visión, Resplandor, Persecución y Camuflaje):");
        Mapa mapaIA = new Mapa();
        GuardiaIA guardia = new GuardiaIA(1, 1.0, 1.0, Arrays.asList(new Point(1, 1), new Point(5, 1)));
        List<Jugador> jugadores = new ArrayList<>();
        Jugador objetivo = FabricaHeroes.crearHeroe(TipoHeroe.TIRADOR, 1, "Target", 8.0, 1.0);
        jugadores.add(objetivo);

        verificar("PATRULLAJE".equals(guardia.getNombreEstado()), "Guardia inicia en PATRULLAJE");
        guardia.actualizar(mapaIA, jugadores, 0.05);
        verificar("PATRULLAJE".equals(guardia.getNombreEstado()), "Jugador a distancia 7 sin cristales no es detectado aún");

        // Acumular cristales aumenta el resplandor y amplía el radio de detección del guardia
        for (int i = 0; i < 4; i++) {
            objetivo.agregarCristalInventario(); // resplandor = 6.0 -> radio total = 4.5 + 6.0 = 10.5
        }
        guardia.actualizar(mapaIA, jugadores, 0.05);
        verificar("PERSECUCION".equals(guardia.getNombreEstado()),
                "Resplandor por 4 cristales delata al jugador y cambia el guardia a PERSECUCION");
        verificar(guardia.getVelocidadActual() > guardia.getVelocidadBase(),
                "En PERSECUCION el guardia incrementa su velocidad (" + guardia.getVelocidadActual() + ")");

        // Activar Camuflaje vuelve invisible al jugador para la IA
        objetivo.activarCamuflaje(5.0);
        guardia.actualizar(mapaIA, jugadores, 0.05);
        verificar("PATRULLAJE".equals(guardia.getNombreEstado()),
                "Al activar Camuflaje, el guardia pierde al objetivo y vuelve a PATRULLAJE");

        // Colisión directa y daño
        objetivo.actualizarEfectosTemporales(5.0); // expira camuflaje
        objetivo.setX(1.3);
        objetivo.setY(1.0);
        int hpAntes = objetivo.getHp();
        guardia.actualizar(mapaIA, jugadores, 0.05); // detecta
        guardia.actualizar(mapaIA, jugadores, 0.05); // persigue y colisiona
        verificar(objetivo.getHp() < hpAntes,
                "Guardia en PERSECUCION causa daño por colisión (HP " + hpAntes + " -> " + objetivo.getHp() + ")");

        // Zona Segura (Portal P1 en (10,1)): el guardia suelta la persecución y vuelve a patrullar
        GuardiaIA guardiaZona = new GuardiaIA(9, 8.0, 1.0, Arrays.asList(new Point(8, 1), new Point(5, 1)));
        objetivo.setX(9.0);
        objetivo.setY(1.0);
        guardiaZona.actualizar(mapaIA, jugadores, 0.05);
        verificar("PERSECUCION".equals(guardiaZona.getNombreEstado()), "Guardia persigue al jugador fuera del Portal P1");
        objetivo.setX(10.0); // Entra a ZONA_ESCAPE_Z1 (Portal P1)
        objetivo.setY(1.0);
        guardiaZona.actualizar(mapaIA, jugadores, 0.05);
        verificar("PATRULLAJE".equals(guardiaZona.getNombreEstado()),
                "Al entrar el jugador al Portal P1 (Zona Segura), Rinzler abandona la persecución y se retira");

        // Eliminación del Guardia IA por disparos y respawn de 10 segundos
        boolean eliminado = guardiaZona.recibirDanio(60);
        verificar(eliminado && !guardiaZona.isVivo() && guardiaZona.getTiempoRespawn() == 10.0,
                "Rinzler puede ser eliminado con disparos e inicia respawn de 10.0s");
        guardiaZona.actualizar(mapaIA, jugadores, 10.0);
        verificar(guardiaZona.isVivo() && guardiaZona.getHp() == guardiaZona.getHpMax(),
                "Tras 10.0s Rinzler reaparece con HP completo (" + guardiaZona.getHp() + "/" + guardiaZona.getHpMax() + ")");

        // 4. Modo Extracción (Competitivo)
        System.out.println("\n[4] Patrón Strategy - Modo Extracción (Obligatorio):");
        ModoExtraccion extraccion = new ModoExtraccion();
        extraccion.registrarDeposito(p1, 10);
        ResultadoVictoria r1 = extraccion.evaluar(Arrays.asList(p1, p2, p3), 1.0);
        verificar(r1.isEnCuentaRegresiva() && !r1.isTerminado(), "Con 10 cristales inicia la cuenta regresiva final");

        extraccion.registrarMuerteJugador(p1);
        ResultadoVictoria r2 = extraccion.evaluar(Arrays.asList(p1, p2, p3), 1.0);
        verificar(!r2.isEnCuentaRegresiva() && extraccion.getCristalesDepositados(1) == 8,
                "Si el líder muere en cuenta regresiva, se cancela y pierde 2 cristales depositados (queda en 8)");

        extraccion.registrarDeposito(p1, 2); // vuelve a 10
        extraccion.evaluar(Arrays.asList(p1, p2, p3), 5.0);
        ResultadoVictoria r3 = extraccion.evaluar(Arrays.asList(p1, p2, p3), 5.1);
        verificar(r3.isTerminado() && r3.getGanadorId() == 1,
                "Al resistir la cuenta regresiva completa, P1 gana: " + r3.getMensaje());

        // 5. Modo Supervivencia (Cooperativo)
        System.out.println("\n[5] Patrón Strategy - Modo Supervivencia (Cooperativo):");
        ModoSupervivencia coop = new ModoSupervivencia();
        coop.registrarDeposito(p1, 10);
        coop.registrarDeposito(p2, 8);
        coop.registrarDeposito(p3, 7); // total 25
        ResultadoVictoria rCoop = coop.evaluar(Arrays.asList(p1, p2, p3), 0.1);
        verificar(rCoop.isTerminado() && rCoop.getGanadorId() == 0,
                "Con 25 cristales combinados el equipo gana: " + rCoop.getMensaje());

        ModoSupervivencia coopDerrota = new ModoSupervivencia();
        coopDerrota.registrarDanioNucleo(250);
        ResultadoVictoria rDerrota = coopDerrota.evaluar(Arrays.asList(p1, p2, p3), 0.1);
        verificar(rDerrota.isTerminado() && rDerrota.getGanadorId() == -1,
                "Si el Núcleo cae a 0 HP, el equipo pierde: " + rDerrota.getMensaje());

        // 6. Verificación de los 3 Escenarios (HIELO, DESIERTO, FUEGO): Layouts distintos y conectividad BFS
        System.out.println("\n[6] Verificación de los 3 Escenarios (HIELO / DESIERTO / FUEGO):");
        Mapa mapaHielo = new Mapa(TipoEscenario.HIELO);
        Mapa mapaDesierto = new Mapa(TipoEscenario.DESIERTO);
        Mapa mapaFuego = new Mapa(TipoEscenario.FUEGO);

        verificar(mapaHielo.getNucleoEnergia().getX() != mapaDesierto.getNucleoEnergia().getX()
                && mapaDesierto.getNucleoEnergia().getX() != mapaFuego.getNucleoEnergia().getX(),
                "Los 3 escenarios ubican el Reactor en posiciones distintas: Hielo("
                        + mapaHielo.getNucleoEnergia().getX() + "," + mapaHielo.getNucleoEnergia().getY()
                        + "), Desierto(" + mapaDesierto.getNucleoEnergia().getX() + "," + mapaDesierto.getNucleoEnergia().getY()
                        + "), Fuego(" + mapaFuego.getNucleoEnergia().getX() + "," + mapaFuego.getNucleoEnergia().getY() + ")");

        for (TipoEscenario esc : TipoEscenario.values()) {
            Mapa m = new Mapa(esc);
            int nx = m.getNucleoEnergia().getX();
            int ny = m.getNucleoEnergia().getY();
            for (int pid = 1; pid <= 3; pid++) {
                Point sp = m.getSpawnPoint(pid);
                List<Point> ruta = bfs.calcularRuta(m, sp.x, sp.y, nx, ny);
                verificar(!ruta.isEmpty(), esc.name() + ": P" + pid + " (" + sp.x + "," + sp.y
                        + ") tiene ruta BFS válida al Reactor (" + ruta.size() + " pasos)");
            }
            MotorJuego motorEsc = new MotorJuego(modelo.modos.TipoModoJuego.EXTRACCION, esc);
            verificar(motorEsc.getGuardias().size() == esc.getCantidadGuardias(),
                    esc.name() + ": inicializa " + esc.getCantidadGuardias() + " Guardias Rinzler");
        }

        System.out.println("\nTODAS LAS PRUEBAS DE IA, PATRONES, MODOS Y 3 ESCENARIOS PASARON CORRECTAMENTE.");
    }
}
