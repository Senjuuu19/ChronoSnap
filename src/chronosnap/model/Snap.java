package chronosnap.model;

public class Snap {
    public int id, userId, durationHours, likes, comments, ageMinutes, dayDiff;
    public String ownerName, ownerUsername, imagePath, caption, audience, dateText;
    public boolean liked;
    public long secondsLeftAtFetch;
    public final long fetchedAt = System.nanoTime();

    public long secondsLeft() {
        return secondsLeftAtFetch - (System.nanoTime() - fetchedAt) / 1_000_000_000L;
        //long real = secondsLeftAtFetch - (System.nanoTime() - fetchedAt) / 1_000_000_000L;
        //return Math.min(real, 15 * 60 - (System.nanoTime() - fetchedAt) / 1_000_000_000L);
    }
    public boolean isExpired() { return secondsLeft() <= 0; }
    public String audienceLabel() { return "FRIENDS".equals(audience) ? "Friends" : "Everyone"; }
}
