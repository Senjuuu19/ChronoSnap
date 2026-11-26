package chronosnap.ui;

import java.awt.*;

public class Chip extends RoundButton {
    private boolean active;

    public Chip(String text) {
        super(text, Theme.DARK);
        setArc(40);
        setFont(Theme.font(Font.BOLD, 12));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15));
    }
    public Chip(String text, Icons.T icon) {
        this(text);
        setIcon(Icons.icon(icon, 14, Color.WHITE));
        setIconTextGap(6);
    }
    public Chip setActive(boolean a) {
        active = a;
        setBg(a ? Theme.PRIMARY : Theme.DARK);
        return this;
    }
    public boolean isActive() { return active; }
}
