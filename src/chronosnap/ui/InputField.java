package chronosnap.ui;

import java.awt.*;
import javax.swing.*;

public class InputField extends RoundPanel {
    public final JTextField field;
    private boolean showing;

    private static void drawHint(JTextField c, Graphics g, String hint, boolean empty) {
        if (!empty || hint == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Theme.FAINT);
        g2.setFont(c.getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(hint, c.getInsets().left, (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }

    private static final class HintField extends JTextField {
        private final String hint;
        HintField(String hint) { this.hint = hint; }
        @Override protected void paintComponent(Graphics g) { super.paintComponent(g); drawHint(this, g, hint, getText().isEmpty()); }
    }

    private static final class HintPassword extends JPasswordField {
        private final String hint;
        HintPassword(String hint) { this.hint = hint; }
        @Override protected void paintComponent(Graphics g) { super.paintComponent(g); drawHint(this, g, hint, getPassword().length == 0); }
    }

    public InputField(Icons.T icon, String hint, boolean password) {
        super(Theme.DARK, 18);
        setLayout(new BorderLayout(10, 0));
        setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 10));
        add(new JLabel(Icons.icon(icon, 18, Theme.MUTED)), BorderLayout.WEST);

        field = password ? new HintPassword(hint) : new HintField(hint);
        field.setOpaque(false);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(null);
        field.setFont(Theme.font(Font.PLAIN, 14));
        add(field, BorderLayout.CENTER);

        if (password) {
            JPasswordField pf = (JPasswordField) field;
            pf.setEchoChar('\u2022');
            JButton eye = new JButton(Icons.icon(Icons.T.EYE_OFF, 18, Theme.MUTED));
            eye.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            eye.setContentAreaFilled(false);
            eye.setFocusPainted(false);
            eye.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            eye.addActionListener(e -> {
                showing = !showing;
                pf.setEchoChar(showing ? (char) 0 : '\u2022');
                eye.setIcon(Icons.icon(showing ? Icons.T.EYE : Icons.T.EYE_OFF, 18, Theme.MUTED));
            });
            add(eye, BorderLayout.EAST);
        }
        setPreferredSize(new Dimension(100, 48));
    }

    public String text() {
        return field instanceof JPasswordField ? new String(((JPasswordField) field).getPassword()) : field.getText();
    }
    public void clear() { field.setText(""); }
    public void onEnter(Runnable r) { field.addActionListener(e -> r.run()); }

    public void addTrailing(JComponent c) { add(c, BorderLayout.EAST); }
}
