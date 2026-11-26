package chronosnap.dao;

import chronosnap.db.Database;
import chronosnap.model.Snap;
import chronosnap.util.ImageStore;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class SnapDAO {
    private SnapDAO() {}

    private static final String SEL =
            "SELECT s.id, s.user_id, u.display_name, u.username, s.image_path, s.caption, s.audience, s.duration_hours, "
          + "TIMESTAMPDIFF(MINUTE, s.created_at, NOW()) AS age_min, DATEDIFF(NOW(), s.created_at) AS day_diff, "
          + "DATE_FORMAT(s.created_at, '%b %e') AS date_txt, "
          + "TIMESTAMPDIFF(SECOND, NOW(), s.expires_at) AS secs_left, "
          + "(SELECT COUNT(*) FROM reactions r WHERE r.snap_id=s.id) AS likes, "
          + "(SELECT COUNT(*) FROM comments c WHERE c.snap_id=s.id) AS cmts, "
          + "EXISTS(SELECT 1 FROM reactions r WHERE r.snap_id=s.id AND r.user_id=?) AS liked "
          + "FROM snaps s JOIN users u ON u.id=s.user_id ";

    private static final String VIS =
            "(s.user_id=? OR s.audience='EVERYONE' OR EXISTS(SELECT 1 FROM friendships f WHERE f.status='ACCEPTED' "
          + "AND ((f.requester_id=s.user_id AND f.addressee_id=?) OR (f.requester_id=? AND f.addressee_id=s.user_id))))";

    private static final String FRIEND_OF =
            "(s.user_id<>? AND EXISTS(SELECT 1 FROM friendships f2 WHERE f2.status='ACCEPTED' "
          + "AND ((f2.requester_id=s.user_id AND f2.addressee_id=?) OR (f2.requester_id=? AND f2.addressee_id=s.user_id))))";

    private static final String FOLLOWING = "s.user_id IN (SELECT followee_id FROM follows WHERE follower_id=?)";

    private static Snap map(ResultSet rs) throws SQLException {
        Snap s = new Snap();
        s.id = rs.getInt("id");
        s.userId = rs.getInt("user_id");
        s.ownerName = rs.getString("display_name");
        s.ownerUsername = rs.getString("username");
        s.imagePath = rs.getString("image_path");
        s.caption = rs.getString("caption");
        s.audience = rs.getString("audience");
        s.durationHours = rs.getInt("duration_hours");
        s.ageMinutes = rs.getInt("age_min");
        s.dayDiff = rs.getInt("day_diff");
        s.dateText = rs.getString("date_txt");
        s.secondsLeftAtFetch = rs.getLong("secs_left");
        s.likes = rs.getInt("likes");
        s.comments = rs.getInt("cmts");
        s.liked = rs.getInt("liked") > 0;
        return s;
    }

    private static List<Snap> query(String where, Object... params) {
        return Database.list(SEL + where, SnapDAO::map, params);
    }

    public static List<Snap> feed(int viewer, String tab) {
        StringBuilder w = new StringBuilder("WHERE s.expires_at > NOW() AND " + VIS);
        List<Object> p = new ArrayList<Object>(Arrays.asList(viewer, viewer, viewer, viewer));
        if ("Following".equals(tab)) {
            w.append(" AND ").append(FOLLOWING);
            p.add(viewer);
        } else if ("Friends".equals(tab)) {
            w.append(" AND ").append(FRIEND_OF);
            p.addAll(Arrays.asList(viewer, viewer, viewer));
        }
        w.append(" ORDER BY s.created_at DESC LIMIT 50");
        return query(w.toString(), p.toArray());
    }

    public static List<Snap> recentlyExpired(int viewer) {
        return query("WHERE s.expires_at <= NOW() AND s.expires_at > DATE_SUB(NOW(), INTERVAL 24 HOUR) "
                + "AND s.user_id<>? AND " + VIS + " AND " + FOLLOWING + " ORDER BY s.expires_at DESC LIMIT 2",
                viewer, viewer, viewer, viewer, viewer, viewer);
    }

    public static List<Snap> myLive(int me) {
        return query("WHERE s.user_id=? AND s.expires_at > NOW() ORDER BY s.created_at DESC", me, me);
    }

    public static List<Snap> vault(int me) {
        return query("WHERE s.user_id=? AND s.expires_at <= NOW() ORDER BY s.expires_at DESC", me, me);
    }

    public static List<Snap> liveOf(int viewer, int owner) {
        return query("WHERE s.user_id=? AND s.expires_at > NOW() AND " + VIS + " ORDER BY s.created_at DESC",
                viewer, owner, viewer, viewer, viewer);
    }

    public static long liveCountOf(int viewer, int owner) {
        return Database.count("SELECT COUNT(*) FROM snaps s WHERE s.user_id=? AND s.expires_at > NOW() AND " + VIS,
                owner, viewer, viewer, viewer);
    }

    public static List<Snap> searchLive(int viewer, String q) {
        String like = "%" + q + "%";
        return query("WHERE s.expires_at > NOW() AND " + VIS + " AND s.user_id<>? "
                + "AND (s.caption LIKE ? OR u.display_name LIKE ? OR u.username LIKE ?) ORDER BY s.created_at DESC LIMIT 20",
                viewer, viewer, viewer, viewer, viewer, like, like, like);
    }

    public static Snap byId(int snapId, int viewer) {
        return Database.one(SEL + "WHERE s.id=?", SnapDAO::map, viewer, snapId);
    }

    public static long countOf(int user) { return Database.count("SELECT COUNT(*) FROM snaps WHERE user_id=?", user); }

    public static int create(int userId, String imageFile, String caption, String audience, int hours) {
        return Database.insert("INSERT INTO snaps(user_id,image_path,caption,audience,duration_hours,created_at,expires_at) "
                + "VALUES(?,?,?,?,?,NOW(),DATE_ADD(NOW(), INTERVAL ? HOUR))",
                userId, imageFile, caption, audience, hours, hours);
    }

    public static void expireNow(int snapId, int owner) {
        Database.update("UPDATE snaps SET expires_at=NOW() WHERE id=? AND user_id=?", snapId, owner);
    }

    public static void delete(int snapId, int owner) {
        String f = Database.one("SELECT image_path FROM snaps WHERE id=? AND user_id=?", rs -> rs.getString(1), snapId, owner);
        Database.update("DELETE FROM snaps WHERE id=? AND user_id=?", snapId, owner);
        ImageStore.delete(f);
    }

    public static void checkReminders(int owner) {
        List<int[]> due = Database.list("SELECT id FROM snaps WHERE user_id=? AND reminder_sent=0 AND expires_at > NOW() "
                + "AND expires_at <= DATE_ADD(NOW(), INTERVAL 1 HOUR)", rs -> new int[]{rs.getInt(1)}, owner);
        for (int[] d : due) {
            Database.update("UPDATE snaps SET reminder_sent=1 WHERE id=?", d[0]);
            String cap = Database.one("SELECT caption FROM snaps WHERE id=?", rs -> rs.getString(1), d[0]);
            NotificationDAO.add(owner, "EXPIRING", null, d[0],
                    "Your snap \"" + shorten(cap) + "\" expires in under an hour. It will stay in your Memory Vault.");
        }
    }

    private static String shorten(String s) { return s.length() > 28 ? s.substring(0, 28) + "..." : s; }
}
