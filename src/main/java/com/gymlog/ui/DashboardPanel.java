package com.gymlog.ui;

import com.gymlog.model.DashboardStats;
import com.gymlog.service.WorkoutService;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.Map;

/** Dashboard screen: four stat cards, this week's bar chart, and the yearly workout calendar. */
public class DashboardPanel extends JPanel {
    private final WorkoutService service;

    private final StatCard workoutsCard = new StatCard("Completed workouts", Theme.CREAM, Theme.TEXT);
    private final StatCard setsCard = new StatCard("Total sets", Theme.LAVENDER, Theme.TEXT);
    private final StatCard repsCard = new StatCard("Total reps", Theme.SLATE, Color.WHITE);
    private final StatCard kgCard = new StatCard("Total kg lifted", Theme.TEAL, Color.WHITE);
    private final WeekBarChart weekChart = new WeekBarChart();
    private final YearCalendar calendar = new YearCalendar();
    private final JComboBox<Integer> yearBox = new JComboBox<>();

    /** Everything the dashboard shows, loaded together in the background. */
    private record Data(DashboardStats stats, int[] week, int year, Map<LocalDate, Integer> yearCounts) {
    }

    public DashboardPanel(WorkoutService service) {
        this.service = service;
        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // top left: the 4 cards in a 2 x 2 grid
        JPanel cards = new JPanel(new GridLayout(2, 2, 16, 16));
        cards.setOpaque(false);
        cards.add(workoutsCard);
        cards.add(setsCard);
        cards.add(repsCard);
        cards.add(kgCard);

        // top right: the bar chart in a white box
        RoundedPanel chartBox = new RoundedPanel(Theme.CARD);
        chartBox.setLayout(new BorderLayout(0, 10));
        chartBox.add(heading("Completed workouts this week", Theme.TEXT), BorderLayout.NORTH);
        chartBox.add(weekChart, BorderLayout.CENTER);

        JPanel top = new JPanel(new GridLayout(1, 2, 20, 20));
        top.setOpaque(false);
        top.add(cards);
        top.add(chartBox);

        // bottom: the calendar with a year dropdown
        int thisYear = LocalDate.now().getYear();
        for (int y = thisYear; y > thisYear - 5; y--) {    // this year and the 4 before it
            yearBox.addItem(y);
        }
        JPanel yearRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        yearRow.setOpaque(false);
        yearRow.add(new JLabel("Select a year:"));
        yearRow.add(yearBox);

        JPanel calendarHeader = new JPanel(new BorderLayout());
        calendarHeader.setOpaque(false);
        calendarHeader.add(heading("Workout calendar", Theme.ORANGE), BorderLayout.WEST);
        calendarHeader.add(yearRow, BorderLayout.EAST);

        RoundedPanel calendarBox = new RoundedPanel(Theme.CARD);
        calendarBox.setLayout(new BorderLayout(0, 12));
        calendarBox.add(calendarHeader, BorderLayout.NORTH);
        calendarBox.add(calendar, BorderLayout.CENTER);

        add(top, BorderLayout.CENTER);
        add(calendarBox, BorderLayout.SOUTH);

        yearBox.addActionListener(e -> loadYear());
    }

    /** Reloads the cards, the chart, and the calendar. Called whenever the Dashboard screen opens. */
    public void refresh() {
        int year = (Integer) yearBox.getSelectedItem();
        BackgroundTask.run(this, null,
                () -> new Data(service.dashboardStats(), service.completedPerDayThisWeek(),
                        year, service.completedPerDayInYear(year)),
                this::show, null);
    }

    /** Only the calendar changes when another year is picked. */
    private void loadYear() {
        int year = (Integer) yearBox.getSelectedItem();
        BackgroundTask.run(this, null, () -> service.completedPerDayInYear(year),
                counts -> calendar.setData(year, counts), null);
    }

    private void show(Data data) {
        DashboardStats stats = data.stats();
        workoutsCard.setValue(String.format("%,d", stats.getWorkouts()));      // 1580 -> "1,580"
        setsCard.setValue(String.format("%,d", stats.getSets()));
        repsCard.setValue(String.format("%,d", stats.getReps()));
        kgCard.setValue(String.format("%,.0f", stats.getKgLifted()));         // rounded to whole kg
        weekChart.setCounts(data.week());
        calendar.setData(data.year(), data.yearCounts());
    }

    private static JLabel heading(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.HEADING);
        label.setForeground(color);
        return label;
    }
}
