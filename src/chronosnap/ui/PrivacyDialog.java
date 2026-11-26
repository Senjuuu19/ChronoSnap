package chronosnap.ui;

import chronosnap.dao.UserDAO;
import chronosnap.util.Session;
import java.awt.*;
import javax.swing.*;

public final class PrivacyDialog {
    private PrivacyDialog() {}

    public static boolean show(Component parent) {
        boolean[] deleted = {false};
        VBox body = new VBox();
        JDialog d = Modal.create(parent, "Privacy & security", body, 380);
        body.put(UI.label("Privacy & security", 17, true)).gap(8);
        body.put(UI.wrapped("Your Memory Vault is private. Expired snaps are only ever visible to you, never to other people or in search.", 12, false, Theme.MUTED, 340)).gap(14);

        RoundButton pw = new RoundButton("Change password", new Color(255, 255, 255, 24), Icons.icon(Icons.T.LOCK, 16, Color.WHITE));
        pw.setHorizontalAlignment(SwingConstants.LEFT);
        pw.addActionListener(e -> changePassword(d));
        RoundButton del = new RoundButton("Delete account", new Color(255, 80, 110, 60), Icons.icon(Icons.T.CLOSE_CIRCLE, 16, Color.WHITE));
        del.setHorizontalAlignment(SwingConstants.LEFT);
        del.addActionListener(e -> {
            if (Modal.confirm(d, "Delete your account?", "This permanently deletes your profile, all your snaps and your Memory Vault. This cannot be undone.", "Delete account")) {
                UserDAO.delete(Session.user.id);
                deleted[0] = true;
                d.dispose();
            }
        });
        body.put(UI.fixed(pw, 344, 44)).gap(8).put(UI.fixed(del, 344, 44)).gap(14);
        RoundButton close = Modal.secondary("Close");
        close.addActionListener(e -> d.dispose());
        body.put(Modal.buttons(close));
        Modal.open(d);
        return deleted[0];
    }

    private static void changePassword(Component parent) {
        boolean social = !"LOCAL".equals(Session.user.provider);
        VBox body = new VBox();
        JDialog d = Modal.create(parent, "Change password", body, 360);
        body.put(UI.label(social ? "Set a password" : "Change password", 17, true)).gap(12);
        InputField old = new InputField(Icons.T.LOCK, "Current password", true);
        InputField n1 = new InputField(Icons.T.LOCK, "New password (min 8)", true);
        InputField n2 = new InputField(Icons.T.LOCK, "Repeat new password", true);
        if (!social) body.put(old).gap(8);
        body.put(n1).gap(8).put(n2).gap(8);
        JLabel err = UI.label(" ", 12, false, Theme.DANGER);
        body.put(err).gap(8);
        RoundButton cancel = Modal.secondary("Cancel"), save = Modal.primary("Save");
        cancel.addActionListener(e -> d.dispose());
        save.addActionListener(e -> {
            if (n1.text().length() < 8) { err.setText("New password must be at least 8 characters."); return; }
            if (!n1.text().equals(n2.text())) { err.setText("The new passwords don't match."); return; }
            if (!UserDAO.changePassword(Session.user.id, old.text(), n1.text())) { err.setText("Current password is incorrect."); return; }
            d.dispose();
            Modal.message(parent, "Password updated", "Your password has been changed.");
        });
        body.put(Modal.buttons(cancel, save));
        Modal.open(d);
    }
}
