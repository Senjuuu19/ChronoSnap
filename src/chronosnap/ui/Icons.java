package chronosnap.ui;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.Icon;

public final class Icons {
    public enum T { HOME, SEARCH, PLUS_CIRCLE, USER, GEAR, BELL, HEART, COMMENT, SEND, LOCK, CAMERA, CLOCK, EYE, EYE_OFF,
        MAIL, BACK, CHEVRON, CHEVRON_DOWN, LOGOUT, SHIELD, VAULT, CHECK, CHECK_CIRCLE, DOTS, GLOBE, USER_PLUS, CLOSE_CIRCLE, X }
    private Icons() {}

    private static Line2D ln(double a, double b, double c, double d) { return new Line2D.Double(a, b, c, d); }
    private static Ellipse2D oval(double x, double y, double w, double h) { return new Ellipse2D.Double(x, y, w, h); }
    private static Path2D path(boolean close, double... p) {
        Path2D.Double q = new Path2D.Double();
        q.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) q.lineTo(p[i], p[i + 1]);
        if (close) q.closePath();
        return q;
    }

    public static void paint(Graphics2D g0, T t, double x, double y, double size, Color c, boolean fill) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.quality(g);
        g.translate(x, y);
        g.scale(size / 24.0, size / 24.0);
        g.setColor(c);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (t) {
            case HOME:
                g.draw(path(false, 3, 11, 12, 3, 21, 11));
                g.draw(path(false, 5, 10, 5, 21, 19, 21, 19, 10));
                g.draw(path(false, 10, 21, 10, 14, 14, 14, 14, 21));
                break;
            case SEARCH:
                g.draw(oval(3, 3, 14, 14)); g.draw(ln(15.5, 15.5, 21, 21));
                break;
            case PLUS_CIRCLE:
                g.draw(oval(3, 3, 18, 18)); g.draw(ln(12, 8, 12, 16)); g.draw(ln(8, 12, 16, 12));
                break;
            case USER: {
                g.draw(oval(8, 3, 8, 8));
                Path2D.Double b = new Path2D.Double(); b.moveTo(4, 21); b.curveTo(4, 13.5, 20, 13.5, 20, 21); g.draw(b);
                break; }
            case GEAR:
                g.draw(oval(9, 9, 6, 6)); g.draw(oval(5.5, 5.5, 13, 13));
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    g.draw(ln(12 + Math.cos(a) * 6.8, 12 + Math.sin(a) * 6.8, 12 + Math.cos(a) * 9.6, 12 + Math.sin(a) * 9.6));
                }
                break;
            case BELL: {
                Path2D.Double b = new Path2D.Double();
                b.moveTo(6, 17); b.lineTo(6, 11); b.curveTo(6, 3.5, 18, 3.5, 18, 11); b.lineTo(18, 17); b.lineTo(20, 19); b.lineTo(4, 19); b.closePath();
                g.draw(b); g.draw(ln(10, 22, 14, 22));
                break; }
            case HEART: {
                Path2D.Double b = new Path2D.Double();
                b.moveTo(12, 21); b.curveTo(4, 15, 2, 9.5, 5, 6.2); b.curveTo(8, 3, 11, 5, 12, 7.2);
                b.curveTo(13, 5, 16, 3, 19, 6.2); b.curveTo(22, 9.5, 20, 15, 12, 21); b.closePath();
                if (fill) g.fill(b);
                g.draw(b);
                break; }
            case COMMENT:
                g.draw(new RoundRectangle2D.Double(3, 4, 18, 13, 6, 6)); g.draw(path(false, 8, 17, 7, 21, 12, 17));
                break;
            case SEND:
                g.draw(path(true, 3, 11, 21, 3, 14, 21, 11, 13)); g.draw(ln(11, 13, 21, 3));
                break;
            case LOCK: {
                g.draw(new RoundRectangle2D.Double(5, 11, 14, 10, 3, 3));
                Path2D.Double b = new Path2D.Double(); b.moveTo(8, 11); b.lineTo(8, 8); b.curveTo(8, 1.5, 16, 1.5, 16, 8); b.lineTo(16, 11); g.draw(b);
                break; }
            case CAMERA:
                g.draw(new RoundRectangle2D.Double(2.5, 6.5, 19, 13, 4, 4)); g.draw(oval(8.5, 9.5, 7, 7));
                g.draw(path(false, 8, 6.5, 9.5, 4, 14.5, 4, 16, 6.5));
                break;
            case CLOCK:
                g.draw(oval(3, 3, 18, 18)); g.draw(path(false, 12, 7, 12, 12, 15.5, 14));
                break;
            case EYE: case EYE_OFF: {
                Path2D.Double b = new Path2D.Double();
                b.moveTo(2, 12); b.curveTo(6, 4.5, 18, 4.5, 22, 12); b.curveTo(18, 19.5, 6, 19.5, 2, 12); g.draw(b);
                g.draw(oval(9, 9, 6, 6));
                if (t == T.EYE_OFF) g.draw(ln(4, 4, 20, 20));
                break; }
            case MAIL:
                g.draw(new RoundRectangle2D.Double(3, 5, 18, 14, 3, 3)); g.draw(path(false, 4, 7, 12, 13, 20, 7));
                break;
            case BACK:
                g.draw(ln(20, 12, 4, 12)); g.draw(path(false, 11, 5, 4, 12, 11, 19));
                break;
            case CHEVRON: g.draw(path(false, 9, 5, 16, 12, 9, 19)); break;
            case CHEVRON_DOWN: g.draw(path(false, 5, 9, 12, 16, 19, 9)); break;
            case LOGOUT:
                g.draw(path(false, 10, 4, 4, 4, 4, 20, 10, 20)); g.draw(ln(9, 12, 21, 12)); g.draw(path(false, 17, 8, 21, 12, 17, 16));
                break;
            case SHIELD: {
                Path2D.Double b = new Path2D.Double();
                b.moveTo(12, 3); b.lineTo(20, 6); b.lineTo(20, 12); b.curveTo(20, 17, 16, 20, 12, 22);
                b.curveTo(8, 20, 4, 17, 4, 12); b.lineTo(4, 6); b.closePath(); g.draw(b);
                g.draw(path(false, 8.5, 12, 11, 14.5, 15.5, 9.5));
                break; }
            case VAULT:
                g.draw(new RoundRectangle2D.Double(3, 4, 18, 5, 1.5, 1.5)); g.draw(path(false, 5, 9, 5, 19, 19, 19, 19, 9)); g.draw(ln(10, 13, 14, 13));
                break;
            case CHECK: g.draw(path(false, 5, 12.5, 10, 17, 19, 7)); break;
            case CHECK_CIRCLE: g.draw(oval(3, 3, 18, 18)); g.draw(path(false, 8, 12.5, 11, 15.5, 16, 9)); break;
            case DOTS:
                g.fill(oval(3.2, 10.2, 3.6, 3.6)); g.fill(oval(10.2, 10.2, 3.6, 3.6)); g.fill(oval(17.2, 10.2, 3.6, 3.6));
                break;
            case GLOBE:
                g.draw(oval(3, 3, 18, 18)); g.draw(oval(8, 3, 8, 18)); g.draw(ln(3, 12, 21, 12));
                break;
            case USER_PLUS: {
                g.draw(oval(5, 4, 8, 8));
                Path2D.Double b = new Path2D.Double(); b.moveTo(1.5, 21); b.curveTo(1.5, 14, 16.5, 14, 16.5, 21); g.draw(b);
                g.draw(ln(19, 8, 19, 14)); g.draw(ln(16, 11, 22, 11));
                break; }
            case CLOSE_CIRCLE:
                g.draw(oval(3, 3, 18, 18)); g.draw(ln(9, 9, 15, 15)); g.draw(ln(15, 9, 9, 15));
                break;
            case X: g.draw(ln(6, 6, 18, 18)); g.draw(ln(18, 6, 6, 18)); break;
            default: break;
        }
        g.dispose();
    }

    public static Icon icon(T t, int size, Color c) { return icon(t, size, c, false); }

    public static Icon icon(final T t, final int size, final Color c, final boolean fill) {
        return new Icon() {
            @Override public void paintIcon(Component comp, Graphics g, int x, int y) { paint((Graphics2D) g, t, x, y, size, c, fill); }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    public static Icon letter(final String s, final int size, final Color c) {
        return new Icon() {
            @Override public void paintIcon(Component comp, Graphics g0, int x, int y) {
                Graphics2D g = (Graphics2D) g0.create();
                Theme.quality(g);
                g.setColor(c);
                g.setFont(Theme.font(Font.BOLD, size));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(s, x + (size - fm.stringWidth(s)) / 2, y + (size - fm.getHeight()) / 2 + fm.getAscent());
                g.dispose();
            }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }
}
