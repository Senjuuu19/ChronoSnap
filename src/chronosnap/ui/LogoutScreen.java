package chronosnap.ui;

import java.awt.*;
import javax.swing.*;

public class LogoutScreen extends GradientPanel {
    public LogoutScreen(AppFrame app) {
        setLayout(new BorderLayout());
        JPanel head = UI.clear(new FlowLayout(FlowLayout.LEFT, 8, 0));
        head.setBorder(BorderFactory.createEmptyBorder(16, 12, 0, 12));
        JButton back = UI.iconButton(Icons.T.BACK, 22, Color.WHITE);
        back.addActionListener(e -> app.cancelLogout());
        head.add(back);
        head.add(UI.label("Log out", 20, true));
        add(head, BorderLayout.NORTH);

        RoundPanel card = new RoundPanel(Theme.DARK, 28, new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(24, 22, 20, 22));
        VBox v = new VBox();
        float C = Component.CENTER_ALIGNMENT;
        RoundPanel ring = new RoundPanel(Theme.alpha(Theme.PRIMARY, 60), 999, new GridBagLayout());
        ring.setBorderColor(Theme.alpha(Theme.PRIMARY, 160));
        ring.add(new JLabel(Icons.icon(Icons.T.LOGOUT, 30, Color.WHITE)));
        v.put(UI.fixed(ring, 64, 64), C).gap(16);
        v.put(UI.wrappedCenter("Log out of ChronoSnap?", 19, true, Color.WHITE, 250), C).gap(10);
        v.put(UI.wrappedCenter("You'll need to sign in again to share snaps and open your Memory Vault.", 12, false, Theme.MUTED, 230), C).gap(18);

        RoundButton yes = new RoundButton("Log Out", Theme.PRIMARY);
        yes.addActionListener(e -> app.showAuth());
        RoundButton no = new RoundButton("Stay Logged In", Theme.NAV);
        no.setOutline(new Color(255, 255, 255, 50));
        no.addActionListener(e -> app.cancelLogout());
        v.put(UI.fixed(yes, 282, 48), C).gap(10);
        v.put(UI.fixed(no, 282, 48), C).gap(16);

        JPanel note = UI.clear(new FlowLayout(FlowLayout.CENTER, 0, 0));
        JLabel nl = UI.wrappedCenter("Your private memories stay safely in your account.", 11, false, Theme.MUTED, 200);
        nl.setIcon(Icons.icon(Icons.T.LOCK, 15, Theme.MUTED));
        nl.setIconTextGap(8);
        note.add(nl);
        v.put(note, C);
        card.add(v);

        JPanel mid = UI.clear(new GridBagLayout());
        VBox stack = new VBox();
        stack.put(UI.fixed(card, 326, card.getPreferredSize().height), C).gap(14);
        stack.put(centered(UI.muted("After confirmation you'll return to the sign-in screen.", 11)), C);
        mid.add(UI.fixed(stack, 326, card.getPreferredSize().height + 40));
        add(mid, BorderLayout.CENTER);
    }

    private static JLabel centered(JLabel l) { l.setHorizontalAlignment(SwingConstants.CENTER); return l; }
}