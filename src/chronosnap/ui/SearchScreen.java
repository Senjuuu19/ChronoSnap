package chronosnap.ui;

import chronosnap.dao.SnapDAO;
import chronosnap.dao.SocialDAO;
import chronosnap.model.Person;
import chronosnap.model.Snap;
import chronosnap.util.Session;
import chronosnap.util.TimeUtil;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class SearchScreen extends GradientPanel implements Refreshable {
    private static final String[] FILTERS = {"All", "People", "Live snaps"};
    private String filter = FILTERS[0];
    private final Chip[] chips = new Chip[FILTERS.length];
    private final InputField input = new InputField(Icons.T.SEARCH, "Search people or live snaps", false);
    private final VBox results = new VBox();
    private final Timer debounce;

    public SearchScreen() {
        setLayout(new BorderLayout());
        VBox top = new VBox();
        top.put(UI.label("Search", 21, true)).gap(12);
        JButton clear = UI.iconButton(Icons.T.CLOSE_CIRCLE, 20, Theme.MUTED);
        clear.addActionListener(e -> { input.clear(); input.field.requestFocusInWindow(); });
        input.addTrailing(clear);
        top.put(input).gap(10);
        JPanel row = UI.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        for (int i = 0; i < FILTERS.length; i++) {
            final String f = FILTERS[i];
            chips[i] = new Chip(f);
            chips[i].addActionListener(e -> { filter = f; search(); });
            row.add(chips[i]);
            row.add(Box.createHorizontalStrut(8));
        }
        top.put(row).gap(4);
        top.setBorder(BorderFactory.createEmptyBorder(16, 18, 4, 18));
        add(top, BorderLayout.NORTH);

        results.setBorder(BorderFactory.createEmptyBorder(4, 16, 16, 16));
        add(UI.scroll(results), BorderLayout.CENTER);

        debounce = new Timer(250, e -> search());
        debounce.setRepeats(false);
        input.field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { debounce.restart(); }
            public void removeUpdate(DocumentEvent e) { debounce.restart(); }
            public void changedUpdate(DocumentEvent e) { debounce.restart(); }
        });
    }

    @Override public void refresh() { search(); }

    private void search() {
        for (int i = 0; i < FILTERS.length; i++) chips[i].setActive(FILTERS[i].equals(filter));
        results.removeAll();
        String q = input.text().trim();
        int me = Session.user.id;
        if (q.isEmpty()) {
            results.put(UI.label("Find people and moments", 15, true)).gap(4);
            results.put(UI.wrapped("Type a name, @username or caption. Only live snaps you're allowed to see will appear.", 12, false, Theme.MUTED, 320)).gap(12);
            List<Person> friends = SocialDAO.friends(me);
            if (!friends.isEmpty()) {
                results.put(UI.label("Your friends", 15, true)).gap(8);
                for (Person p : friends) results.put(personRow(p)).gap(8);
            }
            finish();
            return;
        }
        boolean people = !"Live snaps".equals(filter), snaps = !"People".equals(filter);
        if (people) {
            List<Person> ps = SocialDAO.searchPeople(me, q);
            results.put(UI.label("People", 16, true)).gap(8);
            if (ps.isEmpty()) results.put(UI.wrapped("No people found for \"" + q + "\".", 13, false, Theme.MUTED, 330)).gap(10);
            for (Person p : ps) results.put(personRow(p)).gap(8);
            results.gap(6);
        }
        if (snaps) {
            List<Snap> ss = SnapDAO.searchLive(me, q);
            JPanel head = UI.clear(new BorderLayout());
            head.add(UI.label("Live snaps", 16, true), BorderLayout.WEST);
            head.add(UI.muted(ss.size() + (ss.size() == 1 ? " result" : " results"), 12), BorderLayout.EAST);
            results.put(head).gap(8);
            if (ss.isEmpty()) results.put(UI.muted("No live snaps match.", 13)).gap(10);
            for (Snap s : ss) results.put(snapRow(s)).gap(8);
        }
        results.gap(8);
        results.put(UI.footnote("Expired photos aren't searchable. Private memories stay in their owner's Vault."));
        finish();
    }

    private void finish() { results.revalidate(); results.repaint(); }

    private JComponent personRow(Person p) {
        RoundPanel row = new RoundPanel(Theme.PANEL, 18, new BorderLayout(12, 0));
        row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        row.add(new Avatar(p.displayName, p.id, 44), BorderLayout.WEST);
        VBox t = new VBox();
        t.put(UI.wrapped(p.displayName, 14, true, Color.WHITE, 220));
        StringBuilder sub = new StringBuilder("@" + p.username);
        switch (p.relation) {
            case "FRIEND": sub.append(TimeUtil.DOT).append("Your friend"); break;
            case "SENT": sub.append(TimeUtil.DOT).append("Request sent"); break;
            case "RECEIVED": sub.append(TimeUtil.DOT).append("Wants to be friends"); break;
            default:
                if (p.following) sub.append(TimeUtil.DOT).append("Following");
                if (p.mutual > 0) sub.append(TimeUtil.DOT).append(p.mutual).append(" mutual friend").append(p.mutual > 1 ? "s" : "");
        }
        t.put(UI.wrapped(sub.toString(), 11, false, Theme.MUTED, 220));
        if ("NONE".equals(p.relation)) t.put(UI.label("Add friend", 11, true, new Color(0xD9D2FF)));
        else t.put(UI.muted(p.liveSnaps + " live snap" + (p.liveSnaps == 1 ? "" : "s"), 11));
        row.add(t, BorderLayout.CENTER);
        row.add(new JLabel(Icons.icon("NONE".equals(p.relation) ? Icons.T.USER_PLUS : Icons.T.CHEVRON, 20, Color.WHITE)), BorderLayout.EAST);
        UI.clickable(row, () -> UserProfileDialog.show(this, p.id, null));
        return row;
    }

    private JComponent snapRow(Snap s) {
        RoundPanel row = new RoundPanel(Theme.PANEL, 18, new BorderLayout(12, 0));
        row.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 12));
        row.add(new SnapImage(s.imagePath, 72, 72, 14), BorderLayout.WEST);
        VBox t = new VBox();
        t.put(UI.wrapped(s.ownerName, 14, true, Color.WHITE, 235));
        String cap = s.caption.length() > 34 ? s.caption.substring(0, 33) + "..." : s.caption;
        t.put(UI.wrapped(cap, 12, false, Theme.MUTED, 235)).gap(2);
        t.put(new CountdownLabel(s, TimeUtil.DOT + s.audienceLabel()));
        JPanel wrap = UI.clear(new GridBagLayout());
        wrap.add(t);
        row.add(wrap, BorderLayout.CENTER);
        UI.clickable(row, () -> SnapViewer.show(this, s, this::search));
        return row;
    }
}