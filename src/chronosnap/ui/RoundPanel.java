package chronosnap.ui;

import java.awt.*;
import javax.swing.JPanel;

public class RoundPanel extends JPanel {
    private Color fill, border;
    private final int arc;

    public RoundPanel(Color fill, int arc) { this(fill, arc, new BorderLayout()); }
    public RoundPanel(Color fill, int arc, LayoutManager lm) {
        super(lm);
        this.fill = fill;
        this.arc = arc;
        setOpaque(false);
    }
    public void setFill(Color c) { fill = c; repaint(); }
    public void setBorderColor(Color c) { border = c; repaint(); }

    @Override public Dimension getMaximumSize() {
        Dimension d = super.getMaximumSize();
        d.height = getPreferredSize().height;
        return d;
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.quality(g);
        if (fill != null) { g.setColor(fill); g.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc); }
        if (border != null) { g.setColor(border); g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc); }
        g.dispose();
        super.paintComponent(g0);
    }
}
