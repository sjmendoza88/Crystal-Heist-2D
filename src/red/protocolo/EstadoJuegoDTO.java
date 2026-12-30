package red.protocolo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Objeto de Transferencia de Datos (DTO) que encapsula un snapshot completo
 * del estado de la partida en un tick para enviarlo por Sockets TCP y renderizarlo
 * en el cliente 2D.
 */
public class EstadoJuegoDTO {

    public static class JugadorDTO {
        public int id;
        public String nombre;
        public String tipoHeroe;
        public String colorHex;
        public double x;
        public double y;
        public String direccion;
        public int hp;
        public int hpMax;
        public int cristalesInventario;
        public int cristalesDepositados;
        public int puntos;
        public double nivelResplandor;
        public boolean vivo;
        public boolean enCooldown;
        public double tiempoCooldown;
        public double tiempoRespawn;
        public boolean escudoActivo;
        public boolean propulsorActivo;
        public boolean supercargadorActivo;
        public boolean camuflajeActivo;
    }

    public static class GuardiaDTO {
        public int id;
        public double x;
        public double y;
        public String direccion;
        public String estado;
        public int idObjetivo;
        public int hp;
        public int hpMax;
        public boolean vivo;
        public double tiempoRespawn;
    }

    public static class ProyectilDTO {
        public int idDueno;
        public double x;
        public double y;
        public String direccion;
        public boolean perforante;
    }

    public static class CristalDTO {
        public int id;
        public int x;
        public int y;
    }

    public static class ConsumibleDTO {
        public int id;
        public int x;
        public int y;
        public String tipo;
    }

    public long tick;
    public String modoJuego;
    public String escenario;
    public boolean enCurso;
    public boolean terminado;
    public int ganadorId;
    public String mensajeEstado;
    public boolean enCuentaRegresiva;
    public int idLiderCuentaRegresiva;
    public double tiempoCuentaRegresiva;
    public double tiempoGlobalRestante;
    public int hpNucleo;
    public int hpNucleoMax;
    public int cristalesObjetivo;
    public int cristalesTotalesEquipo;
    public int columnas;
    public int filas;
    public String mapaCodificado;

    public final List<JugadorDTO> jugadores = new ArrayList<>();
    public final List<GuardiaDTO> guardias = new ArrayList<>();
    public final List<ProyectilDTO> proyectiles = new ArrayList<>();
    public final List<CristalDTO> cristales = new ArrayList<>();
    public final List<ConsumibleDTO> consumibles = new ArrayList<>();

    private static String limpiarTexto(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("|", " ").replace(";", " ").replace(",", " ").replace("\n", " ").replace("\r", " ");
    }

