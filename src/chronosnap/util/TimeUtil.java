package chronosnap.util;

public final class TimeUtil {
    public static final String DOT = " \u00b7 ";
    private TimeUtil() {}

    public static String ago(long mins) {
        if (mins < 1) return "Just now";
        if (mins < 60) return mins + " min ago";
        if (mins < 1440) return (mins / 60) + "h ago";
        return (mins / 1440) + "d ago";
    }

    public static String left(long secs) {
        if (secs <= 0) return "Expired";
        long h = secs / 3600, m = (secs % 3600) / 60, s = secs % 60;
        if (h > 0) return h + "h " + m + "m left";
        if (m > 0) return m + "m " + String.format("%02d", s) + "s left";
        return s + "s left";
    }

    public static String day(int dayDiff, String dateText) {
        if (dayDiff <= 0) return "Today";
        if (dayDiff == 1) return "Yesterday";
        return dateText;
    }
}
