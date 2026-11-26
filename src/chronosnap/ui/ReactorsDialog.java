package chronosnap.ui;

import chronosnap.dao.ReactionDAO;
import chronosnap.model.Snap;
import chronosnap.util.Session;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;

public final class ReactorsDialog {
    private ReactorsDialog() {}

    public static void show(Component parent, Snap s) {
        List<ReactionDAO.Reactor> all;
        try {
            all = ReactionDAO.who(s.id);
        } catch (RuntimeException ex) {
            UI.error(parent, ex);
            return;
        }
        open(parent, all, false);
    }

    static JDialog open(Component parent, List<ReactionDAO.Reactor> all, boolean testNoShow) {
        VBox body = new VBox();
        JDialog d = Modal.create(parent, "Reactions", body, 380);
        body.put(UI.label("Reactions", 17, true)).gap(10);

        Map<String, Integer> counts = new LinkedHashMap<>();
        for (ReactionDAO.Reactor r : all) counts.merge(r.emoji, 1, Integer::sum);

        VBox list = new VBox();
        JScrollPane sp = UI.scroll(list);
        sp.setPreferredSize(new Dimension(340, 280));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        String[] filter = {null};
        java.util.List<Chip> chips = new java.util.ArrayList<>();
        java.util.List<String> chipKeys = new java.util.ArrayList<>();

        Runnable render = () -> {
            for (int i = 0; i < chips.size(); i++) chips.get(i).setActive(java.util.Objects.equals(chipKeys.get(i), filter[0]));
            list.removeAll();
            for (ReactionDAO.Reactor r : all) {
                if (filter[0] != null && !filter[0].equals(r.emoji)) continue;
                boolean me = Session.user != null && r.userId == Session.user.id;
                RoundPanel row = new RoundPanel(new Color(255, 255, 255, 18), 16, new BorderLayout(12, 0));
                row.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 12));
                row.add(new Avatar(r.name, r.userId, 36), BorderLayout.WEST);
                VBox t = new VBox();
                t.put(UI.wrapped(me ? r.name + " (you)" : r.name, 14, true, Color.WHITE, 200));
                t.put(UI.wrapped("@" + r.username, 11, false, Theme.MUTED, 200));
                row.add(t, BorderLayout.CENTER);
                JLabel em = new JLabel(r.emoji);
                em.setFont(ReactionPicker.emojiFont(22));
                em.setForeground(Color.WHITE);
                row.add(em, BorderLayout.EAST);
                if (!me) UI.clickable(row, () -> UserProfileDialog.show(d, r.userId, () -> { }));
                list.put(row).gap(6);
            }
            list.revalidate();
            list.repaint();
        };

        if (counts.size() > 1) {
            JPanel row = UI.clear(new FlowLayout(FlowLayout.LEFT, 6, 0));
            Chip allChip = new Chip("All " + all.size());
            allChip.addActionListener(e -> { filter[0] = null; render.run(); });
            chips.add(allChip); chipKeys.add(null); row.add(allChip);
            for (Map.Entry<String, Integer> en : counts.entrySet()) {
                Chip c = new Chip(en.getKey() + " " + en.getValue());
                c.setFont(ReactionPicker.emojiFont(13));
                String key = en.getKey();
                c.addActionListener(e -> { filter[0] = key; render.run(); });
                chips.add(c); chipKeys.add(key); row.add(c);
            }
            body.put(row).gap(10);
        }
        body.put(sp).gap(10);
        render.run();

        RoundButton close = Modal.primary("Close");
        close.addActionListener(e -> d.dispose());
        body.put(Modal.buttons(close));
        if (!testNoShow) Modal.open(d);
        return d;
    }
}