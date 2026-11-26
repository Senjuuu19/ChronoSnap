package chronosnap.ui;

import java.awt.*;
import javax.swing.*;

public class VBox extends JPanel implements Scrollable {
    public VBox() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
    }
    public VBox put(JComponent c) { return put(c, Component.LEFT_ALIGNMENT); }
    public VBox put(JComponent c, float alignX) { c.setAlignmentX(alignX); add(c); return this; }
    public VBox gap(int h) { add(Box.createVerticalStrut(h)); return this; }

    @Override public Dimension getMaximumSize() {
        Dimension d = super.getMaximumSize();
        d.height = getPreferredSize().height;
        return d;
    }
    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 20; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 120; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}
