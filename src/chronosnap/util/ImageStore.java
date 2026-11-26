package chronosnap.util;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;

public final class ImageStore {
    public static final File DIR = new File("chronosnap_uploads");
    private static final int MAX = 1000;
    private static final Map<String, BufferedImage> CACHE = new LinkedHashMap<String, BufferedImage>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, BufferedImage> e) { return size() > 80; }
    };
    private ImageStore() {}

    public static BufferedImage read(File f) throws IOException {
        BufferedImage img = ImageIO.read(f);
        if (img == null) throw new IOException("That file is not a supported image.");
        return img;
    }

    public static String save(BufferedImage src) throws IOException {
        DIR.mkdirs();
        double k = Math.min(1.0, (double) MAX / Math.max(src.getWidth(), src.getHeight()));
        int w = Math.max(1, (int) (src.getWidth() * k)), h = Math.max(1, (int) (src.getHeight() * k));
        BufferedImage rgb = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgb.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(src, 0, 0, w, h, Color.BLACK, null);
        g.dispose();
        String name = UUID.randomUUID().toString().replace("-", "") + ".jpg";
        ImageIO.write(rgb, "jpg", new File(DIR, name));
        return name;
    }

    public static BufferedImage load(String name) {
        if (name == null) return null;
        synchronized (CACHE) {
            BufferedImage c = CACHE.get("full|" + name);
            if (c != null) return c;
            try {
                BufferedImage img = ImageIO.read(new File(DIR, name));
                if (img != null) CACHE.put("full|" + name, img);
                return img;
            } catch (IOException e) {
                return null;
            }
        }
    }

    public static BufferedImage cover(String name, int w, int h) {
        String key = name + "|" + w + "x" + h;
        synchronized (CACHE) {
            BufferedImage c = CACHE.get(key);
            if (c != null) return c;
        }
        BufferedImage src = load(name);
        if (src == null) return null;
        BufferedImage out = scaleCover(src, w, h);
        synchronized (CACHE) { CACHE.put(key, out); }
        return out;
    }

    public static BufferedImage scaleCover(BufferedImage src, int w, int h) {
        double s = Math.max((double) w / src.getWidth(), (double) h / src.getHeight());
        int sw = (int) Math.ceil(src.getWidth() * s), sh = (int) Math.ceil(src.getHeight() * s);
        BufferedImage cur = src;
        int cw = src.getWidth(), ch = src.getHeight();
        while (cw / 2 >= sw && ch / 2 >= sh) {          // step-down for smoother thumbnails
            cw /= 2; ch /= 2;
            BufferedImage t = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = t.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(cur, 0, 0, cw, ch, null);
            g.dispose();
            cur = t;
        }
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(cur, (w - sw) / 2, (h - sh) / 2, sw, sh, null);
        g.dispose();
        return out;
    }

    public static void delete(String name) {
        if (name == null) return;
        synchronized (CACHE) { CACHE.entrySet().removeIf(e -> e.getKey().contains(name)); }
        new File(DIR, name).delete();
    }
}
