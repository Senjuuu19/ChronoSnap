package chronosnap.ui;

import chronosnap.dao.SnapDAO;
import chronosnap.model.Snap;
import chronosnap.util.Session;
import chronosnap.util.TimeUtil;
import java.awt.*;
import javax.swing.*;

public final class SnapViewer {
    private SnapViewer() {}

    private static JComponent closeX(JDialog d) {
        JComponent b = new JComponent() {
            private boolean hover;
            { addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(java.awt.event.MouseEvent e) { d.dispose(); }
            }); }
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Theme.quality(g);
                g.setColor(new Color(255, 255, 255, hover ? 60 : 28));
                g.fillOval(0, 0, 31, 31);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(11, 11, 20, 20);
                g.drawLine(20, 11, 11, 20);
                g.dispose();
            }
        };
        Dimension sz = new Dimension(32, 32);
        b.setPreferredSize(sz); b.setMinimumSize(sz); b.setMaximumSize(sz);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setToolTipText("Close");
        JPanel wrap = UI.clear(new GridBagLayout());
        wrap.add(b);
        return wrap;
    }

    public static void show(Component parent, Snap s, Runnable onChanged) {
        boolean mine = s.userId == Session.user.id;
        VBox body = new VBox();
        JDialog d = Modal.create(parent, "Snap", body, 380);

        JPanel head = UI.clear(new BorderLayout(10, 0));
        head.add(new Avatar(s.ownerName, s.userId, 36), BorderLayout.WEST);
        VBox names = new VBox();
        names.put(UI.wrapped(s.ownerName, 14, true, Color.WHITE, 220));
        names.put(UI.muted(TimeUtil.ago(s.ageMinutes) + TimeUtil.DOT + s.audienceLabel(), 11));
        head.add(names, BorderLayout.CENTER);
        head.add(closeX(d), BorderLayout.EAST);
        body.put(head).gap(10);

        SnapImage img = new SnapImage(s.imagePath, 344, 344, 18).countdown(s);
        body.put(img).gap(10);
        if (!s.caption.isEmpty()) body.put(UI.wrapped(s.caption, 14, false, Color.WHITE, 330)).gap(8);

        if (s.isExpired() && mine) {
            JPanel note = UI.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
            JLabel l = UI.muted("Private memory \u2013 only you can see this photo.", 12);
            l.setIcon(Icons.icon(Icons.T.LOCK, 14, Theme.MUTED));
            l.setIconTextGap(6);
            note.add(l);
            body.put(note).gap(10);
        }

        RoundButton close = Modal.secondary("Close");
        close.addActionListener(e -> d.dispose());
        JPanel actions = UI.clear(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        RoundButton expireBtn = null;
        JPanel row2 = UI.clear(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        if (mine) {
            if (!s.isExpired()) {
                RoundButton expire = Modal.secondary("End visibility");
                expire.addActionListener(e -> {
                    if (Modal.confirm(d, "End visibility now?", "Others won't be able to see this photo anymore. It moves to your private Memory Vault.", "End now")) {
                        SnapDAO.expireNow(s.id, Session.user.id);
                        d.dispose();
                        if (onChanged != null) onChanged.run();
                    }
                });
                expireBtn = expire;
            }
            RoundButton download = Modal.secondary("Download");
            download.addActionListener(e -> SnapDownload.save(d, s));
            actions.add(download);
            RoundButton del = Modal.secondary(s.isExpired() ? "Delete permanently" : "Delete");
            del.addActionListener(e -> {
                if (Modal.confirm(d, "Delete this snap?", "This permanently removes the photo, including from your Memory Vault.", "Delete")) {
                    SnapDAO.delete(s.id, Session.user.id);
                    d.dispose();
                    if (onChanged != null) onChanged.run();
                }
            });
            actions.add(del, 0);
            if (expireBtn != null) actions.add(expireBtn, 1);
        } else {
            actions.add(new ReactionBar(s, onChanged));
        }
        if (mine) {
            body.put(actions);
        } else {
            actions.add(close);
            body.put(actions);
        }
        Modal.open(d);
    }
}