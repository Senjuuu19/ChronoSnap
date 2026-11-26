package chronosnap.ui;

import chronosnap.dao.NotificationDAO;
import chronosnap.dao.SocialDAO;
import chronosnap.model.Notif;
import chronosnap.util.Session;
import chronosnap.util.TimeUtil;
import java.awt.*;
import java.util.List;
import javax.swing.*;

public final class NotificationsDialog {
    private NotificationsDialog() {}

    public static void show(Component parent) {
        int me = Session.user.id;
        VBox body = new VBox();
        JDialog d = Modal.create(parent, "Notifications", body, 380);
        body.put(UI.label("Notifications", 17, true)).gap(10);
        VBox list = new VBox();
        JScrollPane sp = UI.scroll(list);
        sp.setPreferredSize(new Dimension(340, 330));
        body.put(sp).gap(10);

        Runnable[] load = new Runnable[1];
        load[0] = () -> {
            list.removeAll();
            List<Notif> ns = NotificationDAO.list(me);
            if (ns.isEmpty()) list.put(UI.muted("You're all caught up.", 13));
            for (Notif n : ns) {
                RoundPanel card = new RoundPanel(n.read ? new Color(255, 255, 255, 14) : new Color(108, 92, 231, 90), 16, new BorderLayout(0, 6));
                card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
                VBox t = new VBox();
                t.put(UI.wrapped(n.message, 13, false, Color.WHITE, 300));
                t.put(UI.label(TimeUtil.ago(n.ageMinutes), 11, false, Theme.MUTED));
                card.add(t, BorderLayout.CENTER);
                if ("FRIEND_REQUEST".equals(n.type)) {
                    RoundButton yes = Modal.primary("Accept"), no = Modal.secondary("Decline");
                    yes.addActionListener(e -> { SocialDAO.accept(n.actorId, me, Session.user.displayName); load[0].run(); });
                    no.addActionListener(e -> { SocialDAO.decline(n.actorId, me); load[0].run(); });
                    JPanel row = UI.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
                    row.add(yes); row.add(Box.createHorizontalStrut(8)); row.add(no);
                    card.add(row, BorderLayout.SOUTH);
                }
                list.put(card).gap(8);
            }
            list.revalidate();
            list.repaint();
            d.pack();
        };
        load[0].run();
        NotificationDAO.markAllRead(me);

        RoundButton clear = Modal.secondary("Clear all"), close = Modal.primary("Close");
        clear.addActionListener(e -> { NotificationDAO.clearAll(me); load[0].run(); });
        close.addActionListener(e -> d.dispose());
        body.put(Modal.buttons(clear, close));
        Modal.open(d);
    }
}