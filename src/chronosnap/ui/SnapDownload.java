package chronosnap.ui;

import chronosnap.model.Snap;
import chronosnap.util.ImageStore;
import chronosnap.util.Session;
import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class SnapDownload {
    private SnapDownload() {}

    public static boolean allowed(Snap s) { return s != null && Session.user != null && s.userId == Session.user.id; }

    public static void save(Component parent, Snap s) {
        if (!allowed(s)) return;
        File src = new File(ImageStore.DIR, s.imagePath == null ? "" : s.imagePath);
        if (!src.isFile()) { Modal.message(parent, "Can't download", "The photo file could not be found."); return; }
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save your photo");
        fc.setFileFilter(new FileNameExtensionFilter("JPEG image (*.jpg)", "jpg"));
        fc.setSelectedFile(new File("chronosnap_" + s.id + ".jpg"));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File out = fc.getSelectedFile();
        if (!out.getName().toLowerCase().endsWith(".jpg")) out = new File(out.getParentFile(), out.getName() + ".jpg");
        if (out.exists() && !Modal.confirm(parent, "Replace file?", out.getName() + " already exists.", "Replace")) return;
        try {
            Files.copy(src.toPath(), out.toPath(), StandardCopyOption.REPLACE_EXISTING);
            Modal.message(parent, "Saved", "Your photo was saved to " + out.getName() + ".");
        } catch (IOException ex) {
            Modal.message(parent, "Couldn't save", ex.getMessage());
        }
    }
}