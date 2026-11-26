package chronosnap.dao;

import chronosnap.db.Database;
import chronosnap.model.Notif;
import java.util.List;

public final class NotificationDAO {
    private NotificationDAO() {}

    public static void add(int userId, String type, Integer actorId, Integer snapId, String message) {
        if (!type.startsWith("FRIEND")) {
            Boolean on = Database.one("SELECT notifications_enabled FROM users WHERE id=?", rs -> rs.getBoolean(1), userId);
            if (on == null || !on) return;
        }
        Database.update("INSERT INTO notifications(user_id,type,actor_id,snap_id,message) VALUES(?,?,?,?,?)",
                userId, type, actorId, snapId, message);
    }

    public static List<Notif> list(int userId) {
        return Database.list("SELECT id, type, IFNULL(actor_id,0) AS actor, message, is_read, "
                + "TIMESTAMPDIFF(MINUTE, created_at, NOW()) AS age FROM notifications WHERE user_id=? "
                + "ORDER BY created_at DESC, id DESC LIMIT 40", rs -> {
            Notif n = new Notif();
            n.id = rs.getInt("id");
            n.type = rs.getString("type");
            n.actorId = rs.getInt("actor");
            n.message = rs.getString("message");
            n.read = rs.getBoolean("is_read");
            n.ageMinutes = rs.getInt("age");
            return n;
        }, userId);
    }

    public static long unread(int userId) {
        return Database.count("SELECT COUNT(*) FROM notifications WHERE user_id=? AND is_read=0", userId);
    }
    public static void markAllRead(int userId) { Database.update("UPDATE notifications SET is_read=1 WHERE user_id=?", userId); }
    public static void delete(int id) { Database.update("DELETE FROM notifications WHERE id=?", id); }
    public static void clearAll(int userId) { Database.update("DELETE FROM notifications WHERE user_id=?", userId); }
}
