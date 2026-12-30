package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Pantalla 0 de Crystal Heist 2D: Bienvenida estilo Arcade Neón centrada
 * (ancho máximo controlado para no estirarse al maximizar la ventana),
 * con Logo UCAB Neón a la izquierda sin recuadro, 4 tarjetas redondeadas
 * de instrucciones resumidas y botón PLAY.
 */
public class PanelBienvenida extends FondoArcadeNeon {

    private final JLabel lblPressStart;
    private boolean blinkVisible = true;

    public PanelBienvenida(Runnable onContinuarMenu) {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Contenedor centrado con ancho máximo controlado (fiel a la maqueta)
        JPanel columnaCentrada = new JPanel(new BorderLayout(0, 16));
        columnaCentrada.setOpaque(false);
        columnaCentrada.setPreferredSize(new Dimension(940, 635));
        columnaCentrada.setMaximumSize(new Dimension(980, 660));

        // 1. CAJA SUPERIOR NEÓN REDONDEADA: Logo UCAB a la izquierda + CRYSTAL HEIST 2D
        JPanel banner = crearTarjetaNeon(new BorderLayout(18, 0), 12, 22);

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
        lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 38));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("LA RED  •  PROGRAMACIÓN ORIENTADA A OBJETOS  •  UCAB", SwingConstants.CENTER);
        lblSub.setFont(new Font("Monospaced", Font.BOLD, 12));
        lblSub.setForeground(new Color(186, 230, 253));

        bloqueTitulo.add(lblPressStart);
        bloqueTitulo.add(lblTitulo);
        bloqueTitulo.add(lblSub);
        banner.add(bloqueTitulo, BorderLayout.CENTER);

        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        spacer.setPreferredSize(new Dimension(36, 10));
        banner.add(spacer, BorderLayout.EAST);

        columnaCentrada.add(banner, BorderLayout.NORTH);

        // 2. INSTRUCCIONES RESUMIDAS EN 4 TARJETAS REDONDEADAS
        JPanel gridInstrucciones = new JPanel(new GridLayout(2, 2, 14, 14));
        gridInstrucciones.setOpaque(false);

        gridInstrucciones.add(crearTarjetaInstruccion(
                "1. OBJETIVO DE LA MISIÓN",
                CIAN_NEON,
                "<html>Recoge <b>cristales</b> del Reactor y llévalos a tu <b>Portal (P1, P2 o P3)</b>.<br>"
                        + "• <b>Extracción (PvP):</b> Deposita <b>10 cristales</b> y resiste la cuenta regresiva.<br>"
                        + "• <b>Supervivencia (Coop):</b> Reúne <b>25 cristales</b> en equipo antes del tiempo límite.</html>"
        ));

        gridInstrucciones.add(crearTarjetaInstruccion(
                "2. CONTROLES Y COMBATE VS. RINZLER",
                EstilosUI.ORO_NUCLEO,
                "<html>• <b>W A S D / Flechas:</b> Movimiento fluido en 4 direcciones.<br>"
                        + "• <b>ESPACIO / J:</b> Dispara, rompe bloques y <b>elimina a Rinzler (+200 PTS)</b>.<br>"
                        + "• <b>E / SHIFT:</b> Poder Especial TRON (Disco, Escudo o Light-Ribbon).</html>"
        ));

        gridInstrucciones.add(crearTarjetaInstruccion(
                "3. ZONA SEGURA Y FÍSICA",
                EstilosUI.VERDE_SALUD,
                "<html>• Más cristales en mochila = <b>menor velocidad y mayor resplandor</b>.<br><br>"
                        + "• <b>¡ZONA SEGURA!:</b> Al entrar a tu Portal <b>P1 / P2 / P3</b>, los Guardias IA <b>no pueden entrar</b> y se retiran a patrullar.</html>"
        ));

        gridInstrucciones.add(crearTarjetaInstruccion(
                "4. ESCENARIOS Y BONUS",
                new Color(192, 132, 252),
                "<html>• 3 mapas únicos: <b>Hielo (Fácil)</b>, <b>Desierto (Medio)</b> y <b>Fuego (Difícil)</b>.<br><br>"
                        + "• Rompe bloques agrietados para revelar: <b>Poción (+HP)</b>, <b>Propulsor (VEL)</b>, "
                        + "<b>Supercargador (CD=0)</b> y <b>Camuflaje (INV)</b>.</html>"
        ));

        columnaCentrada.add(gridInstrucciones, BorderLayout.CENTER);

        // 3. BOTÓN PLAY ARCADE REDONDEADO
        JPanel pie = new JPanel(new BorderLayout(0, 8));
        pie.setOpaque(false);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBtn.setOpaque(false);

        JButton btnPlay = crearBotonArcade(
                "▶   PLAY   —   IR AL MENÚ",
                CORAL_ARCADE,
                new Color(8, 18, 53),
                new Font("Monospaced", Font.BOLD, 17)
        );
        btnPlay.setBorder(BorderFactory.createEmptyBorder(13, 40, 13, 40));
        btnPlay.addActionListener(e -> {
            if (onContinuarMenu != null) {
                onContinuarMenu.run();
            }
        });
        panelBtn.add(btnPlay);

        JLabel lblHint = new JLabel("Haz clic en PLAY o presiona ENTER para configurar tu partida", SwingConstants.CENTER);
        lblHint.setFont(new Font("Monospaced", Font.PLAIN, 12));
        lblHint.setForeground(new Color(186, 230, 253));

        pie.add(panelBtn, BorderLayout.CENTER);
        pie.add(lblHint, BorderLayout.SOUTH);
        columnaCentrada.add(pie, BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        add(columnaCentrada, gbc);

        new Timer(550, e -> {
            if (isShowing()) {
                blinkVisible = !blinkVisible;
                lblPressStart.setForeground(blinkVisible ? CIAN_NEON : new Color(0, 140, 210));
            }
        }).start();
    }

    private JPanel crearTarjetaInstruccion(String titulo, Color colorTitulo, String htmlTexto) {
        JPanel card = crearTarjetaInterna(new BorderLayout(0, 8), 10, 14,
                new Color(colorTitulo.getRed(), colorTitulo.getGreen(), colorTitulo.getBlue(), 185));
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
