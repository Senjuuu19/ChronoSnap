package chronosnap.model;

public class User {
    public int id;
    public String email, username, displayName, bio, provider;
    public int defaultHours = 24;
    public String defaultAudience = "FRIENDS";
    public boolean notifications = true;

    public String initials() {
        String[] p = displayName.trim().split("\\s+");
        String s = p[0].substring(0, 1) + (p.length > 1 ? p[p.length - 1].substring(0, 1) : "");
        return s.toUpperCase();
    }
}
