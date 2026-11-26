package chronosnap.ui;

import chronosnap.dao.SnapDAO;
import chronosnap.model.Snap;
import chronosnap.util.Session;
import chronosnap.util.TimeUtil;
import java.awt.*;
import javax.swing.*;

public class SnapCard extends RoundPanel {
    private final Snap s;
    private final Runnable reload;

    public SnapCard(Snap s, Runnable reload) {
        super(Theme.PANEL, 22, new BorderLayout(0, 8));
        this.s = s;
        this.reload = reload;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));

        JPanel head = UI.clear(new BorderLayout(10, 0));
        JPanel who = UI.clear(new BorderLayout(10, 0));
        Avatar avatar = new Avatar(s.ownerName, s.userId, 38);
        who.add(avatar, BorderLayout.WEST);
        VBox names = new VBox();
        JLabel ownerLabel = UI.wrapped(s.ownerName, 14, true, Color.WHITE, 220);
        names.put(ownerLabel);
        if (s.userId != Session.user.id) {
            Runnable openProfile = () -> UserProfileDialog.show(this, s.userId, reload);
            UI.clickable(ownerLabel, openProfile);
            UI.clickable(avatar, openProfile);
            ownerLabel.setToolTipText("View profile");
        }
        names.put(UI.muted(TimeUtil.ago(s.ageMinutes) + TimeUtil.DOT + s.audienceLabel(), 11));
        who.add(names, BorderLayout.CENTER);
        head.add(who, BorderLayout.CENTER);
        JButton dots = UI.iconButton(Icons.T.DOTS, 22, Color.WHITE);
        dots.addActionListener(e -> menu(dots));
        head.add(dots, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        VBox mid = new VBox();
        mid.put(new SnapImage(s.imagePath, 334, 190, 16).countdown(s)
                .onClick(() -> SnapViewer.show(this, s, reload))
                .onExpire(() -> SwingUtilities.invokeLater(reload)));
        if (!s.caption.isEmpty()) mid.gap(8).put(UI.wrapped(s.caption, 14, false, Color.WHITE, 330));
        add(mid, BorderLayout.CENTER);

        JPanel actions = UI.clear(new BorderLayout());
        JPanel left = UI.clear(new FlowLayout(FlowLayout.LEFT, 4, 0));
        left.add(new ReactionBar(s, null));
        actions.add(left, BorderLayout.WEST);
        JButton send = UI.iconButton(Icons.T.SEND, 21, Color.WHITE);
        send.addActionListener(e -> ShareDialog.show(this, s));
        actions.add(send, BorderLayout.EAST);
        add(actions, BorderLayout.SOUTH);
    }

    private void menu(Component anchor) {
        JPopupMenu m = new JPopupMenu();
        if (s.userId == Session.user.id) {
            JMenuItem expire = new JMenuItem("End visibility now (move to Memory Vault)");
            expire.addActionListener(e -> {
                if (Modal.confirm(this, "End visibility now?", "Others won't be able to see this photo anymore. It moves to your private Memory Vault.", "End now")) {
                    SnapDAO.expireNow(s.id, Session.user.id);
                    reload.run();
                }
            });
            JMenuItem del = new JMenuItem("Delete snap");
            del.addActionListener(e -> {
                if (Modal.confirm(this, "Delete this snap?", "This permanently removes the photo.", "Delete")) {
                    SnapDAO.delete(s.id, Session.user.id);
                    reload.run();
                }
            });
            JMenuItem dl = new JMenuItem("Download photo");
            dl.addActionListener(e -> SnapDownload.save(this, s));
            m.add(dl);
            m.addSeparator();
            m.add(expire);
            m.add(del);
        } else {
            JMenuItem rep = new JMenuItem("Report this snap");
            rep.addActionListener(e -> Modal.message(this, "Thanks for letting us know", "We'll review this snap. It will disappear on its own when its timer runs out."));
            JMenuItem profile = new JMenuItem("View " + s.ownerName + "'s profile");
            profile.addActionListener(e -> UserProfileDialog.show(this, s.userId, reload));
            m.add(profile);
            m.add(rep);
        }
        m.show(anchor, -m.getPreferredSize().width + anchor.getWidth(), anchor.getHeight());
    }
}