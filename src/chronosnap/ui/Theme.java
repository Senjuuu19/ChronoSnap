package chronosnap.ui;

import java.awt.*;

public final class Theme {
    public static final int W = 390, H = 800;
    public static final int NAV_W = 84;
    public static final int SIDEBAR_W = 130;
    public static final Color TOP = new Color(0x3D4152), MID = new Color(0x7E6468), LOW = new Color(0xD49D85), BOT = new Color(0x511A29);
    public static final float[] STOPS = {0f, .42f, .75f, 1f};
    public static Color[] gradient() {return new Color[] {TOP, MID, LOW, BOT};}
    public static final Color PRIMARY = new Color(0xD49D85);
    public static final Color DARK = new Color(0x3D4152);
    public static final Color PANEL = new Color(61, 65, 82, 150);
    public static final Color NAV = new Color(0x511A29);
    public static final Color NAV_SEL = new Color(0x7E6468);
    public static final Color MUTED = new Color(214, 198, 180, 225);
    public static final Color FAINT = new Color(214, 198, 180, 140);
    public static final Color DANGER = new Color(0xD49D85);
    public static final Color OK = new Color(0xD6C6B4);
    
    private static Font load(String file) {
        try (java.io.InputStream in = Theme.class.getResourceAsStream("/chronosnap/fonts/" + file)) {
            if (in != null) {
                Font f = Font.createFont(Font.TRUETYPE_FONT, in);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
                return f;
            }
        } catch (Exception ignored) { }
        try {
            java.io.File f = new java.io.File("fonts", file);
            if (f.exists()) {
                Font font = Font.createFont(Font.TRUETYPE_FONT, f);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
                return font;
            }
        } catch (Exception ignored) { }
        return null;
    }
    private static final Font REGULAR = load("PlusJakartaSans-Regular.ttf"), BOLD = load("PlusJakartaSans-Bold.ttf");
    
    private Theme() {}

    public static Font font(int style, float size) {
    Font base = (style & Font.BOLD) != 0 ? BOLD : REGULAR;
        if (base == null) return new Font("Segoe UI", style, 12).deriveFont(style, size);
            return base.deriveFont(size);
    }

    public static void quality(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    public static Color alpha(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), a); }
}