    /**
     * Serializa el snapshot completo en una sola línea UTF-8 usando formato compacto.
     */
    public String serializar() {
        StringBuilder sb = new StringBuilder(1024);
        sb.append(tick).append('|')
                .append(limpiarTexto(modoJuego)).append('|')
                .append(limpiarTexto(escenario != null ? escenario : "HIELO")).append('|')
                .append(enCurso ? 1 : 0).append('|')
                .append(terminado ? 1 : 0).append('|')
                .append(ganadorId).append('|')
                .append(limpiarTexto(mensajeEstado)).append('|')
                .append(enCuentaRegresiva ? 1 : 0).append('|')
                .append(idLiderCuentaRegresiva).append('|')
                .append(String.format(Locale.US, "%.2f", tiempoCuentaRegresiva)).append('|')
                .append(String.format(Locale.US, "%.2f", tiempoGlobalRestante)).append('|')
                .append(hpNucleo).append('|')
                .append(hpNucleoMax).append('|')
                .append(cristalesObjetivo).append('|')
                .append(cristalesTotalesEquipo).append('|')
                .append(columnas).append('|')
                .append(filas).append('|')
                .append(mapaCodificado != null ? mapaCodificado : "").append('|');

        // Jugadores
        for (int i = 0; i < jugadores.size(); i++) {
            if (i > 0) {
                sb.append(';');
            }
            JugadorDTO j = jugadores.get(i);
            sb.append(j.id).append(',')
                    .append(limpiarTexto(j.nombre)).append(',')
                    .append(limpiarTexto(j.tipoHeroe)).append(',')
                    .append(limpiarTexto(j.colorHex)).append(',')
                    .append(String.format(Locale.US, "%.3f", j.x)).append(',')
                    .append(String.format(Locale.US, "%.3f", j.y)).append(',')
                    .append(limpiarTexto(j.direccion)).append(',')
                    .append(j.hp).append(',')
                    .append(j.hpMax).append(',')
                    .append(j.cristalesInventario).append(',')
                    .append(j.cristalesDepositados).append(',')
                    .append(j.puntos).append(',')
                    .append(String.format(Locale.US, "%.2f", j.nivelResplandor)).append(',')
                    .append(j.vivo ? 1 : 0).append(',')
                    .append(j.enCooldown ? 1 : 0).append(',')
                    .append(String.format(Locale.US, "%.2f", j.tiempoCooldown)).append(',')
                    .append(String.format(Locale.US, "%.2f", j.tiempoRespawn)).append(',')
                    .append(j.escudoActivo ? 1 : 0).append(',')
                    .append(j.propulsorActivo ? 1 : 0).append(',')
                    .append(j.supercargadorActivo ? 1 : 0).append(',')
                    .append(j.camuflajeActivo ? 1 : 0);
        }
        sb.append('|');

        // Guardias IA
        for (int i = 0; i < guardias.size(); i++) {
            if (i > 0) {
                sb.append(';');
            }
            GuardiaDTO g = guardias.get(i);
            sb.append(g.id).append(',')
                    .append(String.format(Locale.US, "%.3f", g.x)).append(',')
                    .append(String.format(Locale.US, "%.3f", g.y)).append(',')
                    .append(limpiarTexto(g.direccion)).append(',')
                    .append(limpiarTexto(g.estado)).append(',')
                    .append(g.idObjetivo).append(',')
                    .append(g.hp).append(',')
                    .append(g.hpMax).append(',')
                    .append(g.vivo ? 1 : 0).append(',')
                    .append(String.format(Locale.US, "%.2f", g.tiempoRespawn));
        }
        sb.append('|');

        // Proyectiles
        for (int i = 0; i < proyectiles.size(); i++) {
            if (i > 0) {
                sb.append(';');
            }
            ProyectilDTO p = proyectiles.get(i);
            sb.append(p.idDueno).append(',')
                    .append(String.format(Locale.US, "%.3f", p.x)).append(',')
                    .append(String.format(Locale.US, "%.3f", p.y)).append(',')
                    .append(limpiarTexto(p.direccion)).append(',')
                    .append(p.perforante ? 1 : 0);
        }
        sb.append('|');

        // Cristales en el suelo
        for (int i = 0; i < cristales.size(); i++) {
            if (i > 0) {
                sb.append(';');
            }
            CristalDTO c = cristales.get(i);
            sb.append(c.id).append(',').append(c.x).append(',').append(c.y);
        }
        sb.append('|');

        // Consumibles activos
        for (int i = 0; i < consumibles.size(); i++) {
            if (i > 0) {
                sb.append(';');
            }
            ConsumibleDTO c = consumibles.get(i);
            sb.append(c.id).append(',').append(c.x).append(',').append(c.y).append(',').append(limpiarTexto(c.tipo));
        }

        return sb.toString();
    }

