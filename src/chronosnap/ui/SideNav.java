package chronosnap.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.Path2D;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.*;

public class SideNav extends JPanel {
    private static final String[] ITEMS = {"Home", "Search", "Snap", "Profile", "Settings"};
    private static final int ITEM_H = 44, PAD = 8;

    private final Consumer<String> onSelect;
    private final Map<String, Item> items = new LinkedHashMap<>();
    private String selected;

    public SideNav(Consumer<String> onSelect) {
        this.onSelect = onSelect;
        setOpaque(true);
        setBackground(Theme.DARK);
        setPreferredSize(new Dimension(Theme.SIDEBAR_W, Theme.H));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, PAD, 16, PAD));

        JLabel brand = new JLabel("ChronoSnap");
        brand.setFont(Theme.font(Font.BOLD, 15f));
        brand.setForeground(Color.WHITE);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 8, 18, 0));
        brand.setAlignmentX(LEFT_ALIGNMENT);
        add(brand);

        for (String name : ITEMS) {
            Item it = new Item(name);
            items.put(name, it);
            add(it);
            add(Box.createVerticalStrut(4));
        }
        add(Box.createVerticalGlue());
    }

    public void setSelected(String name) {
        selected = name;
        repaint();
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setPaint(new LinearGradientPaint(new Point2D.Float(0, 0), new Point2D.Float(0, getHeight()),
                Theme.STOPS, Theme.gradient()));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(Theme.alpha(Theme.DARK, 120));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(new Color(255, 255, 255, 30));
        g.fillRect(getWidth() - 1, 0, 1, getHeight());
        g.dispose();
    }

    private class Item extends JComponent {
        private final String name;
        private boolean hover;

        Item(String name) {
            this.name = name;
            setAlignmentX(LEFT_ALIGNMENT);
            Dimension d = new Dimension(Theme.SIDEBAR_W - PAD * 2, ITEM_H);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, ITEM_H));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { onSelect.accept(Item.this.name); }
            });
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.quality(g);
            boolean sel = name.equals(selected);
            if (sel) {
                g.setColor(Theme.PRIMARY);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            } else if (hover) {
                g.setColor(new Color(255, 255, 255, 28));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            }
            Color fg = sel ? Theme.DARK : Theme.MUTED;
            g.setColor(fg);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            Graphics2D ig = (Graphics2D) g.create();
            ig.translate(10, (getHeight() - 24) / 2);
            drawIcon(ig, name);
            ig.dispose();

            g.setFont(Theme.font(sel ? Font.BOLD : Font.PLAIN, 15f));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(name, 42, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }

    private static void drawIcon(Graphics2D g, String name) {
        switch (name) {
            case "Home": {
                Path2D p = new Path2D.Double();
                p.moveTo(3, 11); p.lineTo(12, 3); p.lineTo(21, 11);
                g.draw(p);
                Path2D b = new Path2D.Double();
                b.moveTo(5, 10); b.lineTo(5, 21); b.lineTo(19, 21); b.lineTo(19, 10);
                g.draw(b);
                break;
            }
            case "Search":
                g.draw(new Ellipse2D.Double(3, 3, 13, 13));
                g.drawLine(14, 14, 21, 21);
                break;
            case "Snap":
                g.draw(new Ellipse2D.Double(2, 2, 20, 20));
                g.drawLine(12, 7, 12, 17);
                g.drawLine(7, 12, 17, 12);
                break;
            case "Profile":
                g.draw(new Ellipse2D.Double(8, 3, 8, 8));
                g.draw(new Arc2D.Double(4, 13, 16, 16, 0, 180, Arc2D.OPEN));
                break;
            case "Settings":
                g.draw(new Ellipse2D.Double(8, 8, 8, 8));
                g.draw(new Ellipse2D.Double(5, 5, 14, 14));
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    g.drawLine((int) Math.round(12 + 7 * Math.cos(a)), (int) Math.round(12 + 7 * Math.sin(a)),
                               (int) Math.round(12 + 10.5 * Math.cos(a)), (int) Math.round(12 + 10.5 * Math.sin(a)));
                }
                break;
            default:
                break;
        }
    }
}