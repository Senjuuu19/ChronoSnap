package chronosnap.ui;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import com.github.sarxos.webcam.WebcamResolution;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import javax.swing.*;

public final class CameraDialog {
    private CameraDialog() {}

    public static BufferedImage capture(Component parent) {
    Webcam found;
    try { found = Webcam.getDefault(); } catch (Throwable t) { found = null; }
    if (found == null) {
        Modal.message(parent, "No camera found",
                "Connect a camera and make sure no other app is using it, then try again.");
        return null;
    }
    final Webcam cam = found;
    if (cam.isOpen()) cam.close();
    cam.setViewSize(WebcamResolution.VGA.getSize());

    WebcamPanel view = new WebcamPanel(cam, false);
    view.setFitArea(true);
    view.setMirrored(true);
    view.setPreferredSize(new Dimension(480, 360));

    final BufferedImage[] result = {null};
    Window owner = SwingUtilities.getWindowAncestor(parent);
    JDialog d = new JDialog(owner, "Take a photo", Dialog.ModalityType.APPLICATION_MODAL);
    d.setUndecorated(true);
    d.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    d.getRootPane().registerKeyboardAction(e -> d.dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    d.getContentPane().setBackground(Theme.DARK);

    RoundButton snap = new RoundButton("Capture", Theme.PRIMARY, Icons.icon(Icons.T.CAMERA, 18, Color.WHITE));
    RoundButton cancel = new RoundButton("Cancel", Theme.NAV);
    snap.addActionListener(e -> {
        BufferedImage img = cam.isOpen() ? cam.getImage() : null;
        if (img == null) return;
        result[0] = img;
        d.dispose();
    });
    cancel.addActionListener(e -> d.dispose());

    JPanel buttons = UI.clear(new FlowLayout(FlowLayout.CENTER, 10, 10));
    buttons.add(cancel);
    buttons.add(snap);
    d.add(view, BorderLayout.CENTER);
    d.add(buttons, BorderLayout.SOUTH);
    d.pack();
    d.setResizable(false);
    d.setLocationRelativeTo(owner);

    try {
        view.start();
        d.setVisible(true);
    } finally {
        view.stop();
        cam.close();
    }
    return result[0];
    }
}