    /**
     * Reconstruye un {@link EstadoJuegoDTO} a partir de la cadena serializada recibida por TCP.
     */
    public static EstadoJuegoDTO deserializar(String payload) {
        if (payload == null || payload.isEmpty()) {
            return null;
        }
        String[] partes = payload.split("\\|", -1);
        if (partes.length < 23) {
            return null;
        }

        EstadoJuegoDTO dto = new EstadoJuegoDTO();
        dto.tick = Long.parseLong(partes[0]);
        dto.modoJuego = partes[1];
        dto.escenario = partes[2];
        dto.enCurso = "1".equals(partes[3]);
        dto.terminado = "1".equals(partes[4]);
        dto.ganadorId = Integer.parseInt(partes[5]);
        dto.mensajeEstado = partes[6];
        dto.enCuentaRegresiva = "1".equals(partes[7]);
        dto.idLiderCuentaRegresiva = Integer.parseInt(partes[8]);
        dto.tiempoCuentaRegresiva = Double.parseDouble(partes[9]);
        dto.tiempoGlobalRestante = Double.parseDouble(partes[10]);
        dto.hpNucleo = Integer.parseInt(partes[11]);
        dto.hpNucleoMax = Integer.parseInt(partes[12]);
        dto.cristalesObjetivo = Integer.parseInt(partes[13]);
        dto.cristalesTotalesEquipo = Integer.parseInt(partes[14]);
        dto.columnas = Integer.parseInt(partes[15]);
        dto.filas = Integer.parseInt(partes[16]);
        dto.mapaCodificado = partes[17];

        if (!partes[18].isEmpty()) {
            for (String item : partes[18].split(";")) {
                String[] f = item.split(",", -1);
                if (f.length >= 21) {
                    JugadorDTO j = new JugadorDTO();
                    j.id = Integer.parseInt(f[0]);
                    j.nombre = f[1];
                    j.tipoHeroe = f[2];
                    j.colorHex = f[3];
                    j.x = Double.parseDouble(f[4]);
                    j.y = Double.parseDouble(f[5]);
                    j.direccion = f[6];
                    j.hp = Integer.parseInt(f[7]);
                    j.hpMax = Integer.parseInt(f[8]);
                    j.cristalesInventario = Integer.parseInt(f[9]);
                    j.cristalesDepositados = Integer.parseInt(f[10]);
                    j.puntos = Integer.parseInt(f[11]);
                    j.nivelResplandor = Double.parseDouble(f[12]);
                    j.vivo = "1".equals(f[13]);
                    j.enCooldown = "1".equals(f[14]);
                    j.tiempoCooldown = Double.parseDouble(f[15]);
                    j.tiempoRespawn = Double.parseDouble(f[16]);
                    j.escudoActivo = "1".equals(f[17]);
                    j.propulsorActivo = "1".equals(f[18]);
                    j.supercargadorActivo = "1".equals(f[19]);
                    j.camuflajeActivo = "1".equals(f[20]);
                    dto.jugadores.add(j);
                }
            }
        }

        if (!partes[19].isEmpty()) {
            for (String item : partes[19].split(";")) {
                String[] f = item.split(",", -1);
                if (f.length >= 10) {
                    GuardiaDTO g = new GuardiaDTO();
                    g.id = Integer.parseInt(f[0]);
                    g.x = Double.parseDouble(f[1]);
                    g.y = Double.parseDouble(f[2]);
                    g.direccion = f[3];
                    g.estado = f[4];
                    g.idObjetivo = Integer.parseInt(f[5]);
                    g.hp = Integer.parseInt(f[6]);
                    g.hpMax = Integer.parseInt(f[7]);
                    g.vivo = "1".equals(f[8]);
                    g.tiempoRespawn = Double.parseDouble(f[9]);
                    dto.guardias.add(g);
                }
            }
        }

        if (!partes[20].isEmpty()) {
            for (String item : partes[20].split(";")) {
                String[] f = item.split(",", -1);
                if (f.length >= 5) {
                    ProyectilDTO p = new ProyectilDTO();
                    p.idDueno = Integer.parseInt(f[0]);
                    p.x = Double.parseDouble(f[1]);
                    p.y = Double.parseDouble(f[2]);
                    p.direccion = f[3];
                    p.perforante = "1".equals(f[4]);
                    dto.proyectiles.add(p);
                }
            }
        }

        if (!partes[21].isEmpty()) {
            for (String item : partes[21].split(";")) {
                String[] f = item.split(",", -1);
                if (f.length >= 3) {
                    CristalDTO c = new CristalDTO();
                    c.id = Integer.parseInt(f[0]);
                    c.x = Integer.parseInt(f[1]);
                    c.y = Integer.parseInt(f[2]);
                    dto.cristales.add(c);
                }
            }
        }

        if (!partes[22].isEmpty()) {
            for (String item : partes[22].split(";")) {
                String[] f = item.split(",", -1);
                if (f.length >= 4) {
                    ConsumibleDTO c = new ConsumibleDTO();
                    c.id = Integer.parseInt(f[0]);
                    c.x = Integer.parseInt(f[1]);
                    c.y = Integer.parseInt(f[2]);
                    c.tipo = f[3];
                    dto.consumibles.add(c);
                }
            }
        }

        return dto;
    }
}
