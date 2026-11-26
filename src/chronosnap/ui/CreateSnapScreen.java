package chronosnap.ui;

import chronosnap.dao.SnapDAO;
import chronosnap.util.ImageStore;
import chronosnap.util.Session;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class CreateSnapScreen extends GradientPanel implements Refreshable {
    private static final int[] HOURS = {6, 12, 18, 24};
    private final AppFrame app;
    private BufferedImage photo;
    private int hours = 24;
    private String audience = "FRIENDS";

    private final Chip stepCapture = new Chip("Capture", Icons.T.CAMERA);
    private final Chip stepSettings = new Chip("Settings", Icons.T.CHECK);
    private final Chip stepPreview = new Chip("Preview", Icons.T.EYE);
    private final JPanel previewHolder = UI.clear(new BorderLayout());
    private final InputField caption = new InputField(Icons.T.COMMENT, "Add a caption...", false);
    private final Chip[] durChips = new Chip[HOURS.length];
    private final Chip everyone = new Chip("Everyone", Icons.T.GLOBE);
    private final Chip friends = new Chip("Friends", Icons.T.CHECK_CIRCLE);
    private final JLabel foot = UI.footnote(" ");

    public CreateSnapScreen(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());

        VBox top = new VBox();
        top.put(UI.header("Create Snap", null)).gap(2);
        JPanel steps = UI.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        steps.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        for (Chip c : new Chip[]{stepCapture, stepSettings, stepPreview}) {
            c.setRolloverEnabled(false);
            c.setFocusable(false);
            c.setCursor(Cursor.getDefaultCursor());
            steps.add(c);
            steps.add(Box.createHorizontalStrut(8));
        }
        top.put(steps);
        top.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        add(top, BorderLayout.NORTH);

        VBox body = new VBox();
        body.setBorder(BorderFactory.createEmptyBorder(4, 16, 16, 16));
        UI.fixed(previewHolder, 358, 220);
        body.put(previewHolder).gap(10);
        body.put(caption).gap(10);

        RoundPanel card = new RoundPanel(Theme.PANEL, 22, new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        VBox c = new VBox();
        JPanel r1 = UI.clear(new BorderLayout());
        r1.add(UI.label("Visibility duration", 14, true), BorderLayout.WEST);
        r1.add(UI.muted("24 hours max", 11), BorderLayout.EAST);
        c.put(r1).gap(8);
        JPanel durRow = UI.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        for (int i = 0; i < HOURS.length; i++) {
            final int h = HOURS[i];
            durChips[i] = new Chip(h + "h");
            durChips[i].addActionListener(e -> { hours = h; paintOptions(); });
            durRow.add(durChips[i]);
            durRow.add(Box.createHorizontalStrut(8));
        }
        c.put(durRow).gap(14);
        JPanel r2 = UI.clear(new BorderLayout());
        r2.add(UI.label("Audience", 14, true), BorderLayout.WEST);
        r2.add(UI.muted("Who can see this photo", 11), BorderLayout.EAST);
        c.put(r2).gap(8);
        JPanel audRow = UI.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        everyone.addActionListener(e -> { audience = "EVERYONE"; paintOptions(); });
        friends.addActionListener(e -> { audience = "FRIENDS"; paintOptions(); });
        audRow.add(everyone);
        audRow.add(Box.createHorizontalStrut(8));
        audRow.add(friends);
        c.put(audRow);
        card.add(c);
        body.put(card).gap(12);

        RoundButton post = new RoundButton("Post Snap", Theme.PRIMARY, Icons.icon(Icons.T.SEND, 18, Color.WHITE));
        post.setFont(Theme.font(Font.BOLD, 15));
        post.addActionListener(e -> post());
        body.put(UI.fixed(post, 358, 50)).gap(10);
        body.put(foot);
        add(UI.scroll(body), BorderLayout.CENTER);
        reset();
    }

    private void reset() {
        photo = null;
        caption.clear();
        if (Session.user != null) {
            hours = Math.min(24, Math.max(1, Session.user.defaultHours));
            audience = Session.user.defaultAudience;
        }
        paintOptions();
        showPreview();
    }

    @Override public void refresh() {
        if (photo == null) {
            if (Session.user != null) {
                hours = Math.min(24, Math.max(1, Session.user.defaultHours));
                audience = Session.user.defaultAudience;
            }
            paintOptions();
        }
    }

    private void paintOptions() {
        for (int i = 0; i < HOURS.length; i++) durChips[i].setActive(HOURS[i] == hours);
        everyone.setActive("EVERYONE".equals(audience));
        friends.setActive("FRIENDS".equals(audience));
        foot.setText("<html><div style='width:280px;text-align:center'>Visible to " + ("EVERYONE".equals(audience) ? "Everyone" : "Friends") + " for " + hours + "h. After expiry, it's saved in your private Memory Vault.</div></html>");
        boolean has = photo != null;
        stepCapture.setActive(!has);
        stepCapture.setIcon(Icons.icon(has ? Icons.T.CHECK : Icons.T.CAMERA, 14, Color.WHITE));
        stepSettings.setActive(false);
        stepPreview.setActive(has);
    }

    private void showPreview() {
        previewHolder.removeAll();
        if (photo == null) {
            RoundPanel empty = new RoundPanel(new Color(20, 12, 44, 150), 22, new GridBagLayout());
            VBox v = new VBox();
            v.put(new JLabel(Icons.icon(Icons.T.CAMERA, 40, Theme.MUTED)), Component.CENTER_ALIGNMENT).gap(8);
            v.put(UI.label("Add your moment", 16, true), Component.CENTER_ALIGNMENT).gap(4);
            v.put(UI.muted("Choose a photo from your computer", 12), Component.CENTER_ALIGNMENT).gap(12);
            RoundButton pick = new RoundButton("Choose photo", Theme.DARK, Icons.icon(Icons.T.PLUS_CIRCLE, 16, Color.WHITE));
            pick.addActionListener(e -> pick());
            RoundButton cam = new RoundButton("Camera", Theme.PRIMARY, Icons.icon(Icons.T.CAMERA, 16, Color.WHITE));
            cam.addActionListener(e -> takePhoto());
            JPanel btnRow = UI.clear(new FlowLayout(FlowLayout.CENTER, 8, 0));
            btnRow.add(cam);
            btnRow.add(pick);
            v.put(btnRow, Component.CENTER_ALIGNMENT);
            empty.add(v);
            previewHolder.add(empty);
        } else {
            previewHolder.add(new SnapImage(null, 358, 220, 22).image(photo).pill("Retake", Icons.T.CAMERA, this::takePhoto));
        }
        paintOptions();
        previewHolder.revalidate();
        previewHolder.repaint();
    }

    private void pick() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Choose a photo");
        fc.setFileFilter(new FileNameExtensionFilter("Images (jpg, png, gif, bmp)", "jpg", "jpeg", "png", "gif", "bmp"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        try {
            photo = ImageStore.read(f);
            showPreview();
        } catch (IOException ex) {
            Modal.message(this, "Can't open that photo", ex.getMessage());
        }
    }
    
    private void takePhoto() {
    BufferedImage img = CameraDialog.capture(this);
    if (img != null) { photo = img; showPreview(); }
}

    private void post() {
        if (photo == null) { Modal.message(this, "Choose a photo", "Pick a photo first, then press Post Snap."); return; }
        String cap = caption.text().trim();
        if (cap.length() > 200) cap = cap.substring(0, 200);
        try {
            String file = ImageStore.save(photo);
            SnapDAO.create(Session.user.id, file, cap, audience, hours);
        } catch (IOException ex) {
            Modal.message(this, "Couldn't save the photo", ex.getMessage());
            return;
        }
        reset();
        app.goTo("Home");
    }
}
