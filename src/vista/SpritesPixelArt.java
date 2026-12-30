package vista;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import modelo.fabrica.TipoHeroe;

/**
 * Generador y caché de sprites Pixel-Art para Crystal Heist 2D:
 * - Daft Gold (Tirador, 14x20 estilizado)
 * - Daft Silver (Tanque, 14x20 estilizado)
 * - Sam Flynn (Saboteador, 14x20 estilizado)
 * - Rinzler (Guardia IA, 16x16 normal naranja y sobrecarga roja)
 */
public final class SpritesPixelArt {

    private static final String[] DAFT_GOLD = {
        "....KKKKKK....",
        "...KGGWWGGK...",
        "..KGYGGGGYGK..",
        "..KGYKBBKYGK..",
        "..KGOKVVKOGK..",
        "..KGOKAAKOGK..",
        "..KGGKRRKGGK..",
        "...KGOOOOGK...",
        "....KKKKKK....",
        "...KDDCCDDK...",
        "..KDKCDDCKDK..",
        "..KCKDMCMKCK..",
        "..KDKDDDDKDK..",
        "..KKKDSWSDKK..",
        "....KDDDDK....",
        "...KDCKKCDK...",
        "...KDK..KDK...",
        "...KMK..KMK...",
        "...KDK..KDK...",
        "...KKK..KKK..."
    };

    private static final String[] DAFT_SILVER = {
        "....KKKKKK....",
        "...KSSWWSSK...",
        "..KSWSSSSWSK..",
        "..KSMVVVVMSK..",
        "..KSSVVVVSSK..",
        "..KSSMWWMSSK..",
        "...KSMMMMSK...",
        "....KKKKKK....",
        "..KKSDLLDSKK..",
        ".KSMKDELLKMSK.",
        ".KDDKDLLDKDDK.",
        ".KMK.KDDK.KMK.",
        ".KK.KSMMMSK.KK",
        "....KDDDDK....",
        "...KDSKKSDK...",
        "...KDK..KDK...",
        "...KMK..KMK...",
        "...KSK..KSK...",
        "...KMK..KMK...",
        "...KKK..KKK..."
    };

    private static final String[] SAM_FLYNN = {
        "....KKKKKK....",
        "...KHTHHBHK...",
        "..KHHBHHHBBK..",
        "..KHPPPPPPBK..",
        "..KPKPPPPKPK..",
        "..KPPPSSPPPK..",
        "...KPPPPPPK...",
        "....KKKKKK....",
        "..WCKDCCDKCW..",
        "..KDKCDDCKDK..",
        "..KCKDDDDKCK..",
        "..KDKDMCMKDK..",
        "..KKKDDDDKKK..",
        "....KDCWDK....",
        "...KDKCCKDK...",
        "...KCK..KCK...",
        "...KDK..KDK...",
        "...KCK..KCK...",
        "...KMK..KMK...",
        "...KKK..KKK..."
    };

    private static final String[] RINZLER = {
        "....KKKKKKKK....",
        "...KKOYYYYOKK...",
        "..KOKKKKKKKKOK..",
        "..KKOYKKKKYOKK..",
        "..KKOKKKKKKOKK..",
        "...KKOYYYYOKK...",
        "....KKKKKKKK....",
        "..KKOOKKKKOOKK..",
        ".KOKKKOKKOKKKOK.",
        "KOKKKKOOOOOKKKOK",
        "OYWOKKKKKKKK.KK.",
        "OWWOKKKOOKKK....",
        ".OOKKKOKKOKK....",
        "....KDK..KDK....",
        "...KKOK..KOKK...",
        "...KKKK..KKKK..."
    };

    private static final BufferedImage IMG_TIRADOR;
    private static final BufferedImage IMG_TANQUE;
    private static final BufferedImage IMG_SABOTEADOR;
    private static final BufferedImage IMG_RINZLER_NORMAL;
    private static final BufferedImage IMG_RINZLER_ALERTA;

