package chronosnap.ui;

import chronosnap.dao.UserDAO;
import chronosnap.db.Database;
import chronosnap.model.User;
import chronosnap.util.OAuthService;
import java.awt.*;
import java.security.SecureRandom;
import javax.swing.*;

public class AuthScreen extends GradientPanel {
    private static final int W = 326;
    private final AppFrame app;
    private boolean register;

    private final JLabel title = UI.label("Welcome, Snapper!", 30, true);
    private final JLabel sub = UI.muted("Real moments. Gone in 24 hours.", 14);
    private final InputField nameF = new InputField(Icons.T.USER, "Full name", false);
    private final InputField userF = new InputField(Icons.T.USER_PLUS, "Username", false);
    private final InputField emailF = new InputField(Icons.T.MAIL, "Email", false);
    private final InputField passF = new InputField(Icons.T.LOCK, "Password", true);
    private final JPanel forgotRow = UI.clear(new FlowLayout(FlowLayout.RIGHT, 0, 0));
    private final JLabel forgot = UI.link("Forgot password?", 12, Theme.MUTED, this::forgotPassword);
    private final JLabel error = UI.label(" ", 12, false, Theme.DANGER);
    private final RoundButton primary = new RoundButton("Log In", Theme.PRIMARY);
    private final JLabel switchHint = UI.muted("New here?", 13);
    private final JLabel switchLink = UI.link("Create an account", 13, Color.WHITE, this::toggleMode);
    private RoundButton googleBtn, fbBtn;

    public AuthScreen(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        float C = Component.CENTER_ALIGNMENT;
        VBox col = new VBox();
        col.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JPanel head = UI.clear(new BorderLayout());
        head.add(UI.label("ChronoSnap", 20, true), BorderLayout.WEST);
        col.put(UI.fixed(head, W, 44), C).gap(2);
        col.put(new Logo(), C).gap(6);
        col.put(title, C).gap(4);
        col.put(sub, C).gap(14);

        col.put(UI.fixed(nameF, W, 48), C).gap(8);
        col.put(UI.fixed(userF, W, 48), C).gap(8);
        col.put(UI.fixed(emailF, W, 48), C).gap(8);
        col.put(UI.fixed(passF, W, 48), C).gap(4);
        forgotRow.add(forgot);
        col.put(UI.fixed(forgotRow, W, 22), C).gap(2);
        error.setVerticalAlignment(SwingConstants.TOP);
        col.put(UI.fixed(error, W, 34), C).gap(4);

        primary.setFont(Theme.font(Font.BOLD, 15));
        primary.addActionListener(e -> submit());
        col.put(UI.fixed(primary, W, 50), C).gap(12);
        col.put(UI.fixed(new Divider("or continue with"), W, 20), C).gap(10);

        googleBtn = new RoundButton("Continue with Google", Theme.DARK, Icons.letter("G", 18, Color.WHITE));
        googleBtn.addActionListener(e -> social("GOOGLE", "Google"));
        fbBtn = new RoundButton("Continue with Facebook", Theme.DARK, Icons.letter("f", 20, Color.WHITE));
        fbBtn.addActionListener(e -> social("FACEBOOK", "Facebook"));
        col.put(UI.fixed(googleBtn, W, 44), C).gap(8);
        col.put(UI.fixed(fbBtn, W, 44), C).gap(10);

        JPanel sw = UI.clear(new FlowLayout(FlowLayout.CENTER, 6, 0));
        sw.add(switchHint);
        sw.add(switchLink);
        col.put(UI.fixed(sw, W, 22), C).gap(8);
        JLabel terms = UI.label("<html><div style='text-align:center'>By continuing, you agree to our<br>Terms of Service and Privacy Policy.</div></html>", 11, false, Theme.MUTED);
        terms.setHorizontalAlignment(SwingConstants.CENTER);
        col.put(UI.fixed(terms, W, 40), C);

        JScrollPane sp = UI.scroll(col);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        add(sp, BorderLayout.CENTER);
        passF.onEnter(this::submit);
        emailF.onEnter(this::submit);
        applyMode();
    }

    public void reset() {
        register = false;
        nameF.clear(); userF.clear(); emailF.clear(); passF.clear();
        error.setText(" ");
        googleBtn.setEnabled(true);
        fbBtn.setEnabled(true);
        applyMode();
    }

    private void toggleMode() { register = !register; error.setText(" "); applyMode(); }

    private void applyMode() {
        title.setText(register ? "Create account" : "Welcome, Snapper!");
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        sub.setText("<html><div style='width:" + W + "px;text-align:center'>"
                + (register ? "Share for a little while. Keep the memory forever." : "Real moments. Gone in 24 hours.") + "</div></html>");
        nameF.setVisible(register);
        userF.setVisible(register);
        forgot.setVisible(!register);
        forgotRow.setVisible(!register);
        primary.setText(register ? "Sign Up" : "Log In");
        switchHint.setText(register ? "Already have an account?" : "New here?");
        switchLink.setText(register ? "Log in" : "Create an account");
        revalidate();
        repaint();
    }

