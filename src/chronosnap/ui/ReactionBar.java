package chronosnap.ui;

import chronosnap.model.Snap;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class ReactionBar extends JPanel {
    private final JLabel count;

    public ReactionBar(Snap s, Runnable onChanged) {
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setOpaque(false);

        count = UI.label(String.valueOf(s.likes), 13, false);
        count.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        count.setAlignmentY(Component.CENTER_ALIGNMENT);
        count.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        count.setToolTipText("See who reacted");
        count.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (s.likes > 0) ReactorsDialog.show(ReactionBar.this, s);
            }
        });

        ReactionButton btn = new ReactionButton(s, () -> {
            count.setText(String.valueOf(s.likes));
            if (onChanged != null) onChanged.run();
        });
        btn.setAlignmentY(Component.CENTER_ALIGNMENT);
        add(btn);
        add(count);
    }
}