package chronosnap.ui;

import chronosnap.model.Snap;
import java.awt.*;
import javax.swing.*;

public class ExpiredCard extends RoundPanel {
    public ExpiredCard(Snap s) {
        super(new Color(28, 16, 58, 120), 22, new BorderLayout(12, 0));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        RoundPanel tile = new RoundPanel(new Color(255, 255, 255, 30), 14, new GridBagLayout());
        tile.add(new JLabel(Icons.icon(Icons.T.LOCK, 22, Color.WHITE)));
        tile.setPreferredSize(new Dimension(56, 56));
        add(tile, BorderLayout.WEST);
        VBox t = new VBox();
        t.put(UI.label("Photo Expired", 14, true));
        t.put(UI.wrapped(firstName(s.ownerName) + "'s snap \u00b7 visibility limit reached", 11, false, Theme.MUTED, 250));
        t.put(UI.muted("This photo is no longer available.", 11));
        add(t, BorderLayout.CENTER);
    }
    private static String firstName(String n) { return n.trim().split("\\s+")[0]; }
}