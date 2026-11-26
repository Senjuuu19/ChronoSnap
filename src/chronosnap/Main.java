package chronosnap;

import chronosnap.db.Database;
import chronosnap.ui.AppFrame;
import chronosnap.ui.Theme;
import chronosnap.ui.Modal;
import java.awt.Color;
import java.awt.Font;
import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

public final class Main {
    private static boolean reporting;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            theme();
            Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
                e.printStackTrace();
                if (reporting) return;
                reporting = true;
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(null, "Something went wrong:\n" + e.getMessage(), "ChronoSnap", JOptionPane.ERROR_MESSAGE);
                    reporting = false;
                });
            });

            String problem = Database.check();
            if (problem != null) {
                JOptionPane.showMessageDialog(null,
                        "ChronoSnap could not reach its MySQL database.\n\n" + problem + "\n\n"
                      + "1. Open MySQL Workbench and run database/chronosnap_schema.sql\n"
                      + "2. Check host / user / password in chronosnap.properties\n"
                      + "3. Make sure the MySQL Connector/J .jar is added to the project libraries.",
                        "ChronoSnap - database error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new AppFrame().setVisible(true);
        });
    }

    private static void theme() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) { }
        Color dark = Theme.DARK, sel = Theme.PRIMARY;
        Font f = Theme.font(Font.PLAIN, 13);
        for (String k : new String[]{"PopupMenu", "MenuItem", "OptionPane", "Panel"}) {
            if (k.equals("Panel")) continue;
            UIManager.put(k + ".background", new ColorUIResource(dark));
            UIManager.put(k + ".foreground", new ColorUIResource(Color.WHITE));
        }
        UIManager.put("MenuItem.selectionBackground", new ColorUIResource(sel));
        UIManager.put("MenuItem.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("MenuItem.acceleratorForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("MenuItem.font", new FontUIResource(f));
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(new Color(255, 255, 255, 40)));
        UIManager.put("Separator.foreground", new ColorUIResource(new Color(255, 255, 255, 50)));
        UIManager.put("ToolTip.background", new ColorUIResource(dark));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("Panel.background", new ColorUIResource(dark));
    }

    private Main() {}
}
