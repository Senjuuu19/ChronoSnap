package chronosnap.dao;

import chronosnap.db.Database;
import chronosnap.model.Comment;
import chronosnap.model.Person;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public final class SocialDAO {
    private SocialDAO() {}

    public static boolean toggleLike(int snapId, int ownerId, int userId, String actorName) {
        if (Database.update("DELETE FROM reactions WHERE snap_id=? AND user_id=?", snapId, userId) > 0) return false;
        Database.update("INSERT INTO reactions(snap_id,user_id) VALUES(?,?)", snapId, userId);
        if (ownerId != userId)
            NotificationDAO.add(ownerId, "LIKE", userId, snapId, actorName + " reacted to your snap.");
        return true;
    }

    public static List<Comment> comments(int snapId) {
        return Database.list("SELECT c.id, u.display_name, u.username, c.body, TIMESTAMPDIFF(MINUTE, c.created_at, NOW()) AS age "
                + "FROM comments c JOIN users u ON u.id=c.user_id WHERE c.snap_id=? ORDER BY c.created_at, c.id", rs -> {
            Comment c = new Comment();
            c.id = rs.getInt(1);
            c.name = rs.getString(2);
            c.username = rs.getString(3);
            c.body = rs.getString(4);
            c.ageMinutes = rs.getInt(5);
            return c;
        }, snapId);
    }

    public static void addComment(int snapId, int ownerId, int userId, String actorName, String body) {
        Database.update("INSERT INTO comments(snap_id,user_id,body) VALUES(?,?,?)", snapId, userId, body);
        if (ownerId != userId)
            NotificationDAO.add(ownerId, "COMMENT", userId, snapId, actorName + " commented on your snap.");
    }

    public static long commentCount(int snapId) { return Database.count("SELECT COUNT(*) FROM comments WHERE snap_id=?", snapId); }

    public static String relation(int me, int other) {
        String r = Database.one("SELECT CONCAT(status, ':', IF(requester_id=?, 'ME', 'THEM')) FROM friendships "
                + "WHERE (requester_id=? AND addressee_id=?) OR (requester_id=? AND addressee_id=?)",
                rs -> rs.getString(1), me, me, other, other, me);
        if (r == null) return "NONE";
        if (r.startsWith("ACCEPTED")) return "FRIEND";
        return r.endsWith("ME") ? "SENT" : "RECEIVED";
    }

    public static void sendRequest(int me, int other, String myName) {
        if (!"NONE".equals(relation(me, other))) return;
        Database.update("INSERT INTO friendships(requester_id,addressee_id,status) VALUES(?,?,'PENDING')", me, other);
        NotificationDAO.add(other, "FRIEND_REQUEST", me, null, myName + " sent you a friend request.");
    }

    public static void accept(int requester, int me, String myName) {
        if (Database.update("UPDATE friendships SET status='ACCEPTED' WHERE requester_id=? AND addressee_id=? AND status='PENDING'",
                requester, me) == 0) return;
        follow(me, requester);
        follow(requester, me);
        Database.update("DELETE FROM notifications WHERE user_id=? AND actor_id=? AND type='FRIEND_REQUEST'", me, requester);
        NotificationDAO.add(requester, "FRIEND_ACCEPTED", me, null, myName + " accepted your friend request.");
    }

    public static void decline(int requester, int me) {
        Database.update("DELETE FROM friendships WHERE requester_id=? AND addressee_id=? AND status='PENDING'", requester, me);
        Database.update("DELETE FROM notifications WHERE user_id=? AND actor_id=? AND type='FRIEND_REQUEST'", me, requester);
    }

    public static void removeFriendship(int me, int other) {
        Database.update("DELETE FROM friendships WHERE (requester_id=? AND addressee_id=?) OR (requester_id=? AND addressee_id=?)",
                me, other, other, me);
        Database.update("DELETE FROM notifications WHERE user_id=? AND actor_id=? AND type='FRIEND_REQUEST'", other, me);
        unfollow(me, other);
        unfollow(other, me);
    }

    public static void follow(int me, int other) {
        if (me != other) Database.update("INSERT IGNORE INTO follows(follower_id,followee_id) VALUES(?,?)", me, other);
    }
    public static void unfollow(int me, int other) {
        Database.update("DELETE FROM follows WHERE follower_id=? AND followee_id=?", me, other);
    }
    public static boolean isFollowing(int me, int other) {
        return Database.count("SELECT COUNT(*) FROM follows WHERE follower_id=? AND followee_id=?", me, other) > 0;
    }

    public static long friendCount(int u) {
        return Database.count("SELECT COUNT(*) FROM friendships WHERE status='ACCEPTED' AND (requester_id=? OR addressee_id=?)", u, u);
    }
    public static long followingCount(int u) {
        return Database.count("SELECT COUNT(*) FROM follows WHERE follower_id=?", u);
    }

    private static final String FRIEND_IDS =
            "SELECT CASE WHEN requester_id=? THEN addressee_id ELSE requester_id END AS fid FROM friendships "
          + "WHERE status='ACCEPTED' AND (requester_id=? OR addressee_id=?)";

    public static long mutualFriends(int a, int b) {
        return Database.count("SELECT COUNT(*) FROM (" + FRIEND_IDS + ") fa JOIN (" + FRIEND_IDS + ") fb ON fa.fid=fb.fid",
                a, a, a, b, b, b);
    }

    private static Person person(ResultSet rs) throws SQLException {
        Person p = new Person();
        p.id = rs.getInt("id");
        p.displayName = rs.getString("display_name");
        p.username = rs.getString("username");
        p.bio = rs.getString("bio");
        return p;
    }

    public static List<Person> friends(int me) {
        return Database.list("SELECT u.id,u.display_name,u.username,u.bio FROM users u JOIN (" + FRIEND_IDS
                + ") fr ON fr.fid=u.id ORDER BY u.display_name", SocialDAO::person, me, me, me);
    }

    public static List<Person> following(int me) {
        return Database.list("SELECT u.id,u.display_name,u.username,u.bio FROM follows f JOIN users u ON u.id=f.followee_id "
                + "WHERE f.follower_id=? ORDER BY u.display_name", SocialDAO::person, me);
    }

    public static Person person(int viewer, int id) {
        Person p = Database.one("SELECT id,display_name,username,bio FROM users WHERE id=?", SocialDAO::person, id);
        if (p != null) fill(viewer, p);
        return p;
    }

    private static void fill(int viewer, Person p) {
        p.relation = relation(viewer, p.id);
        p.following = isFollowing(viewer, p.id);
        p.mutual = (int) mutualFriends(viewer, p.id);
        p.liveSnaps = (int) SnapDAO.liveCountOf(viewer, p.id);
    }

    public static List<Person> searchPeople(int viewer, String q) {
        String like = "%" + q + "%";
        List<Person> l = Database.list("SELECT id,display_name,username,bio FROM users WHERE id<>? "
                + "AND (display_name LIKE ? OR username LIKE ?) ORDER BY display_name LIMIT 20",
                SocialDAO::person, viewer, like, like);
        for (Person p : l) fill(viewer, p);
        return l;
    }
}
