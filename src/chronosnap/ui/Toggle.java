package chronosnap.ui;

import java.awt.*;
import java.awt.event.*;
import java.util.function.Consumer;
import javax.swing.JComponent;

public class Toggle extends JComponent {
    private boolean on;
    private Consumer<Boolean> listener;

    public Toggle(boolean on) {
        this.on = on;
        Dimension d = new Dimension(48, 28);
        setPreferredSize(d); setMinimumSize(d); setMaximumSize(d);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                Toggle.this.on = !Toggle.this.on;
                repaint();
                if (listener != null) listener.accept(Toggle.this.on);
            }
        });
    }
    public boolean isOn() { return on; }
    public void onChange(Consumer<Boolean> l) { listener = l; }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.quality(g);
        g.setColor(on ? Theme.PRIMARY : new Color(255, 255, 255, 60));
        g.fillRoundRect(0, 2, 47, 24, 24, 24);
        g.setColor(Color.WHITE);
        g.fillOval(on ? 24 : 3, 4, 20, 20);
        g.dispose();
    }
}
