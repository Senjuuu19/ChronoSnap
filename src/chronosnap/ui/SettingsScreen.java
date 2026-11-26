package chronosnap.ui;

import chronosnap.dao.UserDAO;
import chronosnap.model.User;
import chronosnap.util.Session;
import java.awt.*;
import javax.swing.*;

public class SettingsScreen extends GradientPanel implements Refreshable {
    private static final Color ROW = new Color(24, 14, 48, 175);
    private final AppFrame app;
    private final VBox content = new VBox();

    public SettingsScreen(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        add(UI.header("Settings", null), BorderLayout.NORTH);
        content.setBorder(BorderFactory.createEmptyBorder(4, 16, 16, 16));
        add(UI.scroll(content), BorderLayout.CENTER);
    }

    @Override public void refresh() {
        User u = Session.user;
        content.removeAll();

        RoundPanel acc = new RoundPanel(ROW, 20, new BorderLayout(12, 0));
        acc.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 14));
        acc.add(new Avatar(u.displayName, u.id, 46), BorderLayout.WEST);
        VBox n = new VBox();
        n.put(UI.wrapped(u.displayName, 15, true, Color.WHITE, 210));
        n.put(UI.wrapped(u.email, 12, false, Theme.MUTED, 210));
        acc.add(n, BorderLayout.CENTER);
        acc.add(new JLabel(Icons.icon(Icons.T.CHEVRON, 20, Color.WHITE)), BorderLayout.EAST);
        UI.clickable(acc, () -> { if (EditProfileDialog.show(this)) app.refreshAll(); });
        content.put(acc).gap(12);

        RoundPanel def = new RoundPanel(ROW, 20, new BorderLayout());
        def.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        VBox d = new VBox();
        d.put(UI.label("Snap defaults", 15, true)).gap(10);
        JPanel r1 = UI.clear(new BorderLayout());
        r1.add(UI.muted("Visibility duration", 13), BorderLayout.WEST);
        r1.add(pill(u.defaultHours + "h", Icons.T.CHEVRON_DOWN, new String[]{"6 hours", "12 hours", "18 hours", "24 hours"},
                i -> { UserDAO.updateDefaults(u.id, (i + 1) * 6, u.defaultAudience); reload(); }), BorderLayout.EAST);
        d.put(r1).gap(8);
        JPanel r2 = UI.clear(new BorderLayout());
        r2.add(UI.muted("Default audience", 13), BorderLayout.WEST);
        r2.add(pill("EVERYONE".equals(u.defaultAudience) ? "Everyone" : "Friends", Icons.T.CHEVRON_DOWN, new String[]{"Everyone", "Friends"},
                i -> { UserDAO.updateDefaults(u.id, u.defaultHours, i == 0 ? "EVERYONE" : "FRIENDS"); reload(); }), BorderLayout.EAST);
        d.put(r2).gap(10);
        d.put(UI.wrapped("Maximum visibility: 24 hours. You can change these settings before each post.", 11, false, Theme.MUTED, 316));
        def.add(d);
        content.put(def).gap(12);

        Toggle t = new Toggle(u.notifications);
        t.onChange(on -> { UserDAO.setNotifications(u.id, on); Session.user.notifications = on; });
        content.put(row(Icons.T.BELL, "Notifications", "Friends, reactions and expiry reminders", t, null)).gap(10);

        content.put(row(Icons.T.SHIELD, "Privacy & security", "Manage your account and connections",
                new JLabel(Icons.icon(Icons.T.CHEVRON, 20, Color.WHITE)), () -> {
                    if (PrivacyDialog.show(this)) app.showAuth();
                })).gap(10);

        content.put(row(Icons.T.VAULT, "Memory Vault", "Expired photos \u00b7 visible only to you",
                new JLabel(Icons.icon(Icons.T.CHEVRON, 20, Color.WHITE)), app::openVault)).gap(14);

        RoundButton out = new RoundButton("Log Out", Theme.DARK, Icons.icon(Icons.T.LOGOUT, 18, Color.WHITE));
        out.addActionListener(e -> app.showLogoutConfirm());
        content.put(UI.fixed(out, 358, 48)).gap(12);
        JLabel ver = UI.muted("ChronoSnap \u00b7 Version 1.0", 11);
        ver.setHorizontalAlignment(SwingConstants.CENTER);
        content.put(UI.fixed(ver, 358, 16));
        content.revalidate();
        content.repaint();
    }

    private void reload() {
        Session.user = UserDAO.byId(Session.user.id);
        refresh();
    }

    private JComponent row(Icons.T icon, String title, String sub, JComponent trailing, Runnable click) {
        RoundPanel r = new RoundPanel(ROW, 20, new BorderLayout(12, 0));
        r.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        r.add(new JLabel(Icons.icon(icon, 22, Color.WHITE)), BorderLayout.WEST);
        VBox t = new VBox();
        t.put(UI.label(title, 14, true));
        t.put(UI.muted(sub, 11));
        r.add(t, BorderLayout.CENTER);
        r.add(trailing, BorderLayout.EAST);
        if (click != null) UI.clickable(r, click);
        return r;
    }

    private JComponent pill(String text, Icons.T icon, String[] options, java.util.function.IntConsumer pick) {
        RoundButton b = new RoundButton(text, new Color(108, 92, 231, 70), Icons.icon(icon, 14, Color.WHITE));
        b.setArc(40);
        b.setOutline(Theme.PRIMARY);
        b.setFont(Theme.font(Font.BOLD, 12));
        b.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 12));
        b.setHorizontalTextPosition(SwingConstants.LEFT);
        b.addActionListener(e -> {
            JPopupMenu m = new JPopupMenu();
            for (int i = 0; i < options.length; i++) {
                final int idx = i;
                JMenuItem mi = new JMenuItem(options[i]);
                mi.addActionListener(x -> pick.accept(idx));
                m.add(mi);
            }
            m.show(b, 0, b.getHeight());
        });
        return b;
    }
}