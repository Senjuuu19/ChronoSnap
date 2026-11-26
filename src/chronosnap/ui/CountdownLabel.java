package chronosnap.ui;

import chronosnap.model.Snap;
import chronosnap.util.TimeUtil;
import java.awt.Font;
import javax.swing.JLabel;

public class CountdownLabel extends JLabel {
    private final Snap snap;
    private final String suffix;
    private final Runnable tick = this::update;

    public CountdownLabel(Snap s, String suffix) {
        this.snap = s;
        this.suffix = suffix;
        setFont(Theme.font(Font.PLAIN, 11));
        setForeground(Theme.MUTED);
        setIconTextGap(5);
        update();
    }
    private void update() {
        boolean live = snap.secondsLeft() > 0;
        setIcon(live ? Icons.icon(Icons.T.CLOCK, 12, Theme.MUTED) : null);
        setText(TimeUtil.left(snap.secondsLeft()) + suffix);
    }
    @Override public void addNotify() { super.addNotify(); Ticker.add(tick); }
    @Override public void removeNotify() { Ticker.remove(tick); super.removeNotify(); }
}
