package chronosnap.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public final class UserProfileDialog {
    private UserProfileDialog() {}

    public static void show(Component parent, int personId, Runnable onChange) {
        MainShell shell = (MainShell) SwingUtilities.getAncestorOfClass(MainShell.class, parent);
        List<Window> dialogs = new ArrayList<>();
        if (shell == null) {
            Window w = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
            for (; w != null; w = w.getOwner()) {
                if (w instanceof AppFrame) { shell = ((AppFrame) w).shell(); break; }
                if (w instanceof JDialog) dialogs.add(w);
            }
        }
        if (shell == null) return;
        for (Window d : dialogs) d.dispose();
        shell.showUserProfile(personId, onChange);
    }
}