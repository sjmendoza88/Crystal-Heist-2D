package pruebas;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import modelo.entidades.Direccion;
import modelo.fabrica.TipoHeroe;
import modelo.modos.TipoModoJuego;
import red.cliente.ClienteRed;
import red.cliente.ObservadorRed;
import red.protocolo.EstadoJuegoDTO;
import red.servidor.ServidorJuego;

/**
 * Prueba de integración Cliente-Servidor sobre Sockets TCP reales en localhost.
 * Conecta 3 clientes simultáneos (Tirador, Tanque, Saboteador), envía acciones
 * de movimiento, disparo y habilidad especial, y valida la sincronización del estado.
 */
public class PruebaClienteServidor {

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("FALLO EN PRUEBA DE RED: " + mensaje);
        }
        System.out.println("  [OK] " + mensaje);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("===================================================");
        System.out.println("  PRUEBA CLIENTE-SERVIDOR TCP (3 JUGADORES REALES) ");
        System.out.println("===================================================\n");

        // Puerto 0 asigna automáticamente un puerto libre para la prueba
        ServidorJuego servidor = new ServidorJuego(0, TipoModoJuego.EXTRACCION, true);
        servidor.iniciar();
        int puerto = servidor.getPuertoLocal();

        CountDownLatch latchConectados = new CountDownLatch(3);
        AtomicInteger snapshotsRecibidosC1 = new AtomicInteger(0);
        AtomicReference<EstadoJuegoDTO> ultimoEstadoC1 = new AtomicReference<>();

        ClienteRed c1 = new ClienteRed();
        ClienteRed c2 = new ClienteRed();
        ClienteRed c3 = new ClienteRed();

        ObservadorRed obsComun = new ObservadorRed() {
            @Override
            public void onConectado(int jugadorId, String modoJuego, int jugadoresConectados) {
                latchConectados.countDown();
            }

            @Override
            public void onEstadoRecibido(EstadoJuegoDTO estado) {
            }

            @Override
            public void onEventoRecibido(String mensaje) {
            }

            @Override
            public void onFinPartidaRecibido(int ganadorId, String mensaje) {
            }

            @Override
            public void onErrorRecibido(String mensajeError) {
                System.err.println("[ERROR RED] " + mensajeError);
            }

            @Override
            public void onDesconectado(String motivo) {
            }
        };

        c1.agregarObservador(new ObservadorRed() {
            @Override
            public void onConectado(int jugadorId, String modoJuego, int jugadoresConectados) {
                latchConectados.countDown();
            }

            @Override
            public void onEstadoRecibido(EstadoJuegoDTO estado) {
                snapshotsRecibidosC1.incrementAndGet();
                ultimoEstadoC1.set(estado);
            }

            @Override
            public void onEventoRecibido(String mensaje) {
            }

            @Override
            public void onFinPartidaRecibido(int ganadorId, String mensaje) {
            }

            @Override
            public void onErrorRecibido(String mensajeError) {
                System.err.println("[ERROR C1] " + mensajeError);
            }

            @Override
            public void onDesconectado(String motivo) {
            }
        });
        c2.agregarObservador(obsComun);
        c3.agregarObservador(obsComun);

        try {
            c1.conectar("127.0.0.1", puerto, "Sebastian", TipoHeroe.TIRADOR, "#3B82F6");
            c2.conectar("127.0.0.1", puerto, "Christian", TipoHeroe.TANQUE, "#10B981");
            c3.conectar("127.0.0.1", puerto, "Invitado", TipoHeroe.SABOTEADOR, "#A855F7");

            boolean todosConectados = latchConectados.await(5, TimeUnit.SECONDS);
            verificar(todosConectados, "Los 3 clientes TCP se conectaron y recibieron BIENVENIDO");
            verificar(c1.getMiJugadorId() == 1 && c2.getMiJugadorId() == 2 && c3.getMiJugadorId() == 3,
                    "IDs asignados correctamente: P" + c1.getMiJugadorId()
                            + ", P" + c2.getMiJugadorId() + ", P" + c3.getMiJugadorId());

            // Enviar acciones reales desde los 3 clientes por Sockets TCP
            c1.enviarMovimiento(Direccion.IZQUIERDA);
            c1.enviarDisparo();
            c2.enviarHabilidadEspecial(); // Tanque activa escudo
            c3.enviarMovimiento(Direccion.IZQUIERDA);
            c3.enviarHabilidadEspecial(); // Saboteador coloca TRAMPA_MURO

            Thread.sleep(350); // Permitir varios ticks del Game Loop (20 TPS)

            EstadoJuegoDTO estado = ultimoEstadoC1.get();
            verificar(estado != null, "El cliente recibió snapshots de EstadoJuegoDTO deserializados");
            verificar(snapshotsRecibidosC1.get() >= 3,
                    "Se recibieron múltiples ticks sincronizados (" + snapshotsRecibidosC1.get() + " snapshots)");
            verificar(estado.enCurso, "La partida inició automáticamente al conectarse los 3 jugadores");
            verificar(estado.jugadores.size() == 3, "El snapshot sincroniza los 3 jugadores");
            verificar(estado.guardias.size() == 2, "El snapshot incluye los 2 Guardias IA patrullando");
            verificar(estado.mapaCodificado.contains("T"),
                    "El Saboteador colocó una TRAMPA_MURO ('T') replicada en el mapa del snapshot");

            boolean escudoTanqueVisible = false;
            for (EstadoJuegoDTO.JugadorDTO j : estado.jugadores) {
                if (j.id == 2 && j.escudoActivo) {
                    escudoTanqueVisible = true;
                }
            }
            verificar(escudoTanqueVisible, "El escudo temporal del Tanque se replica en el snapshot TCP");

            System.out.println("\nPRUEBA DE INTEGRACIÓN CLIENTE-SERVIDOR SUPERADA AL 100%.");
        } finally {
            c1.desconectar();
            c2.desconectar();
            c3.desconectar();
            servidor.detener();
        }
    }
}
