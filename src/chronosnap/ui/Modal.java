package chronosnap.ui;

import java.awt.*;
import java.awt.event.KeyEvent;
import javax.swing.*;

public final class Modal {
    private Modal() {}

    public static JDialog create(Component parent, String title, JComponent body, int width) {
        Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);
        JPanel root = new JPanel(new BorderLayout()) {
            @Override public Dimension getPreferredSize() {
                Dimension s = super.getPreferredSize();
                return new Dimension(width, s.height);
            }
        };
        root.setBackground(Theme.DARK);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.alpha(Color.WHITE, 40), 1),
                BorderFactory.createEmptyBorder(17, 17, 17, 17)));
        root.add(body, BorderLayout.CENTER);
        d.setContentPane(root);
        d.setResizable(false);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        return d;
    }

    public static void open(JDialog d) {
        d.pack();
        d.setLocationRelativeTo(d.getOwner());
        d.setVisible(true);
    }

    public static JPanel buttons(JComponent... btns) {
        JPanel p = UI.clear(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        for (JComponent b : btns) p.add(b);
        return p;
    }

    public static RoundButton secondary(String text) {
        RoundButton b = new RoundButton(text, new Color(255, 255, 255, 28));
        b.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        return b;
    }
    public static RoundButton primary(String text) {
        RoundButton b = new RoundButton(text, Theme.PRIMARY);
        b.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        return b;
    }

    public static void message(Component parent, String title, String text) {
        VBox b = new VBox();
        JDialog d = create(parent, title, b, 340);
        b.put(UI.label(title, 16, true)).gap(8);
        b.put(UI.wrapped(text, 13, false, Theme.MUTED, 300)).gap(16);
        RoundButton ok = primary("OK");
        ok.addActionListener(e -> d.dispose());
        b.put(buttons(ok), Component.LEFT_ALIGNMENT);
        d.getRootPane().setDefaultButton(ok);
        open(d);
    }

    public static boolean confirm(Component parent, String title, String text, String yes) {
        boolean[] result = {false};
        VBox b = new VBox();
        JDialog d = create(parent, title, b, 340);
        b.put(UI.label(title, 16, true)).gap(8);
        b.put(UI.wrapped(text, 13, false, Theme.MUTED, 300)).gap(16);
        RoundButton no = secondary("Cancel"), ok = primary(yes);
        no.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> { result[0] = true; d.dispose(); });
        b.put(buttons(no, ok), Component.LEFT_ALIGNMENT);
        open(d);
        return result[0];
    }
}
