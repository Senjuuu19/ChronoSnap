package chronosnap.ui;

import chronosnap.dao.SnapDAO;
import chronosnap.dao.UserDAO;
import chronosnap.model.User;
import chronosnap.util.Session;
import java.awt.*;
import javax.swing.*;

public class AppFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final AuthScreen auth;
    private MainShell shell;
    private final Timer reminderTimer;

    public AppFrame() {
        super("ChronoSnap");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        auth = new AuthScreen(this);
        root.add(auth, "auth");
        root.setPreferredSize(new Dimension(Theme.W, Theme.H));
        setContentPane(root);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        reminderTimer = new Timer(60_000, e -> checkReminders());
        showAuth();
    }

    public void showAuth() {
        reminderTimer.stop();
        Session.user = null;
        if (shell != null) { root.remove(shell); shell = null; }
        resizeContent(Theme.W);
        auth.reset();
        cards.show(root, "auth");
    }

    public void loginSucceeded(User u) {
        Session.user = u;
        if (shell != null) root.remove(shell);
        shell = new MainShell(this);
        root.add(shell, "main");
        resizeContent(Theme.W + Theme.SIDEBAR_W);
        cards.show(root, "main");
        checkReminders();
        shell.go("Home");
        reminderTimer.start();
    }

    private void resizeContent(int w) {
        if (root.getPreferredSize().width == w) return;
        root.setPreferredSize(new Dimension(w, Theme.H));
        pack();
        setLocationRelativeTo(null);
    }

    public void goTo(String name) {
        if (shell == null) return;
        cards.show(root, "main");
        shell.go(name);
    }

    public MainShell shell() { return shell; }

    public void openVault() {
        goTo("Profile");
        shell.profile().showVault();
    }

    public void showLogoutConfirm() { if (shell != null) shell.showLogout(); }
    public void cancelLogout() { if (shell != null) shell.hideLogout(); }

    public void refreshAll() {
        Session.user = UserDAO.byId(Session.user.id);
        if (shell != null) shell.refreshAll();
    }

    private void checkReminders() {
        if (Session.user == null || shell == null) return;
        SnapDAO.checkReminders(Session.user.id);
        shell.home().refreshBadge();
    }
}