package chronosnap.ui;

import chronosnap.model.Person;
import java.awt.*;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.*;

public final class PeopleDialog {
    private PeopleDialog() {}

    public static void show(Component parent, String title, Supplier<List<Person>> source, Runnable onChange) {
        VBox body = new VBox();
        JDialog d = Modal.create(parent, title, body, 380);
        body.put(UI.label(title, 17, true)).gap(10);
        VBox list = new VBox();
        JScrollPane sp = UI.scroll(list);
        sp.setPreferredSize(new Dimension(340, 330));
        body.put(sp).gap(10);
        Runnable[] load = new Runnable[1];
        load[0] = () -> {
            list.removeAll();
            List<Person> ps = source.get();
            if (ps.isEmpty()) list.put(UI.muted("Nobody here yet.", 13));
            for (Person p : ps) {
                RoundPanel row = new RoundPanel(new Color(255, 255, 255, 18), 16, new BorderLayout(12, 0));
                row.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
                row.add(new Avatar(p.displayName, p.id, 36), BorderLayout.WEST);
                VBox t = new VBox();
                t.put(UI.wrapped(p.displayName, 14, true, Color.WHITE, 200));
                t.put(UI.wrapped("@" + p.username, 11, false, Theme.MUTED, 200));
                row.add(t, BorderLayout.CENTER);
                row.add(new JLabel(Icons.icon(Icons.T.CHEVRON, 16, Theme.MUTED)), BorderLayout.EAST);
                UI.clickable(row, () -> {
                    UserProfileDialog.show(d, p.id, onChange);
                    load[0].run();
                });
                list.put(row).gap(6);
            }
            list.revalidate();
            list.repaint();
        };
        load[0].run();
        RoundButton close = Modal.primary("Close");
        close.addActionListener(e -> d.dispose());
        body.put(Modal.buttons(close));
        Modal.open(d);
    }
}