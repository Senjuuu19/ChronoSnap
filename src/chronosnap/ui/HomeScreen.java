package chronosnap.ui;

import chronosnap.dao.NotificationDAO;
import chronosnap.dao.SnapDAO;
import chronosnap.model.Snap;
import chronosnap.util.Session;
import java.awt.*;
import java.util.List;
import javax.swing.*;

public class HomeScreen extends GradientPanel implements Refreshable {
    private static final String[] TABS = {"For you", "Following", "Friends"};
    private String tab = TABS[0];
    private final Chip[] chips = new Chip[TABS.length];
    private final VBox feed = new VBox();
    private final Bell bell = new Bell();
    private final JScrollPane scroll;

    public HomeScreen() {
        setLayout(new BorderLayout());
        VBox top = new VBox();
        JPanel row = UI.clear(new BorderLayout());
        row.add(UI.label("In the moment", 24, true), BorderLayout.WEST);
        row.add(bell, BorderLayout.EAST);
        top.put(row).gap(0);
        top.put(UI.muted("Catch it before it's gone.", 13)).gap(10);
        JPanel chipRow = UI.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        for (int i = 0; i < TABS.length; i++) {
            final String name = TABS[i];
            chips[i] = new Chip(name);
            chips[i].addActionListener(e -> { tab = name; reload(); });
            chipRow.add(chips[i]);
            chipRow.add(Box.createHorizontalStrut(8));
        }
        top.put(chipRow).gap(8);
        top.setBorder(BorderFactory.createEmptyBorder(10, 18, 4, 18));
        add(top, BorderLayout.NORTH);

        feed.setBorder(BorderFactory.createEmptyBorder(6, 16, 16, 16));
        scroll = UI.scroll(feed);
        add(scroll, BorderLayout.CENTER);
    }

    @Override public void refresh() { reload(); }

    public void refreshBadge() {
        bell.unread = Session.user == null ? 0 : NotificationDAO.unread(Session.user.id);
        bell.repaint();
    }

    private void reload() {
        int v = Session.user.id;
        for (int i = 0; i < TABS.length; i++) chips[i].setActive(TABS[i].equals(tab));
        int pos = scroll.getVerticalScrollBar().getValue();
        feed.removeAll();
        List<Snap> snaps = SnapDAO.feed(v, tab);
        for (Snap s : snaps) feed.put(new SnapCard(s, this::reload)).gap(12);
        if (!"Friends".equals(tab)) {
            for (Snap s : SnapDAO.recentlyExpired(v)) feed.put(new ExpiredCard(s)).gap(12);
        }
        if (snaps.isEmpty()) {
            RoundPanel empty = new RoundPanel(Theme.PANEL, 22, new BorderLayout(0, 6));
            empty.setBorder(BorderFactory.createEmptyBorder(26, 20, 26, 20));
            VBox t = new VBox();
            t.put(UI.label("Nothing live right now", 16, true), Component.CENTER_ALIGNMENT).gap(6);
            t.put(UI.wrappedCenter("Post a snap, or add friends and follow people from Search to fill your timeline.", 13, false, Theme.MUTED, 270), Component.CENTER_ALIGNMENT);
            empty.add(t);
            feed.put(empty).gap(12);
        }
        feed.put(centered(UI.footnote("Every snap is visible for 24 hours or less.")));
        feed.revalidate();
        feed.repaint();
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(pos));
        refreshBadge();
    }

    private static JLabel centered(JLabel l) { l.setHorizontalAlignment(SwingConstants.CENTER); return l; }

    private final class Bell extends JComponent {
        long unread;
        Bell() {
            Dimension d = new Dimension(34, 34);
            setPreferredSize(d); setMinimumSize(d); setMaximumSize(d);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    NotificationsDialog.show(HomeScreen.this);
                    refreshBadge();
                    reload();
                }
            });
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.quality(g);
            Icons.paint(g, Icons.T.BELL, 5, 5, 24, Color.WHITE, false);
            long n = unread;
            if (n > 0) {
                String t = n > 9 ? "9+" : String.valueOf(n);
                g.setColor(Theme.PRIMARY);
                g.fillOval(17, 1, 16, 16);
                g.setColor(Theme.DARK);
                g.setFont(Theme.font(Font.BOLD, 9));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(t, 25 - fm.stringWidth(t) / 2, 12.5f);
            }
            g.dispose();
        }
    }
}