package chronosnap.ui;

import chronosnap.dao.ReactionDAO;
import chronosnap.model.Snap;
import chronosnap.util.Session;
import java.awt.*;
import javax.swing.*;

public class ReactionButton extends RoundButton {
    private final Snap s;
    private final Runnable onChanged;
    private String mine;

    public ReactionButton(Snap s, Runnable onChanged) {
        super("", null);
        this.s = s;
        this.onChanged = onChanged;
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 8));
        setFont(Theme.font(Font.PLAIN, 13));
        if (s.liked) {
            try { mine = ReactionDAO.mine(s.id, Session.user.id); } catch (RuntimeException ex) { mine = null; }
            if (mine == null) mine = ReactionDAO.HEART;
        }
        addActionListener(e -> react(mine == null ? ReactionDAO.HEART : mine));
        ReactionPicker.attach(this, this::react);
        refreshLook();
    }

    private void react(String emoji) {
        try {
            mine = ReactionDAO.react(s, Session.user.id, Session.user.displayName, mine, emoji);
        } catch (RuntimeException ex) {
            UI.error(this, ex);
            return;
        }
        refreshLook();
        if (onChanged != null) onChanged.run();
    }

    private void refreshLook() {
        setIcon(mine == null ? Icons.icon(Icons.T.HEART, 21, Color.WHITE, false) : new EmojiIcon(mine, 22));
        setText("");
    }

    private static final class EmojiIcon implements Icon {
        private final String em;
        private final int size;
        EmojiIcon(String em, int size) { this.em = em; this.size = size; }
        @Override public int getIconWidth() { return size + 4; }
        @Override public int getIconHeight() { return size + 4; }
        @Override public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.quality(g);
            g.setFont(ReactionPicker.emojiFont(size - 3));
            g.setColor(Color.WHITE);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(em, x + (getIconWidth() - fm.stringWidth(em)) / 2,
                    y + (getIconHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}