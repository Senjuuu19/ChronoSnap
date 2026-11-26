package chronosnap.db;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class Database {
    public static class DbException extends RuntimeException {
        public DbException(Throwable t) { super(t.getMessage(), t); }
    }

    @FunctionalInterface
    public interface RowMapper<T> { T map(ResultSet rs) throws SQLException; }

    private static final String URL, USER, PASS;

    static {
        Properties p = new Properties();
        p.setProperty("db.host", "localhost");
        p.setProperty("db.port", "3306");
        p.setProperty("db.name", "chronosnap");
        p.setProperty("db.user", "root");
        p.setProperty("db.password", "");
        File f = new File("chronosnap.properties");
        if (f.exists()) {
            try (FileReader r = new FileReader(f)) { p.load(r); } catch (IOException ignored) { }
        }
        URL = "jdbc:mysql://" + p.getProperty("db.host") + ":" + p.getProperty("db.port") + "/" + p.getProperty("db.name")
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
        USER = p.getProperty("db.user");
        PASS = p.getProperty("db.password");
        try { Class.forName("com.mysql.cj.jdbc.Driver"); } catch (ClassNotFoundException ignored) { }
        DriverManager.setLoginTimeout(5);
    }

    private Database() {}

    public static Connection get() throws SQLException { return DriverManager.getConnection(URL, USER, PASS); }

    public static String check() {
        try (Connection c = get(); Statement s = c.createStatement()) {
            s.executeQuery("SELECT 1 FROM users LIMIT 1").close();
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    private static void bind(PreparedStatement ps, Object... p) throws SQLException {
        for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
    }

    public static int update(String sql, Object... p) {
        try (Connection c = get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            return ps.executeUpdate();
        } catch (SQLException e) { throw new DbException(e); }
    }

    public static int insert(String sql, Object... p) {
        try (Connection c = get(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, p);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { return k.next() ? k.getInt(1) : 0; }
        } catch (SQLException e) { throw new DbException(e); }
    }

    public static <T> List<T> list(String sql, RowMapper<T> m, Object... p) {
        try (Connection c = get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> out = new ArrayList<>();
                while (rs.next()) out.add(m.map(rs));
                return out;
            }
        } catch (SQLException e) { throw new DbException(e); }
    }

    public static <T> T one(String sql, RowMapper<T> m, Object... p) {
        List<T> l = list(sql, m, p);
        return l.isEmpty() ? null : l.get(0);
    }

    public static long count(String sql, Object... p) {
        Long v = one(sql, rs -> rs.getLong(1), p);
        return v == null ? 0 : v;
    }
}
