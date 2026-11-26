package chronosnap.ui;

import chronosnap.dao.SnapDAO;
import chronosnap.dao.SocialDAO;
import chronosnap.model.Snap;
import chronosnap.model.User;
import chronosnap.util.Session;
import chronosnap.util.TimeUtil;
import java.awt.*;
import java.util.List;
import javax.swing.*;

public class ProfileScreen extends GradientPanel implements Refreshable {
    private final AppFrame app;
    private final VBox content = new VBox();
    private boolean vault;

    public ProfileScreen(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        JButton dots = UI.iconButton(Icons.T.DOTS, 24, Color.WHITE);
        dots.addActionListener(e -> {
            JPopupMenu m = new JPopupMenu();
            JMenuItem edit = new JMenuItem("Edit Profile");
            edit.addActionListener(x -> editProfile());
            JMenuItem set = new JMenuItem("Settings");
            set.addActionListener(x -> app.goTo("Settings"));
            JMenuItem out = new JMenuItem("Log out");
            out.addActionListener(x -> app.showLogoutConfirm());
            m.add(edit); m.add(set); m.addSeparator(); m.add(out);
            m.show(dots, dots.getWidth() - m.getPreferredSize().width, dots.getHeight());
        });
        add(UI.header("Profile", dots), BorderLayout.NORTH);
        content.setBorder(BorderFactory.createEmptyBorder(4, 16, 16, 16));
        add(UI.scroll(content), BorderLayout.CENTER);
    }

    public void showVault() { vault = true; refresh(); }

    private void editProfile() {
        if (EditProfileDialog.show(this)) app.refreshAll();
    }

    @Override public void refresh() {
        User u = Session.user;
        int me = u.id;
        content.removeAll();
        float C = Component.CENTER_ALIGNMENT;

        content.put(new Avatar(u.displayName, u.id, 84).ring(true), C).gap(8);
        content.put(UI.centeredText(u.displayName, 22, true, Color.WHITE, 340), C);
        content.put(UI.centeredText("@" + u.username, 13, false, Theme.MUTED, 340), C).gap(4);
        content.put(UI.centeredText(u.bio == null || u.bio.isEmpty() ? "Collecting little moments, not likes." : u.bio, 13, false, Theme.MUTED, 340), C).gap(14);

        RoundPanel stats = new RoundPanel(Theme.PANEL, 20, new GridLayout(1, 3));
        stats.setBorder(BorderFactory.createEmptyBorder(14, 6, 14, 6));
        stats.add(stat(String.valueOf(SnapDAO.countOf(me)), "Snaps", null));
        stats.add(stat(String.valueOf(SocialDAO.friendCount(me)), "Friends",
                () -> PeopleDialog.show(this, "Friends", () -> SocialDAO.friends(me), this::refresh)));
        stats.add(stat(String.valueOf(SocialDAO.followingCount(me)), "Following",
                () -> PeopleDialog.show(this, "Following", () -> SocialDAO.following(me), this::refresh)));
        content.put(stats, C).gap(12);

        RoundButton edit = new RoundButton("Edit Profile", Theme.DARK);
        edit.addActionListener(e -> editProfile());
        content.put(UI.fixed(edit, 358, 46), C).gap(14);

        List<Snap> live = SnapDAO.myLive(me);
        List<Snap> old = SnapDAO.vault(me);
        JPanel tabs = UI.clear(new GridLayout(1, 2));
        tabs.add(tab("Live snaps \u00b7 " + live.size(), null, !vault, () -> { vault = false; refresh(); }));
        tabs.add(tab("Memory Vault", Icons.T.LOCK, vault, () -> { vault = true; refresh(); }));
        content.put(tabs, C).gap(10);

        JPanel note = UI.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JLabel nl = UI.muted(vault ? "Only you can see these saved memories." : "Live snaps are visible to others until their timer ends.", 12);
        nl.setIcon(Icons.icon(Icons.T.SHIELD, 15, Theme.MUTED));
        nl.setIconTextGap(7);
        note.add(nl);
        content.put(note, C).gap(10);

        List<Snap> shown = vault ? old : live;
        if (shown.isEmpty()) {
            RoundPanel empty = new RoundPanel(Theme.PANEL, 20, new BorderLayout());
            empty.setBorder(BorderFactory.createEmptyBorder(22, 16, 22, 16));
            JLabel l = UI.wrapped(vault ? "Your Memory Vault is empty. Snaps land here automatically when their timer runs out."
                    : "You have no live snaps. Tap Snap to share a moment.", 13, false, Theme.MUTED, 300);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            empty.add(l);
            content.put(empty, C);
        } else {
            JPanel grid = new JPanel(new GridLayout(0, 2, 10, 12)) {
                @Override public Dimension getMaximumSize() { return new Dimension(super.getMaximumSize().width, getPreferredSize().height); }
            };
            grid.setOpaque(false);
            for (Snap s : shown) grid.add(tile(s));
            content.put(grid, C);
        }
        content.revalidate();
        content.repaint();
    }

    private JComponent stat(String value, String label, Runnable click) {
        VBox v = new VBox();
        v.put(UI.label(value, 20, true), Component.CENTER_ALIGNMENT);
        v.put(UI.muted(label, 12), Component.CENTER_ALIGNMENT);
        if (click != null) UI.clickable(v, click);
        return v;
    }

    private JComponent tab(String text, Icons.T icon, boolean active, Runnable click) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g0) {
                super.paintComponent(g0);
                Graphics2D g = (Graphics2D) g0.create();
                g.setColor(active ? Color.WHITE : new Color(255, 255, 255, 60));
                g.fillRect(6, getHeight() - 2, getWidth() - 12, 2);
                g.dispose();
            }
        };
        b.setFont(Theme.font(active ? Font.BOLD : Font.PLAIN, 13));
        b.setForeground(active ? Color.WHITE : Theme.MUTED);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 8, 10, 8));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (icon != null) { b.setIcon(Icons.icon(icon, 14, active ? Color.WHITE : Theme.MUTED)); b.setIconTextGap(6); }
        b.addActionListener(e -> click.run());
        return b;
    }

    private JComponent tile(Snap s) {
        VBox t = new VBox();
        t.put(new SnapImage(s.imagePath, 174, 124, 16).countdown(s)
                .onClick(() -> SnapViewer.show(this, s, this::refresh))
                .onExpire(() -> SwingUtilities.invokeLater(this::refresh)));
        t.gap(6);
        String cap = s.caption.isEmpty() ? "Untitled snap" : s.caption;
        if (cap.length() > 24) cap = cap.substring(0, 23) + "...";
        t.put(UI.wrapped(cap, 13, true, Color.WHITE, 170));
        if (s.isExpired()) t.put(UI.muted(TimeUtil.day(s.dayDiff, s.dateText) + TimeUtil.DOT + "Private", 11));
        else t.put(UI.fixed(new CountdownLabel(s, TimeUtil.DOT + s.audienceLabel()), 170, 20));
        return t;
    }
}