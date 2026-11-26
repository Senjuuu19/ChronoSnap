package chronosnap.ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.Timer;

public final class Ticker {
    private static final List<Runnable> TASKS = new ArrayList<>();
    private static final Timer TIMER = new Timer(1000, e -> {
        for (Runnable r : new ArrayList<>(TASKS)) r.run();
    });
    private Ticker() {}

    public static void add(Runnable r) {
        if (!TASKS.contains(r)) TASKS.add(r);
        if (!TIMER.isRunning()) TIMER.start();
    }
    public static void remove(Runnable r) {
        TASKS.remove(r);
        if (TASKS.isEmpty()) TIMER.stop();
    }
}
