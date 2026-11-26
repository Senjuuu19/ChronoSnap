package chronosnap.ui;

import chronosnap.dao.AvatarDAO;
import chronosnap.dao.UserDAO;
import chronosnap.util.ImageStore;
import chronosnap.util.Session;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class EditProfileDialog {
    private EditProfileDialog() {}

    private static JComponent left(JComponent c) {
        JPanel p = UI.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.add(c);
        return UI.fixed(p, 358, 18);
    }

    public static boolean show(Component parent) {
        boolean[] saved = {false};
        Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(owner, "Edit profile", Dialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        GradientPanel root = new GradientPanel();
        root.setLayout(new BorderLayout());
        d.setContentPane(root);

        InputField name = new InputField(Icons.T.USER, "Display name", false);
        InputField user = new InputField(Icons.T.USER_PLUS, "username", false);
        InputField bio = new InputField(Icons.T.COMMENT, "Short bio", false);
        name.field.setText(Session.user.displayName);
        user.field.setText(Session.user.username);
        bio.field.setText(Session.user.bio);
        JLabel err = UI.label(" ", 12, false, Theme.DANGER);
        JLabel counter = UI.muted("0/100", 12);

        BufferedImage[] pending = {null};
        boolean[] removing = {false};
        Avatar av = new Avatar(Session.user.displayName, Session.user.id, 96).ring(true);
        Consumer<BufferedImage> setPhoto = img -> {
            pending[0] = ImageStore.scaleCover(img, 512, 512);
            removing[0] = false;
            av.preview(pending[0]);
        };
        Runnable photoMenu = () -> {
            JPopupMenu m = new JPopupMenu();
            JMenuItem choose = new JMenuItem("Choose photo...");
            choose.addActionListener(e -> {
                JFileChooser fc = new JFileChooser();
                fc.setDialogTitle("Choose a profile photo");
                fc.setFileFilter(new FileNameExtensionFilter("Images (jpg, png, gif, bmp)", "jpg", "jpeg", "png", "gif", "bmp"));
                if (fc.showOpenDialog(av) != JFileChooser.APPROVE_OPTION) return;
                try {
                    setPhoto.accept(ImageStore.read(fc.getSelectedFile()));
                } catch (IOException ex) {
                    Modal.message(d, "Can't open that photo", ex.getMessage());
                }
            });
            JMenuItem take = new JMenuItem("Take photo...");
            take.addActionListener(e -> {
                BufferedImage img = CameraDialog.capture(av);
                if (img != null) setPhoto.accept(img);
            });
            m.add(choose);
            m.add(take);
            boolean has = pending[0] != null || (!removing[0] && AvatarDAO.fileOf(Session.user.id) != null);
            if (has) {
                JMenuItem rm = new JMenuItem("Remove photo");
                rm.addActionListener(e -> { pending[0] = null; removing[0] = true; av.noPicture(); });
                m.addSeparator();
                m.add(rm);
            }
            m.show(av, 0, av.getHeight());
        };
        UI.clickable(av, photoMenu);

        Runnable doSave = () -> {
            String n = name.text().trim(), u = user.text().trim().toLowerCase(), b = bio.text().trim();
            if (n.length() < 2) { err.setText("Enter a display name."); return; }
            if (!u.matches("[a-z0-9_.]{3,20}")) { err.setText("Username: 3-20 letters, numbers, _ or ."); return; }
            if (b.length() > 100) { err.setText("Bio is limited to 100 characters."); return; }
            if (UserDAO.usernameTaken(u, Session.user.id)) { err.setText("That username is taken."); return; }
            try {
                if (pending[0] != null) AvatarDAO.set(Session.user.id, ImageStore.save(pending[0]));
                else if (removing[0]) AvatarDAO.set(Session.user.id, null);
            } catch (IOException | RuntimeException ex) {
                err.setText("Couldn't save the photo: " + ex.getMessage());
                return;
            }
            UserDAO.updateProfile(Session.user.id, n, u, b);
            Session.user = UserDAO.byId(Session.user.id);
            saved[0] = true;
            d.dispose();
        };

        JPanel bar = UI.clear(new BorderLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        JLabel title = UI.label("Edit profile", 17, true);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        bar.add(UI.link("Cancel", 14, Theme.MUTED, d::dispose), BorderLayout.WEST);
        bar.add(title, BorderLayout.CENTER);
        bar.add(UI.link("Save", 14, Theme.PRIMARY, doSave), BorderLayout.EAST);
        root.add(bar, BorderLayout.NORTH);

        VBox body = new VBox();
        body.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        float C = Component.CENTER_ALIGNMENT;
        body.put(av, C).gap(8);
        body.put(UI.link("Change photo", 13, Theme.PRIMARY, photoMenu), C).gap(4);
        body.put(UI.muted("@" + Session.user.username, 13), C).gap(18);

        body.put(left(UI.muted("Display name", 12)), C).gap(4).put(UI.fixed(name, 358, 48), C).gap(14);
        body.put(left(UI.muted("Username", 12)), C).gap(4).put(UI.fixed(user, 358, 48), C).gap(14);
        JPanel bioHead = UI.clear(new BorderLayout());
        bioHead.add(UI.muted("Bio", 12), BorderLayout.WEST);
        bioHead.add(counter, BorderLayout.EAST);
        body.put(UI.fixed(bioHead, 358, 18), C).gap(4).put(UI.fixed(bio, 358, 48), C).gap(10);
        body.put(left(err), C);
        root.add(body, BorderLayout.CENTER);

        bio.field.getDocument().addDocumentListener(new DocumentListener() {
            private void upd() { counter.setText(bio.field.getText().length() + "/100"); }
            @Override public void insertUpdate(DocumentEvent e) { upd(); }
            @Override public void removeUpdate(DocumentEvent e) { upd(); }
            @Override public void changedUpdate(DocumentEvent e) { upd(); }
        });
        counter.setText(bio.field.getText().length() + "/100");
        name.onEnter(doSave);
        user.onEnter(doSave);
        bio.onEnter(doSave);

        d.setResizable(false);
        Component area = parent instanceof Window ? null : parent;
        if (area != null && area.isShowing()) {
            Point p = area.getLocationOnScreen();
            d.setBounds(p.x, p.y, area.getWidth(), area.getHeight());
        } else {
            d.setSize(Theme.W, Theme.H);
            d.setLocationRelativeTo(owner);
        }
        d.setVisible(true);
        return saved[0];
    }
}