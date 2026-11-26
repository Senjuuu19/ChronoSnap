package chronosnap.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.JComponent;

public class NavBar extends JComponent {
    private static final String[] NAMES = {"Home", "Search", "Snap", "Profile", "Settings"};
    private static final Icons.T[] ICONS = {Icons.T.HOME, Icons.T.SEARCH, Icons.T.PLUS_CIRCLE, Icons.T.USER, Icons.T.GEAR};
    private static final int M = 4, PAD = 6, ITEM = 62, W = 76;   // M = room for the shadow
    private String selected = "Home";

    public NavBar(Consumer<String> onSelect) {
        Dimension d = new Dimension(W, M * 2 + PAD * 2 + ITEM * NAMES.length);
        setPreferredSize(d); setMinimumSize(d); setMaximumSize(d);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int i = (e.getY() - M - PAD) / ITEM;
                if (e.getY() >= M + PAD && i >= 0 && i < NAMES.length) onSelect.accept(NAMES[i]);
            }
        });
    }
    public void setSelected(String name) { selected = name; repaint(); }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.quality(g);
        int pw = getWidth() - M * 2, ph = getHeight() - M * 2, arc = 32;

        for (int i = 4; i >= 1; i--) {
            g.setColor(new Color(0, 0, 0, 14));
            g.fillRoundRect(M - i, M - i + 3, pw + i * 2, ph + i * 2, arc + i * 2, arc + i * 2);
        }
        g.setColor(Theme.alpha(Theme.NAV, 232));
        g.fillRoundRect(M, M, pw, ph, arc, arc);
        g.setColor(new Color(255, 255, 255, 40));
        g.drawRoundRect(M, M, pw - 1, ph - 1, arc, arc);

        for (int i = 0; i < NAMES.length; i++) {
            boolean sel = NAMES[i].equals(selected);
            int y = M + PAD + i * ITEM;
            if (sel) {
                g.setColor(Theme.NAV_SEL);
                g.fillRoundRect(M + 5, y + 2, pw - 10, ITEM - 4, 20, 20);
            }
            Color c = sel ? Color.WHITE : new Color(255, 255, 255, 165);
            Icons.paint(g, ICONS[i], getWidth() / 2.0 - 11, y + 10, 22, c, false);
            g.setFont(Theme.font(sel ? Font.BOLD : Font.PLAIN, 10.5f));
            FontMetrics fm = g.getFontMetrics();
            g.setColor(c);
            g.drawString(NAMES[i], (getWidth() - fm.stringWidth(NAMES[i])) / 2, y + 48);
        }
        g.dispose();
    }
}