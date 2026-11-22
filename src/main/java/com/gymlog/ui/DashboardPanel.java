package com.gymlog.ui;

import com.gymlog.model.DashboardStats;
import com.gymlog.service.WorkoutService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

/** Dashboard tab: four totals for completed workouts. */
public class DashboardPanel extends JPanel {
    private final WorkoutService service;

    private final JLabel workoutsLabel = bigNumber();
    private final JLabel setsLabel = bigNumber();
    private final JLabel repsLabel = bigNumber();
    private final JLabel kgLabel = bigNumber();

    public DashboardPanel(WorkoutService service) {
        this.service = service;
        setLayout(new BorderLayout(5, 5));

        JPanel cards = new JPanel(new GridLayout(2, 2, 10, 10));
        cards.add(card("Completed workouts", workoutsLabel));
        cards.add(card("Total sets", setsLabel));
        cards.add(card("Total reps", repsLabel));
        cards.add(card("Total kg lifted", kgLabel));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        top.add(refreshButton);

        add(top, BorderLayout.NORTH);
        add(cards, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> refresh());
    }

    /** Reloads the four totals from the database. */
    public void refresh() {
        BackgroundTask.run(this, null, service::dashboardStats, this::show, null);
    }

    private void show(DashboardStats stats) {
        workoutsLabel.setText(String.format("%,d", stats.getWorkouts()));      // 1580 -> "1,580"
        setsLabel.setText(String.format("%,d", stats.getSets()));
        repsLabel.setText(String.format("%,d", stats.getReps()));
        kgLabel.setText(String.format("%,.0f", stats.getKgLifted()));         // rounded to whole kg
    }

    /** One card: a titled border around a big number. */
    private static JPanel card(String title, JLabel number) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createTitledBorder(title));
        card.add(number, BorderLayout.CENTER);
        return card;
    }

    private static JLabel bigNumber() {
        JLabel label = new JLabel("-", SwingConstants.CENTER);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
        return label;
    }
}
