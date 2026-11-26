package chronosnap.ui;

import chronosnap.db.Database;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;

public final class UI {
    static { PopupStyle.install(); }
    private UI() {}

    public static JLabel label(String text, float size, boolean bold, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(c);
        return l;
    }
    public static JLabel label(String text, float size, boolean bold) { return label(text, size, bold, Color.WHITE); }
    public static JLabel muted(String text, float size) { return label(text, size, false, Theme.MUTED); }

    public static JLabel wrapped(String text, float size, boolean bold, Color c, int width) {
        return label(html(fit(text, width, Theme.font(bold ? Font.BOLD : Font.PLAIN, size)), width), size, bold, c);
    }

    private static String fit(String text, int width, Font font) {
        FontMetrics fm = new JLabel().getFontMetrics(font);
        StringBuilder out = new StringBuilder();
        for (String line : text.split("\n", -1)) {
            if (out.length() > 0) out.append('\n');
            StringBuilder cur = new StringBuilder();
            for (String word : line.split("(?<= )", -1)) {
                if (fm.stringWidth(word.trim()) <= width) { out.append(word); continue; }
                if (out.length() > 0 && out.charAt(out.length() - 1) != '\n') out.append('\n');
                cur.setLength(0);
                for (int i = 0; i < word.length(); i++) {
                    char ch = word.charAt(i);
                    if (cur.length() > 0 && fm.stringWidth(cur.toString() + ch) > width) { out.append(cur).append('\n'); cur.setLength(0); }
                    cur.append(ch);
                }
                out.append(cur);
            }
        }
        return out.toString();
    }

    public static JLabel wrappedCenter(String text, float size, boolean bold, Color c, int width) {
        String e = fit(text, width, Theme.font(bold ? Font.BOLD : Font.PLAIN, size))
                .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        JLabel l = label("<html><div style='width:" + width + "px;text-align:center'>" + e + "</div></html>", size, bold, c);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }

    private static java.util.List<String> wrapLines(String text, int width, Font font) {
        FontMetrics fm = new JLabel().getFontMetrics(font);
        java.util.List<String> lines = new java.util.ArrayList<>();
        for (String para : text.split("\n", -1)) {
            StringBuilder cur = new StringBuilder();
            for (String word : para.split(" ")) {
                while (fm.stringWidth(word) > width) {
                    if (cur.length() > 0) { lines.add(cur.toString()); cur.setLength(0); }
                    int i = 1;
                    while (i < word.length() && fm.stringWidth(word.substring(0, i + 1)) <= width) i++;
                    lines.add(word.substring(0, i));
                    word = word.substring(i);
                }
                String trial = cur.length() == 0 ? word : cur + " " + word;
                if (cur.length() > 0 && fm.stringWidth(trial) > width) {
                    lines.add(cur.toString());
                    cur.setLength(0);
                    cur.append(word);
                } else {
                    cur.setLength(0);
                    cur.append(trial);
                }
            }
            lines.add(cur.toString());
        }
        return lines;
    }

    public static JComponent centeredText(String text, float size, boolean bold, Color c, int width) {
        Font f = Theme.font(bold ? Font.BOLD : Font.PLAIN, size);
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (String line : wrapLines(text, width, f)) {
            JLabel l = label(line.isEmpty() ? " " : line, size, bold, c);
            l.setAlignmentX(Component.CENTER_ALIGNMENT);
            p.add(l);
        }
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        return p;
    }

    public static String breakHtml(String text, int width, float size, boolean bold) {
        String e = fit(text, width, Theme.font(bold ? Font.BOLD : Font.PLAIN, size))
                .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        return "<html>" + e + "</html>";
    }

    public static String html(String s, int width) {
        String e = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        return "<html><div style='width:" + width + "px'>" + e + "</div></html>";
    }

    public static <T extends JComponent> T fixed(T c, int w, int h) {
        Dimension d = new Dimension(w, h);
        c.setPreferredSize(d); c.setMinimumSize(d); c.setMaximumSize(d);
        return c;
    }

    public static JPanel clear(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    public static JLabel link(String text, float size, Color c, Runnable action) {
        JLabel l = label(text, size, true, c);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { action.run(); }
        });
        return l;
    }

    public static void clickable(JComponent c, Runnable action) {
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { action.run(); }
        });
    }

    public static JButton iconButton(Icons.T icon, int size, Color c) {
        JButton b = new JButton(Icons.icon(icon, size, c));
        b.setContentAreaFilled(false);
        b.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JScrollPane scroll(JComponent view) {
        JScrollPane sp = new JScrollPane(view, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        sp.setViewportBorder(null);
        sp.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        JScrollBar bar = sp.getVerticalScrollBar();
        bar.setUI(new ThinBar());
        bar.setPreferredSize(new Dimension(6, 0));
        bar.setUnitIncrement(18);
        bar.setOpaque(false);
        return sp;
    }

    private static final class ThinBar extends BasicScrollBarUI {
        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }
        private JButton zero() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b; }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
        @Override protected void paintThumb(Graphics g0, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g = (Graphics2D) g0.create();
            Theme.quality(g);
            g.setColor(new Color(255, 255, 255, 90));
            g.fillRoundRect(r.x, r.y, r.width, r.height, 6, 6);
            g.dispose();
        }
    }

    public static JPanel header(String title, JComponent trailing) {
        JPanel h = clear(new BorderLayout());
        h.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        h.add(label(title, 21, true), BorderLayout.WEST);
        if (trailing != null) h.add(trailing, BorderLayout.EAST);
        return h;
    }

    public static void error(Component parent, Throwable ex) {
        Throwable t = ex instanceof Database.DbException && ex.getCause() != null ? ex.getCause() : ex;
        Modal.message(parent, "Something went wrong", t.getMessage() == null ? t.toString() : t.getMessage());
    }

    public static JLabel footnote(String text) {
        return wrappedCenter(text, 11, false, Theme.MUTED, 280);
    }
}