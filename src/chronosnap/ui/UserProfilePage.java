package chronosnap.ui;

import chronosnap.dao.SnapDAO;
import chronosnap.dao.SocialDAO;
import chronosnap.model.Person;
import chronosnap.model.Snap;
import chronosnap.util.Session;
import chronosnap.util.TimeUtil;
import java.awt.*;
import java.util.List;
import javax.swing.*;

public class UserProfilePage extends GradientPanel {
    private final VBox body = new VBox();
    private final JScrollPane scroll;
    private int personId;
    private Runnable onChange;

    public UserProfilePage() {
        setLayout(new BorderLayout());
        add(UI.header("Profile", null), BorderLayout.NORTH);
        body.setBorder(BorderFactory.createEmptyBorder(4, 16, 16, 16));
        scroll = UI.scroll(body);
        add(scroll, BorderLayout.CENTER);
    }

    public void load(int personId, Runnable onChange) {
        this.personId = personId;
        this.onChange = onChange;
        render();
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    private void render() {
        int me = Session.user.id;
        float C = Component.CENTER_ALIGNMENT;
        Person p = SocialDAO.person(me, personId);
        body.removeAll();
        if (p == null) {
            body.put(UI.muted("This account no longer exists.", 13), C);
            body.revalidate();
            body.repaint();
            return;
        }

        body.put(new Avatar(p.displayName, p.id, 84).ring(true), C).gap(8);
        body.put(UI.centeredText(p.displayName, 22, true, Color.WHITE, 340), C);
        body.put(UI.centeredText("@" + p.username, 13, false, Theme.MUTED, 340), C).gap(4);
        if (p.bio != null && !p.bio.isEmpty())
            body.put(UI.centeredText(p.bio, 13, false, Theme.MUTED, 340), C).gap(4);
        if (p.mutual > 0)
            body.put(UI.centeredText(p.mutual + " mutual friend" + (p.mutual > 1 ? "s" : ""), 12, false, Theme.MUTED, 340), C);
        body.gap(14);

        RoundPanel stats = new RoundPanel(Theme.PANEL, 20, new GridLayout(1, 3));
        stats.setBorder(BorderFactory.createEmptyBorder(14, 6, 14, 6));
        stats.add(stat(String.valueOf(p.liveSnaps), "Snaps", null));
        stats.add(stat(String.valueOf(SocialDAO.friendCount(p.id)), "Friends",
                () -> PeopleDialog.show(this, "Friends", () -> SocialDAO.friends(p.id), this::render)));
        stats.add(stat(String.valueOf(SocialDAO.followingCount(p.id)), "Following",
                () -> PeopleDialog.show(this, "Following", () -> SocialDAO.following(p.id), this::render)));
        body.put(stats, C).gap(12);

        JPanel btns = UI.clear(new FlowLayout(FlowLayout.CENTER, 8, 0));
        switch (p.relation) {
            case "FRIEND": {
                RoundButton b = Modal.secondary("Unfriend");
                b.setIcon(Icons.icon(Icons.T.CHECK_CIRCLE, 15, Color.WHITE));
                b.addActionListener(e -> {
                    if (Modal.confirm(this, "Unfriend " + p.displayName + "?", "They will no longer see your Friends-only snaps.", "Unfriend")) {
                        SocialDAO.removeFriendship(me, p.id);
                        changed(); render();
                    }
                });
                btns.add(b);
                break; }
            case "SENT": {
                RoundButton b = Modal.secondary("Request sent \u2013 cancel");
                b.addActionListener(e -> { SocialDAO.removeFriendship(me, p.id); changed(); render(); });
                btns.add(b);
                break; }
            case "RECEIVED": {
                RoundButton yes = Modal.primary("Accept request"), no = Modal.secondary("Decline");
                yes.addActionListener(e -> { SocialDAO.accept(p.id, me, Session.user.displayName); changed(); render(); });
                no.addActionListener(e -> { SocialDAO.decline(p.id, me); changed(); render(); });
                btns.add(yes); btns.add(no);
                break; }
            default: {
                RoundButton b = Modal.primary("Add friend");
                b.setIcon(Icons.icon(Icons.T.USER_PLUS, 15, Color.WHITE));
                b.addActionListener(e -> { SocialDAO.sendRequest(me, p.id, Session.user.displayName); changed(); render(); });
                btns.add(b); }
        }
        if (!"FRIEND".equals(p.relation)) {
            RoundButton f = p.following ? Modal.secondary("Following") : Modal.secondary("Follow");
            f.addActionListener(e -> {
                if (p.following) SocialDAO.unfollow(me, p.id); else SocialDAO.follow(me, p.id);
                changed(); render();
            });
            btns.add(f);
        }
        body.put(btns, C).gap(16);

        body.put(left(UI.label("Live snaps \u00b7 " + p.liveSnaps, 14, true)), C).gap(10);
        List<Snap> live = SnapDAO.liveOf(me, p.id);
        if (live.isEmpty()) {
            RoundPanel empty = new RoundPanel(Theme.PANEL, 20, new BorderLayout());
            empty.setBorder(BorderFactory.createEmptyBorder(22, 16, 22, 16));
            JLabel l = UI.wrapped("No live snaps you can see right now.", 13, false, Theme.MUTED, 300);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            empty.add(l);
            body.put(empty, C);
        } else {
            JPanel grid = new JPanel(new GridLayout(0, 2, 10, 12)) {
                @Override public Dimension getMaximumSize() { return new Dimension(super.getMaximumSize().width, getPreferredSize().height); }
            };
            grid.setOpaque(false);
            for (Snap s : live) grid.add(tile(s));
            body.put(grid, C);
        }
        body.revalidate();
        body.repaint();
    }

    private JComponent tile(Snap s) {
        VBox t = new VBox();
        t.put(new SnapImage(s.imagePath, 174, 124, 16).countdown(s)
                .onClick(() -> SnapViewer.show(this, s, this::render))
                .onExpire(() -> SwingUtilities.invokeLater(this::render)));
        t.gap(6);
        String cap = s.caption == null || s.caption.isEmpty() ? "Untitled snap" : s.caption;
        if (cap.length() > 24) cap = cap.substring(0, 23) + "...";
        t.put(UI.wrapped(cap, 13, true, Color.WHITE, 170));
        t.put(UI.fixed(new CountdownLabel(s, TimeUtil.DOT + s.audienceLabel()), 170, 20));
        return t;
    }

    private JComponent stat(String value, String label, Runnable click) {
        VBox v = new VBox();
        v.put(UI.label(value, 20, true), Component.CENTER_ALIGNMENT);
        v.put(UI.muted(label, 12), Component.CENTER_ALIGNMENT);
        if (click != null) UI.clickable(v, click);
        return v;
    }

    private static JComponent left(JComponent c) {
        JPanel p = UI.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.add(c);
        return p;
    }

    private void changed() { if (onChange != null) onChange.run(); }
}