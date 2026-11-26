package chronosnap.ui;

import java.awt.*;
import javax.swing.*;

public class RoundButton extends JButton {
    private Color bg, outline;
    private int arc = 40;

    public RoundButton(String text, Color bg) {
        super(text);
        this.bg = bg;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setForeground(textOn(bg));
        setFont(Theme.font(Font.BOLD, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
        setIconTextGap(8);
    }
    public RoundButton(String text, Color bg, Icon icon) { this(text, bg); setIcon(icon); }

    public void setBg(Color c) { bg = c; setForeground(textOn(bg)); repaint(); }
    public void setOutline(Color c) { outline = c; repaint(); }
    public void setArc(int a) { arc = a; repaint(); }
    
    public static Color textOn(Color c) { return Theme.PRIMARY.equals(c) ? Theme.DARK : Color.WHITE; }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.quality(g);
        if (bg != null) {
            Color c = bg;
            if (!isEnabled()) c = Theme.alpha(bg, 110);
            else if (getModel().isPressed()) c = c.darker();
            else if (getModel().isRollover())
                c = new Color(Math.min(255, c.getRed() + 22), Math.min(255, c.getGreen() + 22), Math.min(255, c.getBlue() + 22), c.getAlpha());
            g.setColor(c);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
        }
        if (outline != null) {
            g.setColor(outline);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        g.dispose();
        super.paintComponent(g0);
    }
}
