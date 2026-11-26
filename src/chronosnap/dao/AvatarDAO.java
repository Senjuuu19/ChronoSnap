package chronosnap.dao;

import chronosnap.db.Database;
import chronosnap.util.ImageStore;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class AvatarDAO {
    private AvatarDAO() {}

    private static final Map<Integer, String> CACHE = new ConcurrentHashMap<>(); 
    private static boolean ready;

    private static synchronized void ensure() {
        if (ready) return;
        long has = Database.count("SELECT COUNT(*) FROM information_schema.columns "
                + "WHERE table_schema=DATABASE() AND table_name='users' AND column_name='avatar_path'");
        if (has == 0) Database.update("ALTER TABLE users ADD COLUMN avatar_path VARCHAR(100) NULL");
        ready = true;
    }

    public static String fileOf(int userId) {
        String c = CACHE.get(userId);
        if (c != null) return c.isEmpty() ? null : c;
        String f = null;
        try {
            ensure();
            f = Database.one("SELECT avatar_path FROM users WHERE id=?", rs -> rs.getString(1), userId);
        } catch (RuntimeException ex) {

        }
        CACHE.put(userId, f == null ? "" : f);
        return f;
    }

    public static void set(int userId, String file) {
        ensure();
        String old = fileOf(userId);
        if (file == null) Database.update("UPDATE users SET avatar_path=NULL WHERE id=?", userId);
        else Database.update("UPDATE users SET avatar_path=? WHERE id=?", file, userId);
        CACHE.put(userId, file == null ? "" : file);
        if (old != null && !old.equals(file)) ImageStore.delete(old);
    }
}