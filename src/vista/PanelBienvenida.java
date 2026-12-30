package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Pantalla 0 de Crystal Heist 2D: Bienvenida estilo Arcade Neón con el
 * Logo UCAB Neón a la izquierda (sin recuadro negro), título CRYSTAL HEIST 2D,
 * instrucciones resumidas en 4 tarjetas claras y botón PLAY.
 */
public class PanelBienvenida extends FondoArcadeNeon {

    private final JLabel lblPressStart;
    private boolean blinkVisible = true;

    public PanelBienvenida(Runnable onContinuarMenu) {
        super(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(26, 48, 24, 48));

        // 1. CAJA SUPERIOR NEÓN: Logo UCAB a la izquierda (sin recuadro negro) + CRYSTAL HEIST 2D
        JPanel banner = crearTarjetaNeon(new BorderLayout(24, 0), 14, 24);

        PanelLogoUCABNeon logoUCAB = new PanelLogoUCABNeon();
        JPanel contenedorLogo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        contenedorLogo.setOpaque(false);
        contenedorLogo.add(logoUCAB);
        banner.add(contenedorLogo, BorderLayout.WEST);

        JPanel bloqueTitulo = new JPanel(new GridLayout(3, 1, 0, 3));
        bloqueTitulo.setOpaque(false);

        lblPressStart = new JLabel("PRESS START  •  INSERT COIN TO CONTINUE", SwingConstants.CENTER);
        lblPressStart.setFont(new Font("Monospaced", Font.BOLD, 13));
        lblPressStart.setForeground(CIAN_NEON);

        JLabel lblTitulo = new JLabel("CRYSTAL HEIST 2D", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 40));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("LA RED  •  PROGRAMACIÓN ORIENTADA A OBJETOS  •  UCAB", SwingConstants.CENTER);
        lblSub.setFont(new Font("Monospaced", Font.BOLD, 12));
        lblSub.setForeground(new Color(186, 230, 253));

        bloqueTitulo.add(lblPressStart);
        bloqueTitulo.add(lblTitulo);
        bloqueTitulo.add(lblSub);
        banner.add(bloqueTitulo, BorderLayout.CENTER);

        // Equilibrio visual derecho para mantener el título centrado respecto a la caja
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        spacer.setPreferredSize(new java.awt.Dimension(40, 10));
        banner.add(spacer, BorderLayout.EAST);

        add(banner, BorderLayout.NORTH);

        // 2. INSTRUCCIONES RESUMIDAS EN 4 TARJETAS ARCADE
        JPanel gridInstrucciones = new JPanel(new GridLayout(2, 2, 16, 16));
        gridInstrucciones.setOpaque(false);

        gridInstrucciones.add(crearTarjetaInstruccion(
                "1. OBJETIVO DE LA MISIÓN",
                CIAN_NEON,
                "<html>Recoge <b>cristales</b> generados por el Reactor y llévalos a tu <b>Portal Teletransportador (P1, P2 o P3)</b>.<br><br>"
                        + "• <b>Extracción (PvP):</b> Deposita <b>10 cristales</b> y resiste la cuenta regresiva final.<br>"
                        + "• <b>Supervivencia (Coop):</b> Reúne <b>25 cristales</b> en equipo antes del tiempo límite.</html>"
        ));

        gridInstrucciones.add(crearTarjetaInstruccion(
                "2. CONTROLES Y COMBATE VS. RINZLER",
                EstilosUI.ORO_NUCLEO,
                "<html>• <b>W A S D / Flechas:</b> Mover tu héroe por el laberinto.<br>"
                        + "• <b>ESPACIO / J:</b> Disparo primario — rompe bloques y <b>elimina a los Guardias Rinzler (+200 PTS)</b>.<br>"
                        + "• <b>E / SHIFT:</b> Poder Especial TRON (Disco Perforante, Bóveda Hexagonal o Estela Light-Ribbon).</html>"
        ));

        gridInstrucciones.add(crearTarjetaInstruccion(
                "3. ZONA SEGURA Y FÍSICA DE CRISTALES",
                EstilosUI.VERDE_SALUD,
                "<html>• Cuantos más cristales lleves en tu mochila, <b>más lento te mueves y más brillas</b> en el mapa.<br><br>"
                        + "• <b>¡ZONA SEGURA!:</b> Mientras estés en tu Portal <b>P1 / P2 / P3</b> entregando cristales, los Guardias IA <b>no pueden entrar</b> y se retiran a patrullar.</html>"
        ));

        gridInstrucciones.add(crearTarjetaInstruccion(
                "4. ESCENARIOS Y BONUS AL ROMPER BLOQUES",
                new Color(192, 132, 252),
                "<html>• 3 mapas únicos: <b>Hielo (Fácil)</b>, <b>Desierto (Medio)</b> y <b>Fuego (Difícil)</b>.<br><br>"
                        + "• Rompe los bloques agrietados para obtener: <b>Poción (+HP)</b>, <b>Propulsor (Velocidad)</b>, "
                        + "<b>Supercargador (Sin Cooldown)</b> y <b>Camuflaje (Invisible)</b>.</html>"
        ));

        add(gridInstrucciones, BorderLayout.CENTER);

        // 3. BOTÓN PLAY ARCADE
        JPanel pie = new JPanel(new BorderLayout(0, 8));
        pie.setOpaque(false);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBtn.setOpaque(false);

        JButton btnPlay = EstilosUI.crearBoton("▶   PLAY   —   IR AL MENÚ", CORAL_ARCADE, new Color(8, 18, 53));
        btnPlay.setFont(new Font("Monospaced", Font.BOLD, 18));
        btnPlay.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 2),
                BorderFactory.createEmptyBorder(12, 36, 12, 36)
        ));
        btnPlay.addActionListener(e -> {
            if (onContinuarMenu != null) {
                onContinuarMenu.run();
            }
        });
        panelBtn.add(btnPlay);

        JLabel lblHint = new JLabel("Haz clic en PLAY o presiona ENTER para configurar tu héroe y escenario", SwingConstants.CENTER);
        lblHint.setFont(new Font("Monospaced", Font.PLAIN, 12));
        lblHint.setForeground(new Color(186, 230, 253));

        pie.add(panelBtn, BorderLayout.CENTER);
        pie.add(lblHint, BorderLayout.SOUTH);
        add(pie, BorderLayout.SOUTH);

        // Parpadeo retro de PRESS START
        new Timer(550, e -> {
            if (isShowing()) {
                blinkVisible = !blinkVisible;
                lblPressStart.setForeground(blinkVisible ? CIAN_NEON : new Color(0, 140, 210));
            }
        }).start();
    }

    private JPanel crearTarjetaInstruccion(String titulo, Color colorTitulo, String htmlTexto) {
        JPanel card = crearTarjetaNeon(new BorderLayout(0, 8), 10, 14);
        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("Monospaced", Font.BOLD, 13));
        lblTit.setForeground(colorTitulo);

        JLabel lblCuerpo = new JLabel(htmlTexto);
        lblCuerpo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCuerpo.setForeground(Color.WHITE);
        lblCuerpo.setVerticalAlignment(SwingConstants.TOP);

        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblCuerpo, BorderLayout.CENTER);
        return card;
    }
}
