package chronosnap.ui;

import chronosnap.util.Session;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

public class MainShell extends JPanel {
    private final CardLayout cards = new CardLayout();
    private final JPanel stack = new JPanel(cards);
    private final SideNav nav = new SideNav(this::go);
    private final Map<String, JComponent> screens = new LinkedHashMap<>();
    private final HomeScreen home = new HomeScreen();
    private final ProfileScreen profile;
    private final UserProfilePage userPage = new UserProfilePage();
    private String current = "Home";

    public MainShell(AppFrame app) {
        super(new BorderLayout());
        profile = new ProfileScreen(app);
        screens.put("Home", home);
        screens.put("Search", new SearchScreen());
        screens.put("Snap", new CreateSnapScreen(app));
        screens.put("Profile", profile);
        screens.put("Settings", new SettingsScreen(app));
        for (Map.Entry<String, JComponent> e : screens.entrySet()) stack.add(e.getValue(), e.getKey());
        stack.add(userPage, "UserProfile");
        stack.add(new LogoutScreen(app), "Logout");

        add(nav, BorderLayout.WEST);
        add(stack, BorderLayout.CENTER);
    }

    public JComponent content() { return stack; }

    public HomeScreen home() { return home; }
    public ProfileScreen profile() { return profile; }

    public void showUserProfile(int personId, Runnable onChange) {
        if (personId == Session.user.id) { go("Profile"); return; }
        userPage.load(personId, onChange);
        current = "UserProfile";
        cards.show(stack, "UserProfile");
    }

    public void showLogout() { cards.show(stack, "Logout"); }
    public void hideLogout() { cards.show(stack, current); }

    public void go(String name) {
        current = name;
        cards.show(stack, name);
        nav.setSelected(name);
        JComponent s = screens.get(name);
        if (s instanceof Refreshable) ((Refreshable) s).refresh();
    }

    public void refreshAll() {
        for (JComponent s : screens.values()) if (s instanceof Refreshable) ((Refreshable) s).refresh();
    }
}