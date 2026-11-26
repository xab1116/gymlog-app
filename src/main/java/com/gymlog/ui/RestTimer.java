package com.gymlog.ui;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.util.prefs.Preferences;

/**
 * The rest timer on the Workout screen: it starts counting down after every Add Set and beeps when the rest is over.
 * It runs on a Swing Timer (on the Swing thread, no database work). The chosen rest length is remembered.
 */
public class RestTimer extends JPanel {
    private static final int[] SECONDS = {30, 60, 90, 120, 180, 300};
    private static final String KEY = "restSeconds";

    private final JLabel label = new JLabel();
    private final JComboBox<String> length = new JComboBox<>();
    private final JButton plus = Ui.secondary("+15 s");
    private final JButton skip = Ui.secondary("Skip");
    private final Timer tick = new Timer(1000, e -> tick());
    private int remaining;

    public RestTimer() {
        super(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        setOpaque(false);
        for (int s : SECONDS) {
            length.addItem(clock(s));
        }
        length.setSelectedItem(clock(saved()));
        length.setToolTipText("Rest length after each set");
        length.addActionListener(e -> save(SECONDS[length.getSelectedIndex()]));
        label.setFont(label.getFont().deriveFont(Font.BOLD, 15f));
        plus.addActionListener(e -> {
            remaining += 15;
            showRemaining();
        });
        skip.addActionListener(e -> reset());
        add(label);
        add(plus);
        add(skip);
        add(Ui.muted("Rest"));
        add(length);
        reset();
    }

    /** Starts (or restarts) the countdown with the chosen rest length. Called after a set is added. */
    public void start() {
        remaining = SECONDS[length.getSelectedIndex()];
        tick.restart();
        showRemaining();
    }

    /** Stops the countdown, e.g. when the workout is finished or discarded. */
    public void reset() {
        tick.stop();
        remaining = 0;
        label.setText("Rest timer starts after each set");
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 13f));
        label.setForeground(Theme.MUTED_TEXT);
        plus.setVisible(false);
        skip.setVisible(false);
    }

    private void tick() {
        remaining--;
        if (remaining <= 0) {
            tick.stop();
            Toolkit.getDefaultToolkit().beep();               // the rest is over
            label.setText("Rest over, next set!");
            label.setForeground(Theme.ACCENT);
            plus.setVisible(false);
            skip.setVisible(false);
            return;
        }
        showRemaining();
    }

    private void showRemaining() {
        label.setFont(label.getFont().deriveFont(Font.BOLD, 15f));
        label.setForeground(remaining <= 10 ? Theme.DANGER : Theme.TEXT);   // the last 10 seconds turn red
        label.setText("Rest " + clock(remaining));
        plus.setVisible(true);
        skip.setVisible(true);
    }

    private static String clock(int seconds) {
        return seconds / 60 + ":" + String.format("%02d", seconds % 60);
    }

    private static int saved() {
        try {
            int s = Preferences.userNodeForPackage(RestTimer.class).getInt(KEY, 90);
            for (int option : SECONDS) {
                if (option == s) {
                    return s;
                }
            }
        } catch (RuntimeException e) {
            // no preference storage: use the default
        }
        return 90;
    }

    private static void save(int seconds) {
        try {
            Preferences.userNodeForPackage(RestTimer.class).putInt(KEY, seconds);
        } catch (RuntimeException e) {
            // the choice still holds until the app closes
        }
    }
}
