package chronosnap.dao;

import chronosnap.db.Database;
import chronosnap.model.User;
import chronosnap.util.ImageStore;
import chronosnap.util.Passwords;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public final class UserDAO {
    private static final String COLS =
            "id,email,username,display_name,bio,auth_provider,default_duration_hours,default_audience,notifications_enabled";
    private UserDAO() {}

    private static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.id = rs.getInt("id");
        u.email = rs.getString("email");
        u.username = rs.getString("username");
        u.displayName = rs.getString("display_name");
        u.bio = rs.getString("bio");
        u.provider = rs.getString("auth_provider");
        u.defaultHours = rs.getInt("default_duration_hours");
        u.defaultAudience = rs.getString("default_audience");
        u.notifications = rs.getBoolean("notifications_enabled");
        return u;
    }

    public static User byId(int id) { return Database.one("SELECT " + COLS + " FROM users WHERE id=?", UserDAO::map, id); }
    public static User byEmail(String email) {
        return Database.one("SELECT " + COLS + " FROM users WHERE email=?", UserDAO::map, email.trim().toLowerCase());
    }
    public static boolean emailExists(String email) { return byEmail(email) != null; }
    public static boolean usernameTaken(String username, int exceptUserId) {
        return Database.count("SELECT COUNT(*) FROM users WHERE username=? AND id<>?", username.toLowerCase(), exceptUserId) > 0;
    }

    public static User login(String email, String password) {
        String hash = Database.one("SELECT password_hash FROM users WHERE email=?",
                rs -> rs.getString(1), email.trim().toLowerCase());
        if (hash == null || !Passwords.verify(password, hash)) return null;
        return byEmail(email);
    }

    public static User register(String email, String username, String display, String password) {
        email = email.trim().toLowerCase();
        if (emailExists(email)) throw new IllegalArgumentException("That email is already registered.");
        if (usernameTaken(username, 0)) throw new IllegalArgumentException("That username is already taken.");
        int id = Database.insert("INSERT INTO users(email,username,display_name,password_hash) VALUES(?,?,?,?)",
                email, username.toLowerCase(), display.trim(), Passwords.hash(password));
        return byId(id);
    }

    public static User socialLogin(String provider, String email, String name) {
        User u = byEmail(email);
        if (u != null) {
            if (!provider.equals(u.provider))
                throw new IllegalArgumentException("An account with this email already exists. Log in with your password instead.");
            return u;
        }
        String base = email.substring(0, email.indexOf('@')).toLowerCase().replaceAll("[^a-z0-9_.]", "");
        if (base.length() < 3) base = base + "user";
        String uname = base;
        for (int i = 1; usernameTaken(uname, 0); i++) uname = base + i;
        int id = Database.insert("INSERT INTO users(email,username,display_name,auth_provider) VALUES(?,?,?,?)",
                email.trim().toLowerCase(), uname, name.trim(), provider);
        return byId(id);
    }

    public static void updateProfile(int id, String display, String username, String bio) {
        Database.update("UPDATE users SET display_name=?, username=?, bio=? WHERE id=?",
                display.trim(), username.toLowerCase(), bio.trim(), id);
    }

    public static void updateDefaults(int id, int hours, String audience) {
        Database.update("UPDATE users SET default_duration_hours=?, default_audience=? WHERE id=?", hours, audience, id);
    }

    public static void setNotifications(int id, boolean on) {
        Database.update("UPDATE users SET notifications_enabled=? WHERE id=?", on ? 1 : 0, id);
    }

    public static boolean changePassword(int id, String oldPw, String newPw) {
        String hash = Database.one("SELECT password_hash FROM users WHERE id=?", rs -> rs.getString(1), id);
        if (hash != null && !Passwords.verify(oldPw, hash)) return false;
        Database.update("UPDATE users SET password_hash=? WHERE id=?", Passwords.hash(newPw), id);
        return true;
    }

    public static void resetPassword(String email, String newPw) {
        Database.update("UPDATE users SET password_hash=? WHERE email=?", Passwords.hash(newPw), email.trim().toLowerCase());
    }

    public static void delete(int id) {
        List<String> files = Database.list("SELECT image_path FROM snaps WHERE user_id=?", rs -> rs.getString(1), id);
        Database.update("DELETE FROM users WHERE id=?", id);
        for (String f : files) ImageStore.delete(f);
    }
}
