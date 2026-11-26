package chronosnap.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.*;

public final class ReactionPicker {
    private ReactionPicker() {}

    public static final String[] QUICK = {
        "❤️", "😂", "😮", "😢", "👍"
    };

    private static final String[] MORE = {
        "😍", "🥰", "😘", "😎", "🤩", "😭",
        "😡", "🤔", "🙌", "👏", "🔥", "🎉",
        "💯", "🙏", "💔", "😴", "🤣", "😅",
        "😇", "🥳", "😱", "🤗", "👀", "✨"
    };

    public static Font emojiFont(float size) {
        return new Font("Segoe UI Emoji", Font.PLAIN, 12).deriveFont(size);
    }

    public static void attach(JComponent anchor, Consumer<String> onPick) {
        JPopupMenu pm = new JPopupMenu();
        pm.setBorder(BorderFactory.createLineBorder(Theme.alpha(Color.WHITE, 50), 1));
        pm.setBackground(Theme.DARK);

        Timer show = new Timer(350, e -> {
            if (anchor.isShowing()) pm.show(anchor, 0, -pm.getPreferredSize().height - 4);
        });
        show.setRepeats(false);
        Timer hide = new Timer(350, e -> pm.setVisible(false));
        hide.setRepeats(false);

        MouseAdapter hover = new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hide.stop(); }
            @Override public void mouseExited(MouseEvent e) { hide.restart(); }
        };
        anchor.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hide.stop(); show.restart(); }
            @Override public void mouseExited(MouseEvent e) { show.stop(); hide.restart(); }
            @Override public void mousePressed(MouseEvent e) { show.stop(); }
        });

        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 4));
        row.setOpaque(false);
        row.addMouseListener(hover);
        for (String em : QUICK) {
            row.add(emojiButton(em, 24, () -> { pm.setVisible(false); onPick.accept(em); }, hover));
        }
        JButton more = UI.iconButton(Icons.T.PLUS_CIRCLE, 26, Theme.MUTED);
        more.setToolTipText("More emojis");
        more.addMouseListener(hover);
        more.addActionListener(e -> { pm.setVisible(false); chooseCustom(anchor, onPick); });
        row.add(more);
        pm.add(row);
    }

    private static JButton emojiButton(String em, int size, Runnable click, MouseAdapter hover) {
        JButton b = new JButton(em) {
            @Override protected void paintComponent(Graphics g0) {
                if (getModel().isRollover()) {
                    Graphics2D g = (Graphics2D) g0.create();
                    Theme.quality(g);
                    g.setColor(Theme.alpha(Color.WHITE, 40));
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                    g.dispose();
                }
                super.paintComponent(g0);
            }
        };
        b.setFont(emojiFont(size));
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> click.run());
        if (hover != null) b.addMouseListener(hover);
        return b;
    }

    static boolean valid(String t) {
        int n = t.codePointCount(0, t.length());
        if (n == 0 || n > 10) return false;
        if (Character.getType(t.codePointAt(0)) != Character.OTHER_SYMBOL) return false;
        return t.codePoints().allMatch(cp -> {
            int ty = Character.getType(cp);
            return ty == Character.OTHER_SYMBOL || ty == Character.MODIFIER_SYMBOL || ty == Character.FORMAT
                    || ty == Character.NON_SPACING_MARK || ty == Character.ENCLOSING_MARK;
        });
    }

    private static void chooseCustom(Component parent, Consumer<String> onPick) {
        VBox body = new VBox();
        JDialog d = Modal.create(parent, "Choose an emoji", body, 360);
        body.put(UI.label("Choose an emoji", 17, true)).gap(10);

        JPanel grid = UI.clear(new GridLayout(0, 6, 4, 4));
        for (String em : MORE) grid.add(emojiButton(em, 22, () -> { d.dispose(); onPick.accept(em); }, null));
        body.put(grid).gap(12);

        body.put(UI.muted("Or type / paste your own emoji (Windows: press Win + .)", 12)).gap(6);
        InputField in = new InputField(Icons.T.PLUS_CIRCLE, "Your emoji", false);
        in.field.setFont(emojiFont(16));
        body.put(in).gap(6);
        JLabel err = UI.label(" ", 12, false, Theme.DANGER);
        body.put(err).gap(8);

        RoundButton cancel = Modal.secondary("Cancel"), use = Modal.primary("Use emoji");
        Runnable go = () -> {
            String t = in.text().trim();
            if (!valid(t)) { err.setText("Enter one emoji."); return; }
            d.dispose();
            onPick.accept(t);
        };
        cancel.addActionListener(e -> d.dispose());
        use.addActionListener(e -> go.run());
        in.onEnter(go);
        body.put(Modal.buttons(cancel, use));
        Modal.open(d);
    }
}
