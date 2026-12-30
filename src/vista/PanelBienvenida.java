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
 * Pantalla 0 de Crystal Heist 2D: Bienvenida estilo Arcade Neón limpio.
 * - Logo UCAB Neón agrupado junto al título CRYSTAL HEIST 2D (más centrado, al lado izquierdo del texto).
 * - 4 tarjetas redondeadas de instrucciones resumidas con tipografía moderna Sans-Serif.
 * - Botón PLAY redondeado para pasar al menú START NEW GAME.
 */
public class PanelBienvenida extends FondoArcadeNeon {

    private final JLabel lblPressStart;
    private boolean blinkVisible = true;

    public PanelBienvenida(Runnable onContinuarMenu) {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Contenedor centrado con ancho máximo controlado (fiel a la maqueta)
        JPanel columnaCentrada = new JPanel(new BorderLayout(0, 18));
        columnaCentrada.setOpaque(false);
        columnaCentrada.setPreferredSize(new Dimension(920, 620));
        columnaCentrada.setMaximumSize(new Dimension(960, 650));

        // 1. BANNER SUPERIOR NEÓN: Logo UCAB junto a CRYSTAL HEIST 2D (centrados como bloque)
        JPanel banner = crearTarjetaNeon(new GridBagLayout(), 14, 24);

        JPanel grupoLogoYTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER, 28, 0));
        grupoLogoYTitulo.setOpaque(false);

        PanelLogoUCABNeon logoUCAB = new PanelLogoUCABNeon();
        grupoLogoYTitulo.add(logoUCAB);

        JPanel bloqueTitulo = new JPanel(new GridLayout(3, 1, 0, 4));
        bloqueTitulo.setOpaque(false);

        lblPressStart = new JLabel("PRESS START  •  INSERT COIN TO CONTINUE", SwingConstants.LEFT);
        lblPressStart.setFont(new Font("Monospaced", Font.BOLD, 12));
        lblPressStart.setForeground(CIAN_NEON);

        JLabel lblTitulo = new JLabel("CRYSTAL HEIST 2D", SwingConstants.LEFT);
        lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 38));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("La Red  •  Programación Orientada a Objetos  •  UCAB", SwingConstants.LEFT);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(TEXTO_SUAVE);

        bloqueTitulo.add(lblPressStart);
        bloqueTitulo.add(lblTitulo);
        bloqueTitulo.add(lblSub);
        grupoLogoYTitulo.add(bloqueTitulo);

        banner.add(grupoLogoYTitulo, new GridBagConstraints());
        columnaCentrada.add(banner, BorderLayout.NORTH);

        // 2. INSTRUCCIONES RESUMIDAS EN 4 TARJETAS REDONDEADAS (TIPOGRAFÍA MODERNA SANS-SERIF)
        JPanel gridInstrucciones = new JPanel(new GridLayout(2, 2, 16, 16));
        gridInstrucciones.setOpaque(false);

        gridInstrucciones.add(crearTarjetaInstruccion(
                "1. Objetivo de la Misión",
                CIAN_NEON,
                "<html>Recoge <b>cristales</b> del Reactor y llévalos a tu <b>Portal (P1, P2 o P3)</b>.<br><br>"
                        + "Gana quien deposite <b>10 cristales</b> y resista la cuenta regresiva (o <b>25 cristales</b> en equipo en Supervivencia).</html>"
        ));

        gridInstrucciones.add(crearTarjetaInstruccion(
                "2. Controles y Combate",
                EstilosUI.ORO_NUCLEO,
                "<html>• <b>W A S D / Flechas:</b> Moverse en 4 direcciones.<br>"
                        + "• <b>ESPACIO / J:</b> Dispara, rompe bloques y <b>elimina a Rinzler (+200 pts)</b>.<br>"
                        + "• <b>E / SHIFT:</b> Poder Especial TRON (Disco, Escudo o Light-Ribbon).</html>"
        ));

        gridInstrucciones.add(crearTarjetaInstruccion(
                "3. Zona Segura y Física",
                EstilosUI.VERDE_SALUD,
                "<html>• Más cristales en mochila = <b>menor velocidad y mayor resplandor</b>.<br><br>"
                        + "• <b>¡Tu Portal P1 / P2 / P3 es Zona Segura!</b> Los Guardias Rinzler no pueden entrar y se retiran a patrullar.</html>"
        ));

        gridInstrucciones.add(crearTarjetaInstruccion(
                "4. Escenarios y Bonus",
                new Color(192, 132, 252),
                "<html>• 3 mapas únicos: <b>Hielo (Fácil)</b>, <b>Desierto (Medio)</b> y <b>Fuego (Difícil)</b>.<br><br>"
                        + "• Rompe bloques agrietados para revelar <b>Poción (+HP)</b>, <b>Propulsor</b>, <b>Supercargador</b> y <b>Camuflaje</b>.</html>"
        ));

        columnaCentrada.add(gridInstrucciones, BorderLayout.CENTER);

        // 3. BOTÓN PLAY REDONDEADO
        JPanel pie = new JPanel(new BorderLayout(0, 8));
        pie.setOpaque(false);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBtn.setOpaque(false);

        JButton btnPlay = crearBotonArcade(
                "▶   PLAY  —  CONFIGURAR PARTIDA",
                CORAL_ARCADE,
                new Color(8, 18, 53),
                new Font("SansSerif", Font.BOLD, 15)
        );
        btnPlay.setBorder(BorderFactory.createEmptyBorder(13, 42, 13, 42));
        btnPlay.addActionListener(e -> {
            if (onContinuarMenu != null) {
                onContinuarMenu.run();
            }
        });
        panelBtn.add(btnPlay);

        JLabel lblHint = new JLabel("Haz clic en PLAY o presiona ENTER para elegir tu personaje y escenario", SwingConstants.CENTER);
        lblHint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblHint.setForeground(TEXTO_SUAVE);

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
        JPanel card = crearTarjetaInterna(new BorderLayout(0, 8), 12, 16,
                new Color(colorTitulo.getRed(), colorTitulo.getGreen(), colorTitulo.getBlue(), 165));
        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTit.setForeground(colorTitulo);

        JLabel lblCuerpo = new JLabel(htmlTexto);
        lblCuerpo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCuerpo.setForeground(new Color(241, 245, 249));
        lblCuerpo.setVerticalAlignment(SwingConstants.TOP);

        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblCuerpo, BorderLayout.CENTER);
        return card;
    }
}
