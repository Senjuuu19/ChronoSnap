package chronosnap.ui;

import chronosnap.dao.AvatarDAO;
import chronosnap.util.ImageStore;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

public class Avatar extends JComponent {
    private static final Color[] PALETTE = {
        new Color(0x7E6BE0), new Color(0x9B5DE5), new Color(0x8F5BC9), new Color(0x6F63D9), new Color(0xA659B8) };
    private final String initials;
    private final int size;
    private final int seed;
    private BufferedImage fixed;
    private boolean forceInitials;          
    private final Color color;
    private boolean ring;

    public Avatar(String displayName, int seed, int size) {
        this.size = size;
        this.seed = seed;
        String[] p = displayName.trim().split("\\s+");
        initials = (p[0].substring(0, 1) + (p.length > 1 ? p[p.length - 1].substring(0, 1) : "")).toUpperCase();
        color = PALETTE[Math.abs(seed) % PALETTE.length];
        Dimension d = new Dimension(size, size);
        setPreferredSize(d); setMinimumSize(d); setMaximumSize(d);
    }
    public Avatar ring(boolean r) { ring = r; return this; }

    public Avatar preview(BufferedImage img) {
        fixed = img == null ? null : ImageStore.scaleCover(img, size * 2, size * 2);
        forceInitials = false;
        repaint();
        return this;
    }
    
    public Avatar noPicture() { fixed = null; forceInitials = true; repaint(); return this; }

    private BufferedImage picture() {
        if (fixed != null) return fixed;
        if (forceInitials) return null;
        String f = AvatarDAO.fileOf(seed);
        return f == null ? null : ImageStore.cover(f, size * 2, size * 2);
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.quality(g);
        BufferedImage pic = picture();
        if (pic != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setPaint(new TexturePaint(pic, new Rectangle2D.Float(0, 0, size, size)));
            g.fill(new Ellipse2D.Float(0, 0, size - 1, size - 1));
        } else {
            g.setColor(color);
            g.fillOval(0, 0, size - 1, size - 1);
        }
        g.setColor(new Color(255, 255, 255, ring ? 170 : 70));
        g.setStroke(new BasicStroke(ring ? 3f : 1.5f));
        g.drawOval(ring ? 2 : 1, ring ? 2 : 1, size - (ring ? 5 : 3), size - (ring ? 5 : 3));
        if (pic == null) {
            g.setColor(Color.WHITE);
            g.setFont(Theme.font(Font.BOLD, size * 0.36f));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(initials, (size - fm.stringWidth(initials)) / 2f, (size - fm.getHeight()) / 2f + fm.getAscent());
        }
        g.dispose();
    }
}