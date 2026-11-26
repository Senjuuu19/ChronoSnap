package chronosnap.ui;

import chronosnap.model.Snap;
import chronosnap.util.ImageStore;
import chronosnap.util.TimeUtil;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

public class SnapImage extends JComponent {
    private final int w, h, arc;
    private String path;
    private BufferedImage direct, cache;
    private Snap snap;
    private String badge;
    private boolean badgeClock;
    private boolean fired;
    private Runnable onClick, onExpire, pillAction;
    private String pillText;
    private Icons.T pillIcon;
    private Rectangle pillRect;
    private final Runnable tick = this::tick;
    private static final int BLUR_STEPS = 14;
    private static final double BLUR_START = 0.25;
    private BufferedImage[] blurred;
    private BufferedImage blurredFrom;

    private int blurLevel() {
        if (snap == null) return 0;
        long left = snap.secondsLeft();
        double total = snap.durationHours * 3600.0;
        if (left <= 0 || total <= 0) return 0;
        double window = total * BLUR_START;
        if (left >= window) return 0;
        return (int) Math.round((1 - left / window) * BLUR_STEPS);
    }

    private static BufferedImage scale(BufferedImage in, int tw, int th) {
        BufferedImage t = new BufferedImage(tw, th, BufferedImage.TYPE_INT_RGB);
        Graphics2D a = t.createGraphics();
        a.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        a.drawImage(in, 0, 0, tw, th, null);
        a.dispose();
        return t;
    }

    private BufferedImage blurredCopy(BufferedImage src, int level) {
        if (blurredFrom != src || blurred == null) { blurred = new BufferedImage[BLUR_STEPS + 1]; blurredFrom = src; }
        if (blurred[level] != null) return blurred[level];
        double f = 1 + level * 1.6;
        int sw = Math.max(2, (int) (src.getWidth() / f)), sh = Math.max(2, (int) (src.getHeight() / f));
        BufferedImage small = src;
        while (small.getWidth() / 2 >= sw && small.getHeight() / 2 >= sh) small = scale(small, small.getWidth() / 2, small.getHeight() / 2);
        if (small.getWidth() != sw || small.getHeight() != sh) small = scale(small, sw, sh);
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D b = out.createGraphics();
        b.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        b.drawImage(small, 0, 0, src.getWidth(), src.getHeight(), null);
        b.dispose();
        return blurred[level] = out;
    }

    public SnapImage(String path, int w, int h, int arc) {
        this.path = path; this.w = w; this.h = h; this.arc = arc;
        Dimension d = new Dimension(w, h);
        setPreferredSize(d); setMinimumSize(d); setMaximumSize(d);
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (pillRect != null && pillRect.contains(e.getPoint()) && pillAction != null) pillAction.run();
                else if (onClick != null) onClick.run();
            }
        });
    }

    public SnapImage image(BufferedImage img) { direct = img; cache = null; repaint(); return this; }
    public SnapImage onClick(Runnable r) { onClick = r; setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return this; }
    public SnapImage onExpire(Runnable r) { onExpire = r; return this; }
    public SnapImage pill(String text, Icons.T icon, Runnable action) { pillText = text; pillIcon = icon; pillAction = action; return this; }

    public SnapImage countdown(Snap s) {
        snap = s;
        fired = s.isExpired();
        tick();
        if (isDisplayable()) Ticker.add(tick);
        return this;
    }

    private void tick() {
        if (snap == null) return;
        long left = snap.secondsLeft();
        badgeClock = left > 0;
        badge = left > 0 ? TimeUtil.left(left) : "Expired";
        if (left <= 0 && !fired) { fired = true; if (onExpire != null) onExpire.run(); }
        repaint();
    }

    @Override public void addNotify() { super.addNotify(); if (snap != null) Ticker.add(tick); }
    @Override public void removeNotify() { Ticker.remove(tick); super.removeNotify(); }

    private BufferedImage pixels() {
        if (cache != null) return cache;
        if (direct != null) cache = ImageStore.scaleCover(direct, w, h);
        else if (path != null) cache = ImageStore.cover(path, w, h);
        return cache;
    }

    private void pillBox(Graphics2D g, String text, Icons.T icon, int x, int y, boolean rightAligned, Rectangle store) {
        g.setFont(Theme.font(Font.BOLD, 11));
        FontMetrics fm = g.getFontMetrics();
        int iw = icon != null ? 18 : 0, pw = fm.stringWidth(text) + iw + 20, ph = 24;
        int px = rightAligned ? x - pw : x;
        g.setColor(new Color(10, 6, 26, 170));
        g.fillRoundRect(px, y, pw, ph, ph, ph);
        g.setColor(Color.WHITE);
        if (icon != null) Icons.paint(g, icon, px + 9, y + 5.5, 13, Color.WHITE, false);
        g.drawString(text, px + 10 + iw, y + (ph - fm.getHeight()) / 2 + fm.getAscent());
        if (store != null) store.setBounds(px, y, pw, ph);
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.quality(g);
        Shape rr = new RoundRectangle2D.Double(0, 0, w, h, arc, arc);
        g.clip(rr);
        BufferedImage img = pixels();
        if (img != null) {
            int lv = blurLevel();
            g.drawImage(lv > 0 ? blurredCopy(img, lv) : img, 0, 0, null);
        } else {
            g.setColor(new Color(40, 30, 70));
            g.fillRect(0, 0, w, h);
            Icons.paint(g, Icons.T.CAMERA, w / 2.0 - 14, h / 2.0 - 14, 28, Theme.FAINT, false);
        }
        if (badge != null) pillBox(g, badge, badgeClock ? Icons.T.CLOCK : null, w - 10, 10, true, null);
        if (pillText != null) {
            pillRect = new Rectangle();
            pillBox(g, pillText, pillIcon, 10, h - 34, false, pillRect);
        }
        g.dispose();
    }
}