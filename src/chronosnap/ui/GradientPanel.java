package chronosnap.ui;

import java.awt.*;
import javax.swing.JPanel;

public class GradientPanel extends JPanel {
    public GradientPanel() { setOpaque(true); }

    @Override protected void paintComponent(Graphics g0) {
        int h = getHeight();
        if (h <= 0) return;
        Graphics2D g = (Graphics2D) g0.create();
        g.setPaint(new LinearGradientPaint(0, 0, 0, h, Theme.STOPS, Theme.gradient()));
        g.fillRect(0, 0, getWidth(), h);
        g.dispose();
    }
}
