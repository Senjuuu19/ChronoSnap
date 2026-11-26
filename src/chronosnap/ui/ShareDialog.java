package chronosnap.ui;

import chronosnap.dao.NotificationDAO;
import chronosnap.dao.SocialDAO;
import chronosnap.model.Person;
import chronosnap.model.Snap;
import chronosnap.util.Session;
import java.awt.*;
import java.util.List;
import javax.swing.*;

public final class ShareDialog {
    private ShareDialog() {}

    public static void show(Component parent, Snap s) {
        VBox body = new VBox();
        JDialog d = Modal.create(parent, "Send to a friend", body, 360);
        body.put(UI.label("Send to a friend", 17, true)).gap(4);
        body.put(UI.wrapped("They'll get a notification. They can only open it while it's live and if the audience allows it.", 12, false, Theme.MUTED, 300)).gap(10);
        List<Person> friends = SocialDAO.friends(Session.user.id);
        if (friends.isEmpty()) body.put(UI.muted("You have no friends yet. Add some from Search.", 13));
        VBox list = new VBox();
        for (Person p : friends) {
            RoundButton b = new RoundButton(UI.breakHtml(p.displayName + "  (@" + p.username + ")", 250, 14, true), new Color(255, 255, 255, 22), Icons.icon(Icons.T.SEND, 16, Color.WHITE));
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.addActionListener(e -> {
                NotificationDAO.add(p.id, "SHARE", Session.user.id, s.id, Session.user.displayName + " sent you a snap by " + s.ownerName + ".");
                d.dispose();
                Modal.message(parent, "Sent", "Your friend " + p.displayName + " has been notified.");
            });
            list.put(b, Component.LEFT_ALIGNMENT).gap(6);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, b.getPreferredSize().height));
        }
        JScrollPane sp = UI.scroll(list);
        sp.setPreferredSize(new Dimension(320, Math.min(220, 50 * Math.max(1, friends.size()))));
        if (!friends.isEmpty()) body.put(sp).gap(10);
        RoundButton close = Modal.secondary("Close");
        close.addActionListener(e -> d.dispose());
        body.put(Modal.buttons(close));
        Modal.open(d);
    }
}