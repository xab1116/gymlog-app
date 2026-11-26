package com.gymlog.ui;

import com.gymlog.model.DashboardStats;
import com.gymlog.service.WorkoutService;
import com.gymlog.util.TextFormat;
import com.gymlog.util.Units;

import javax.swing.Box;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.Map;

/** Dashboard screen: four stat cards, this week's bar chart, and the yearly workout calendar. */
public class DashboardPanel extends JPanel {
    private final WorkoutService service;

    private final StatCard workoutsCard = new StatCard("Completed workouts");
    private final StatCard setsCard = new StatCard("Total sets");
    private final StatCard repsCard = new StatCard("Total reps");
    private final StatCard kgCard = new StatCard("Total volume (kg)");
    private final WeekBarChart weekChart = new WeekBarChart();
    private final YearCalendar calendar = new YearCalendar();
    private final JComboBox<Integer> yearBox = new JComboBox<>();
    private final JLabel yearSummary = new JLabel();

    /** Everything the dashboard shows, loaded together in the background. */
    private record Data(DashboardStats stats, int[] week, int year, Map<LocalDate, Integer> yearCounts) {
    }

    public DashboardPanel(WorkoutService service) {
        this.service = service;
        Ui.page(this);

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

        yearSummary.setFont(Theme.BODY);
        yearSummary.setForeground(Theme.MUTED_TEXT);
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleRow.setOpaque(false);
        titleRow.add(heading("Workout calendar", Theme.TEXT));
        titleRow.add(Box.createHorizontalStrut(16));
        titleRow.add(yearSummary);

        JPanel calendarHeader = new JPanel(new BorderLayout());
        calendarHeader.setOpaque(false);
        calendarHeader.add(titleRow, BorderLayout.WEST);
        calendarHeader.add(yearRow, BorderLayout.EAST);

        RoundedPanel calendarBox = new RoundedPanel(Theme.CARD);
        calendarBox.setLayout(new BorderLayout(0, 12));
        calendarBox.add(calendarHeader, BorderLayout.NORTH);
        calendarBox.add(calendar, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(20, 20));
        body.setOpaque(false);
        body.add(top, BorderLayout.CENTER);
        body.add(calendarBox, BorderLayout.SOUTH);

        add(Ui.header("Dashboard", new JLabel("Your completed workouts at a glance")), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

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
                counts -> showCalendar(year, counts), null);
    }

    private void show(Data data) {
        DashboardStats stats = data.stats();
        // shortNumber keeps big totals inside the card ("29.0M"); the tooltip shows the exact value
        workoutsCard.setValue(TextFormat.shortNumber(stats.getWorkouts()),
                TextFormat.plural(stats.getWorkouts(), "completed workout"));
        setsCard.setValue(TextFormat.shortNumber(stats.getSets()), TextFormat.plural(stats.getSets(), "set"));
        repsCard.setValue(TextFormat.shortNumber(stats.getReps()), TextFormat.plural(stats.getReps(), "rep"));
        kgCard.setTitle("Total volume (" + Units.label() + ")");
        kgCard.setValue(TextFormat.shortNumber(Units.fromKg(stats.getKgLifted(), Units.current()).longValue()),
                TextFormat.weightWithUnit(stats.getKgLifted()));                    // whole kg or lb
        weekChart.setCounts(data.week());
        showCalendar(data.year(), data.yearCounts());
    }

    private void showCalendar(int year, Map<LocalDate, Integer> counts) {
        calendar.setData(year, counts);
        int total = 0;
        for (int count : counts.values()) {
            total += count;
        }
        yearSummary.setText(total == 0                       // empty state for the calendar
                ? "No completed workouts in " + year
                : TextFormat.plural(total, "completed workout") + " in " + year);
    }

    private static JLabel heading(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.HEADING);
        label.setForeground(color);
        return label;
    }
}
