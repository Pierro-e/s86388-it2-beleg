import java.awt.image.BufferedImage;
import java.util.List;
import java.awt.Graphics2D;

public class JpegDisplay extends JpegDisplayDemo {
    private static final int MCU_HEIGHT = 16;

    // Back = Hintergrundbild
    // foreground = neues Bild
    // list = Indizes der MCU-Zeilen, die nach FEC immer noch kaputten Zeilen
    @Override
    BufferedImage setTransparency(BufferedImage back, BufferedImage foreground, List<Integer> list) {

        // wenn neues Bild nicht vorhanden, dann entweder das letzte Bild
        // anzeigen, oder Start weil es kein vorheriges Bild gibt
        if (foreground == null) {
            return back != null ? back : textImage("Start");
        }
        //
        if (back == null || back == foreground || list == null || list.isEmpty()) {
            return foreground;
        }

        int width = foreground.getWidth();
        int height = foreground.getHeight();

            // Bilder werden an den Stellen, wo MCU-Zeilen fehlen
            // malen in neuesBild(foreground)
        Graphics2D g = foreground.createGraphics();
        try {
                // für jede Zeile, die im Bild fehlt:
            for (int slice : list) {
                    // y = MCU Zeile. Wenn z.B. 9 fehlt, also in slice enthalten ist,
                    // dann is y = 9*16 = 144 , also wird auf höhe von pixel 144 bis 159 das alte bild übermalt
                int y = slice * MCU_HEIGHT;
                    // Spezialfall letzte Zeile (22) y=22*16=352
                    // hight = 360px e.g. y=144 360-352=8, ansonsten immer 16
                int stripHeight = Math.min(MCU_HEIGHT, height - y);

                    // Für Index 9 ist setClip(0, 144, 640, 16)
                g.setClip(0, y, width, stripHeight);
                    // drawImage malt über foreground, aber es kann nur der Clip geändert werden
                g.drawImage(back, 0, 0, null);
            }
        } finally {
            g.dispose();
        }
        // returned Wert, der auf combine geschrieben wird
        return foreground;
    }
}
