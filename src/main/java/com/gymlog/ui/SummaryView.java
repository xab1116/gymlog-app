package com.gymlog.ui;

import com.gymlog.model.WorkoutSummary;
import com.gymlog.util.TextFormat;
import com.gymlog.util.Units;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

/** The workout summary: duration, sets, volume, and the muscle split (share of sets per muscle group). */
public final class SummaryView {
    private SummaryView() {
    }

    /** The pop-up shown after Finish (and when a finished workout is opened from History or Home). */
    public static void show(Component parent, WorkoutSummary s, String title) {
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.add(stat("Duration", TextFormat.duration(s.duration())));
        stats.add(stat("Sets", String.valueOf(s.sets())));
        stats.add(stat("Volume (" + Units.label() + ")", TextFormat.weight(s.volume())));

        JLabel heading = new JLabel("Muscle split");
        heading.setFont(Theme.HEADING);

        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.add(stats, BorderLayout.NORTH);
        JPanel split = new JPanel(new BorderLayout(0, 8));
        split.add(heading, BorderLayout.NORTH);
        split.add(splitBars(s.split()), BorderLayout.CENTER);
        panel.add(split, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(460, panel.getPreferredSize().height));

        JOptionPane.showMessageDialog(parent, panel,
                title + ": " + s.workout().getDisplayName() + " (" + s.workout().getDate() + ")",
                JOptionPane.PLAIN_MESSAGE);
    }

    /** One bar per muscle group: "Chest  [#####     ] 45%  6 sets". Also used on the Home screen. */
    public static JPanel splitBars(List<WorkoutSummary.MuscleShare> shares) {
        JPanel bars = new JPanel(new GridLayout(0, 1, 0, 6));
        bars.setOpaque(false);
        if (shares.isEmpty()) {
            bars.add(Ui.muted("No sets logged."));
        }
        for (WorkoutSummary.MuscleShare share : shares) {
            JLabel name = new JLabel(share.group());
            name.setPreferredSize(new Dimension(80, 20));
            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue(share.percent());
            bar.setForeground(Theme.ACCENT);
            bar.setStringPainted(false);
            JLabel detail = Ui.muted(share.percent() + "%  ·  " + TextFormat.plural(share.sets(), "set"));
            detail.setPreferredSize(new Dimension(110, 20));

            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            row.add(name, BorderLayout.WEST);
            row.add(bar, BorderLayout.CENTER);
            row.add(detail, BorderLayout.EAST);
            bars.add(row);
        }
        return bars;
    }

    private static JPanel stat(String title, String value) {
        JLabel v = new JLabel(value, JLabel.CENTER);
        v.setFont(Theme.TITLE.deriveFont(20f));
        JLabel t = Ui.muted(title);
        t.setHorizontalAlignment(JLabel.CENTER);
        JPanel box = new JPanel(new BorderLayout(0, 4));
        box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE),
                BorderFactory.createEmptyBorder(10, 8, 10, 8)));
        box.add(v, BorderLayout.CENTER);
        box.add(t, BorderLayout.SOUTH);
        return box;
    }
}