    static {
        Map<Character, Color> palGold = new HashMap<>();
        palGold.put('K', Color.decode("#09090D"));
        palGold.put('G', Color.decode("#D9A426"));
        palGold.put('Y', Color.decode("#FCE38A"));
        palGold.put('O', Color.decode("#8C6214"));
        palGold.put('W', Color.WHITE);
        palGold.put('B', Color.decode("#00D4FF"));
        palGold.put('V', Color.decode("#4ADE80"));
        palGold.put('A', Color.decode("#FACC15"));
        palGold.put('R', Color.decode("#EF4444"));
        palGold.put('D', Color.decode("#161B28"));
        palGold.put('M', Color.decode("#334155"));
        palGold.put('C', Color.decode("#00E5FF"));
        palGold.put('S', Color.decode("#CBD5E1"));
        IMG_TIRADOR = construirImagen(DAFT_GOLD, palGold);

        Map<Character, Color> palSilver = new HashMap<>();
        palSilver.put('K', Color.decode("#09090D"));
        palSilver.put('W', Color.decode("#F8FAFC"));
        palSilver.put('S', Color.decode("#CBD5E1"));
        palSilver.put('M', Color.decode("#64748B"));
        palSilver.put('D', Color.decode("#161B28"));
        palSilver.put('E', Color.decode("#10B981"));
        palSilver.put('L', Color.decode("#6EE7B7"));
        palSilver.put('V', Color.decode("#0B1120"));
        IMG_TANQUE = construirImagen(DAFT_SILVER, palSilver);

        Map<Character, Color> palFlynn = new HashMap<>();
        palFlynn.put('K', Color.decode("#09090D"));
        palFlynn.put('H', Color.decode("#6B4423"));
        palFlynn.put('B', Color.decode("#3E2511"));
        palFlynn.put('T', Color.decode("#8C5A32"));
        palFlynn.put('P', Color.decode("#F3C39B"));
        palFlynn.put('S', Color.decode("#D99E73"));
        palFlynn.put('D', Color.decode("#111827"));
        palFlynn.put('C', Color.decode("#00E5FF"));
        palFlynn.put('W', Color.decode("#E0F7FF"));
        palFlynn.put('M', Color.decode("#334155"));
        IMG_SABOTEADOR = construirImagen(SAM_FLYNN, palFlynn);

        Map<Character, Color> palRinzler = new HashMap<>();
        palRinzler.put('K', Color.decode("#050507"));
        palRinzler.put('O', Color.decode("#FF9100"));
        palRinzler.put('Y', Color.decode("#FFD000"));
        palRinzler.put('W', Color.WHITE);
        palRinzler.put('D', Color.decode("#1B1B22"));
        IMG_RINZLER_NORMAL = construirImagen(RINZLER, palRinzler);

        Map<Character, Color> palRinzlerAlerta = new HashMap<>(palRinzler);
        palRinzlerAlerta.put('O', Color.decode("#FF1744"));
        palRinzlerAlerta.put('Y', Color.decode("#FF6D00"));
        IMG_RINZLER_ALERTA = construirImagen(RINZLER, palRinzlerAlerta);
    }

    private SpritesPixelArt() {
    }

    private static BufferedImage construirImagen(String[] filas, Map<Character, Color> paleta) {
        int alto = filas.length;
        int ancho = filas[0].length();
        BufferedImage img = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < alto; y++) {
            String linea = filas[y];
            for (int x = 0; x < ancho && x < linea.length(); x++) {
                char ch = linea.charAt(x);
                if (ch == '.') {
                    continue;
                }
                Color c = paleta.get(ch);
                if (c != null) {
                    img.setRGB(x, y, c.getRGB());
                }
            }
        }
        return img;
    }

    public static BufferedImage getSpriteHeroe(TipoHeroe tipo) {
        if (tipo == TipoHeroe.TANQUE) {
            return IMG_TANQUE;
        }
        if (tipo == TipoHeroe.SABOTEADOR) {
            return IMG_SABOTEADOR;
        }
        return IMG_TIRADOR;
    }

    public static BufferedImage getSpriteHeroe(String tipoTexto) {
        return getSpriteHeroe(TipoHeroe.desdeTexto(tipoTexto));
    }

    public static BufferedImage getSpriteGuardia(boolean enPersecucion) {
        return enPersecucion ? IMG_RINZLER_ALERTA : IMG_RINZLER_NORMAL;
    }

    /**
     * Dibuja un sprite pixel-art nítido centrado en (cx, cy) con la altura deseada en píxeles.
     */
    public static void dibujarCentrado(Graphics2D g2, BufferedImage sprite, int cx, int cy, int altoDestino) {
        if (sprite == null || altoDestino <= 0) {
            return;
        }
        Object prevInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        int anchoDestino = (int) Math.round((double) sprite.getWidth() * altoDestino / sprite.getHeight());
        g2.drawImage(sprite, cx - anchoDestino / 2, cy - altoDestino / 2, anchoDestino, altoDestino, null);
        if (prevInterp != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, prevInterp);
        }
    }
}
