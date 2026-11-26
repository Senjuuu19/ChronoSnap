package chronosnap.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicMenuItemUI;
import javax.swing.plaf.basic.BasicPopupMenuSeparatorUI;
import javax.swing.plaf.basic.BasicPopupMenuUI;

public final class PopupStyle {
    private PopupStyle() {}

    private static final Color BG = new Color(0x3D4152);
    private static final Color LINE = new Color(255, 255, 255, 40);

    public static void install() {
        UIManager.put("PopupMenuUI", PopupUI.class.getName());
        UIManager.put("MenuItemUI", ItemUI.class.getName());
        UIManager.put("PopupMenuSeparatorUI", SepUI.class.getName());
        UIManager.put("PopupMenu.background", BG);
        UIManager.put("PopupMenu.border", new CompoundBorder(new LineBorder(LINE, 1), new EmptyBorder(6, 6, 6, 6)));
        UIManager.put("PopupMenu.consumeEventOnClose", Boolean.TRUE);
        UIManager.put("MenuItem.font", Theme.font(Font.PLAIN, 13));
        UIManager.put("MenuItem.foreground", Color.WHITE);
        UIManager.put("MenuItem.background", BG);
        UIManager.put("MenuItem.selectionForeground", Color.WHITE);
        UIManager.put("MenuItem.selectionBackground", BG);
        UIManager.put("MenuItem.acceleratorForeground", Theme.MUTED);
        UIManager.put("MenuItem.acceleratorSelectionForeground", Color.WHITE);
        UIManager.put("MenuItem.border", new EmptyBorder(9, 14, 9, 22));
        UIManager.put("MenuItem.margin", new Insets(0, 0, 0, 0));
        UIManager.put("MenuItem.checkIcon", null);
        UIManager.put("MenuItem.arrowIcon", null);
        UIManager.put("MenuItem.disabledForeground", Theme.FAINT);
        UIManager.put("ToolTip.font", Theme.font(Font.PLAIN, 12));
        UIManager.put("ToolTip.background", new Color(0x511A29));
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", new CompoundBorder(new LineBorder(LINE, 1), new EmptyBorder(5, 9, 5, 9)));
    }

    public static class PopupUI extends BasicPopupMenuUI {
        public static ComponentUI createUI(JComponent c) { return new PopupUI(); }
        @Override public void paint(Graphics g, JComponent c) {
            g.setColor(BG);
            g.fillRect(0, 0, c.getWidth(), c.getHeight());
        }
    }

    public static class ItemUI extends BasicMenuItemUI {
        public static ComponentUI createUI(JComponent c) { return new ItemUI(); }
        @Override protected void paintBackground(Graphics g0, JMenuItem mi, Color bg) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(BG);
            g.fillRect(0, 0, mi.getWidth(), mi.getHeight());
            if (mi.isArmed() || mi.isSelected()) {
                g.setColor(new Color(212, 157, 133, 70));
                g.fillRoundRect(0, 1, mi.getWidth(), mi.getHeight() - 2, 12, 12);
            }
            g.dispose();
        }
        @Override public Dimension getPreferredSize(JComponent c) {
            Dimension d = super.getPreferredSize(c);
            return new Dimension(Math.max(d.width, 190), Math.max(d.height, 36));
        }
    }

    public static class SepUI extends BasicPopupMenuSeparatorUI {
        public static ComponentUI createUI(JComponent c) { return new SepUI(); }
        @Override public void paint(Graphics g, JComponent c) {
            g.setColor(BG);
            g.fillRect(0, 0, c.getWidth(), c.getHeight());
            g.setColor(LINE);
            g.drawLine(10, c.getHeight() / 2, c.getWidth() - 10, c.getHeight() / 2);
        }
        @Override public Dimension getPreferredSize(JComponent c) { return new Dimension(0, 9); }
    }
}