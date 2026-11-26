package chronosnap.dao;

import chronosnap.db.Database;
import chronosnap.model.Snap;
import java.util.List;

public final class ReactionDAO {
    private ReactionDAO() {}

    public static final String HEART = "❤️";
    private static boolean ready;

    private static synchronized void ensure() {
        if (ready) return;
        long has = Database.count("SELECT COUNT(*) FROM information_schema.columns "
                + "WHERE table_schema=DATABASE() AND table_name='reactions' AND column_name='emoji'");
        if (has == 0) Database.update("ALTER TABLE reactions ADD COLUMN emoji VARCHAR(80) NOT NULL DEFAULT '2764-FE0F'");
        ready = true;
    }

    public static final class Reactor {
        public int userId;
        public String name, username, emoji;
    }

    public static List<Reactor> who(int snapId) {
        ensure();
        return Database.list("SELECT u.id, u.display_name, u.username, r.emoji FROM reactions r "
                + "JOIN users u ON u.id=r.user_id WHERE r.snap_id=? ORDER BY u.display_name",
                rs -> {
                    Reactor x = new Reactor();
                    x.userId = rs.getInt(1);
                    x.name = rs.getString(2);
                    x.username = rs.getString(3);
                    x.emoji = decode(rs.getString(4));
                    return x;
                }, snapId);
    }

    public static String mine(int snapId, int userId) {
        ensure();
        String code = Database.one("SELECT emoji FROM reactions WHERE snap_id=? AND user_id=?",
                rs -> rs.getString(1), snapId, userId);
        return code == null ? null : decode(code);
    }

    public static String react(Snap s, int me, String myName, String current, String emoji) {
        ensure();
        if (current != null && !current.equals(emoji)) {
            Database.update("UPDATE reactions SET emoji=? WHERE snap_id=? AND user_id=?", encode(emoji), s.id, me);
            return emoji;
        }
        boolean liked = SocialDAO.toggleLike(s.id, s.userId, me, myName);
        s.liked = liked;
        s.likes += liked ? 1 : -1;
        if (!liked) return null;
        Database.update("UPDATE reactions SET emoji=? WHERE snap_id=? AND user_id=?", encode(emoji), s.id, me);
        return emoji;
    }

    static String encode(String e) {
        StringBuilder sb = new StringBuilder();
        e.codePoints().forEach(cp -> {
            if (sb.length() > 0) sb.append('-');
            sb.append(Integer.toHexString(cp).toUpperCase());
        });
        return sb.toString();
    }

    static String decode(String code) {
        StringBuilder sb = new StringBuilder();
        for (String p : code.split("-")) sb.appendCodePoint(Integer.parseInt(p, 16));
        return sb.toString();
    }
}