    private void fail(String msg) { error.setText(UI.breakHtml(msg == null ? "Something went wrong." : msg, W, 12, false)); }

    private void submit() {
        error.setText(" ");
        String email = emailF.text().trim(), pw = passF.text();
        try {
            if (!register) {
                if (email.isEmpty() || pw.isEmpty()) { fail("Enter your email and password."); return; }
                User u = UserDAO.login(email, pw);
                if (u == null) { fail("Incorrect email or password."); return; }
                app.loginSucceeded(u);
            } else {
                String name = nameF.text().trim(), user = userF.text().trim().toLowerCase();
                if (name.length() < 2) { fail("Enter your full name."); return; }
                if (!user.matches("[a-z0-9_.]{3,20}")) { fail("Username: 3-20 letters, numbers, _ or ."); return; }
                if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) { fail("Enter a valid email address."); return; }
                if (pw.length() < 8) { fail("Password must be at least 8 characters."); return; }
                app.loginSucceeded(UserDAO.register(email, user, name, pw));
            }
        } catch (IllegalArgumentException ex) {
            fail(ex.getMessage());
        } catch (Database.DbException ex) {
            fail("Database error: " + ex.getMessage());
        }
    }

    private void social(String provider, String label) {
        googleBtn.setEnabled(false);
        fbBtn.setEnabled(false);
        error.setText(UI.breakHtml("Finish signing in with " + label + " in your browser...", W, 12, false));

        new SwingWorker<OAuthService.Profile, Void>() {
            @Override protected OAuthService.Profile doInBackground() throws Exception {
                return OAuthService.signIn(OAuthService.Provider.valueOf(provider));
            }
            @Override protected void done() {
                googleBtn.setEnabled(true);
                fbBtn.setEnabled(true);
                try {
                    OAuthService.Profile p = get();
                    String em = p.email == null ? "" : p.email.trim();
                    String nm = (p.name == null || p.name.trim().length() < 2) ? "Snapper" : p.name.trim();
                    if (em.isEmpty()) {
                        em = JOptionPane.showInputDialog(AuthScreen.this,
                                label + " didn't share an email. Enter the email to use for ChronoSnap:");
                        if (em == null) { error.setText(" "); return; }
                        em = em.trim();
                    }
                    if (!em.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) { fail("Enter a valid email address."); return; }
                    error.setText(" ");
                    app.loginSucceeded(UserDAO.socialLogin(p.provider.name(), em, nm));
                } catch (java.util.concurrent.ExecutionException ex) {
                    Throwable c = ex.getCause() == null ? ex : ex.getCause();
                    String m = c.getMessage() == null ? c.toString() : c.getMessage();
                    fail(c instanceof IllegalStateException ? m : label + " sign-in failed: " + m);
                } catch (IllegalArgumentException ex) {
                    fail(ex.getMessage());
                } catch (Database.DbException ex) {
                    fail("Database error: " + ex.getMessage());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void forgotPassword() {
        VBox b = new VBox();
        JDialog d = Modal.create(this, "Reset password", b, 370);
        String[] code = {null};
        b.put(UI.label("Reset your password", 17, true)).gap(6);
        b.put(UI.wrapped("Enter your email to get a 6-digit reset code.", 12, false, Theme.MUTED, 330)).gap(10);
        InputField email = new InputField(Icons.T.MAIL, "Email", false);
        email.field.setText(emailF.text().trim());
        RoundButton send = Modal.secondary("Send code");
        JPanel row = UI.clear(new BorderLayout(8, 0));
        row.add(email, BorderLayout.CENTER);
        row.add(send, BorderLayout.EAST);
        b.put(row).gap(8);
        JLabel info = UI.wrapped(" ", 12, false, Theme.OK, 330);
        b.put(info).gap(8);
        InputField codeF = new InputField(Icons.T.SHIELD, "6-digit code", false);
        InputField pw = new InputField(Icons.T.LOCK, "New password (min 8)", true);
        b.put(codeF).gap(8).put(pw).gap(8);
        JLabel err = UI.label(" ", 12, false, Theme.DANGER);
        b.put(err).gap(8);

        send.addActionListener(e -> {
            err.setText(" ");
            String em = email.text().trim();
            if (!UserDAO.emailExists(em)) { err.setText("No account uses that email."); return; }
            code[0] = String.format("%06d", new SecureRandom().nextInt(1_000_000));
            info.setText(UI.html("Demo mode (no email server): your reset code is " + code[0], 330));
            d.pack();
        });
        RoundButton cancel = Modal.secondary("Cancel"), reset = Modal.primary("Reset password");
        cancel.addActionListener(e -> d.dispose());
        reset.addActionListener(e -> {
            if (code[0] == null) { err.setText("Press \"Send code\" first."); return; }
            if (!code[0].equals(codeF.text().trim())) { err.setText("That code is not correct."); return; }
            if (pw.text().length() < 8) { err.setText("Password must be at least 8 characters."); return; }
            UserDAO.resetPassword(email.text().trim(), pw.text());
            d.dispose();
            Modal.message(this, "Password updated", "You can now log in with your new password.");
        });
        b.put(Modal.buttons(cancel, reset));
        Modal.open(d);
    }

    private static final class Logo extends JComponent {
        private final Image img;
        private java.awt.image.BufferedImage disc;
        Logo() {
            UI.fixed(this, 104, 104);
            Image im = null;
            java.net.URL u = AuthScreen.class.getResource("/logo.png");
            if (u != null) {
                im = new ImageIcon(u).getImage();
            } else {
                for (String path : new String[]{"logo.png", "src/logo.png", "src/chronosnap/logo.png"}) {
                    java.io.File f = new java.io.File(path);
                    if (f.exists()) { im = new ImageIcon(f.getAbsolutePath()).getImage(); break; }
                }
            }
            img = im;
            System.out.println("Logo: " + (u != null ? "found on classpath" : img != null ? "found in project folder" : "NOT FOUND (working dir = " + new java.io.File(".").getAbsolutePath() + ")"));
        }
        
        private java.awt.image.BufferedImage roundLogo(int d) {
            int iw = img.getWidth(null), ih = img.getHeight(null);
            java.awt.image.BufferedImage cur = new java.awt.image.BufferedImage(Math.max(1, iw), Math.max(1, ih), java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D cg = cur.createGraphics();
            cg.drawImage(img, 0, 0, null);
            cg.dispose();
            int corner = cur.getRGB(0, 0);
            boolean solid = (corner >>> 24) > 200;
            double k = solid ? d / Math.hypot(cur.getWidth(), cur.getHeight())
                             : Math.max((double) d / cur.getWidth(), (double) d / cur.getHeight());
            int tw = (int) Math.ceil(cur.getWidth() * k), th = (int) Math.ceil(cur.getHeight() * k);
            while (cur.getWidth() / 2 >= tw && cur.getHeight() / 2 >= th) {
                java.awt.image.BufferedImage half = new java.awt.image.BufferedImage(cur.getWidth() / 2, cur.getHeight() / 2, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                Graphics2D hg = half.createGraphics();
                hg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                hg.drawImage(cur, 0, 0, half.getWidth(), half.getHeight(), null);
                hg.dispose();
                cur = half;
            }
            java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(d, d, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            Theme.quality(g);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            if (solid) {
                g.setColor(new Color(corner | 0xFF000000, true));
                g.fill(new java.awt.geom.Ellipse2D.Float(0, 0, d, d));
            }
            g.drawImage(cur, (d - tw) / 2, (d - th) / 2, tw, th, null);
            java.awt.geom.Area outside = new java.awt.geom.Area(new Rectangle(0, 0, d, d));
            outside.subtract(new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Float(0, 0, d, d)));
            g.setComposite(AlphaComposite.Clear); 
            g.fill(outside);
            g.dispose();
            return out;
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.quality(g);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setColor(new Color(255, 255, 255, 150));
            g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{3f, 5f}, 0f));
            g.drawOval(3, 3, 97, 97);
            if (img != null) {
                if (disc == null) disc = roundLogo(174);
                g.drawImage(disc, 8, 8, 87, 87, null);
            } else {
                g.setStroke(new BasicStroke(1.6f));
                g.drawRoundRect(22, 22, 60, 60, 16, 16);
                g.setFont(Theme.font(Font.BOLD, 14));
                FontMetrics fm = g.getFontMetrics();
                g.setColor(Theme.MUTED);
                String t = "LOGO";
                g.drawString(t, (getWidth() - fm.stringWidth(t)) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            }
            g.dispose();
        }
    }

    private static final class Divider extends JComponent {
        private final String text;
        Divider(String t) { text = t; }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.quality(g);
            g.setFont(Theme.font(Font.PLAIN, 12));
            FontMetrics fm = g.getFontMetrics();
            int tw = fm.stringWidth(text), mid = getWidth() / 2, y = getHeight() / 2;
            g.setColor(new Color(255, 255, 255, 60));
            g.drawLine(0, y, mid - tw / 2 - 10, y);
            g.drawLine(mid + tw / 2 + 10, y, getWidth(), y);
            g.setColor(Theme.MUTED);
            g.drawString(text, mid - tw / 2, y + (fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }
}