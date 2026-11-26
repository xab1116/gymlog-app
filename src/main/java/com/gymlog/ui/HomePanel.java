package com.gymlog.ui;

import com.gymlog.model.Routine;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSummary;
import com.gymlog.service.RoutineService;
import com.gymlog.service.WorkoutService;
import com.gymlog.util.TextFormat;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Home tab, the first screen: start or continue a workout, start a routine, this week, and the last workout. */
public class HomePanel extends JPanel {
    private final WorkoutService workoutService;
    private final RoutineService routineService;

    private final JLabel quickTitle = new JLabel(" ");
    private final JLabel quickText = Ui.muted(" ");
    private final JButton startEmpty = Ui.primary("Start Empty Workout");
    private final JButton continueButton = Ui.primary("Continue Workout");
    private final JLabel weekCount = new JLabel("-");
    private final JLabel lastTitle = new JLabel(" ");
    private final JLabel lastText = Ui.muted(" ");
    private final JPanel lastBars = new JPanel(new BorderLayout());
    private final ReadOnlyTableModel routineModel = new ReadOnlyTableModel(new String[]{"Routine", "Exercises"},
            new Class<?>[]{String.class, Integer.class});
    private final DataTable routineTable = new DataTable(routineModel);
    private List<Routine> routines = new ArrayList<>();

    private record Data(Workout current, List<Routine> routines, WorkoutSummary last, int weekCount) {
    }

    /**
     * @param navigate     opens a screen by name ("Workout", "Routines", "Dashboard")
     * @param onStartEmpty starts an empty workout and opens the Workout screen
     * @param startRoutine starts a routine's workout and opens the Workout screen
     */
    public HomePanel(WorkoutService workoutService, RoutineService routineService, Consumer<String> navigate,
                     Runnable onStartEmpty, IntConsumer startRoutine) {
        this.workoutService = workoutService;
        this.routineService = routineService;
        Ui.page(this);

        quickTitle.setFont(Theme.HEADING);
        lastTitle.setFont(Theme.HEADING);
        weekCount.setFont(Theme.BIG_NUMBER);
        lastBars.setOpaque(false);
        routineTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        routineTable.setEmptyMessage("No routines yet. Create one on the Routines screen.");

        JPanel quick = new JPanel(new BorderLayout(0, 14));
        quick.setOpaque(false);
        JPanel quickTexts = new JPanel(new GridLayout(2, 1, 0, 4));
        quickTexts.setOpaque(false);
        quickTexts.add(quickTitle);
        quickTexts.add(quickText);
        quick.add(quickTexts, BorderLayout.NORTH);
        quick.add(Ui.row(startEmpty, continueButton), BorderLayout.SOUTH);

        JButton dashboard = Ui.secondary("Open Dashboard");
        JPanel week = new JPanel(new BorderLayout(0, 8));
        week.setOpaque(false);
        week.add(Ui.row(weekCount, Ui.muted("completed workouts this week")), BorderLayout.NORTH);
        week.add(Ui.row(dashboard), BorderLayout.SOUTH);

        JButton startRoutineButton = Ui.primary("Start Routine");
        JButton manage = Ui.secondary("Manage Routines");
        JPanel routinesBox = new JPanel(new BorderLayout(0, 12));
        routinesBox.setOpaque(false);
        routinesBox.add(Ui.scroll(routineTable), BorderLayout.CENTER);
        routinesBox.add(Ui.row(startRoutineButton, manage), BorderLayout.SOUTH);

        JPanel last = new JPanel(new BorderLayout(0, 12));
        last.setOpaque(false);
        JPanel lastTexts = new JPanel(new GridLayout(2, 1, 0, 4));
        lastTexts.setOpaque(false);
        lastTexts.add(lastTitle);
        lastTexts.add(lastText);
        last.add(lastTexts, BorderLayout.NORTH);
        last.add(lastBars, BorderLayout.CENTER);

        JPanel row1 = new JPanel(new GridLayout(1, 2, 20, 0));
        row1.setOpaque(false);
        row1.add(Ui.card("Quick start", null, quick));
        row1.add(Ui.card("This week", null, week));
        JPanel row2 = new JPanel(new GridLayout(1, 2, 20, 0));
        row2.setOpaque(false);
        row2.add(Ui.card("Your routines", null, routinesBox));
        row2.add(Ui.card("Last workout", null, last));

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.add(row1, BorderLayout.NORTH);
        body.add(row2, BorderLayout.CENTER);

        JLabel date = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)));
        add(Ui.header("Home", date), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        startEmpty.addActionListener(e -> onStartEmpty.run());
        continueButton.addActionListener(e -> navigate.accept("Workout"));
        dashboard.addActionListener(e -> navigate.accept("Dashboard"));
        manage.addActionListener(e -> navigate.accept("Routines"));
        startRoutineButton.addActionListener(e -> {
            int row = routineTable.getSelectedRow();
            if (row < 0 || row >= routines.size()) {
                JOptionPane.showMessageDialog(this, "Select a routine first.");
                return;
            }
            startRoutine.accept(routines.get(row).id());
        });
    }

    public void refresh() {
        BackgroundTask.run(this, null, () -> {
            Workout last = workoutService.lastCompleted();
            int week = 0;
            for (int count : workoutService.completedPerDayThisWeek()) {
                week += count;
            }
            return new Data(workoutService.current(), routineService.findAll(),
                    last == null ? null : workoutService.summary(last.getId()), week);
        }, this::show, null);
    }

    private void show(Data data) {
        Workout current = data.current();
        startEmpty.setVisible(current == null);
        continueButton.setVisible(current != null);
        if (current == null) {
            quickTitle.setText(greetingFor(LocalTime.now()) + ", ready to train?");
            quickText.setText("Start an empty workout and add exercises as you go, or pick a routine below.");
        } else {
            quickTitle.setText("Workout in progress: " + current.getDisplayName());
            quickText.setText((current.getStartedAt() == null ? "" : "Started "
                    + current.getStartedAt().format(DateTimeFormatter.ofPattern("HH:mm")) + ", running for "
                    + TextFormat.duration(current.duration(LocalDateTime.now())) + ".  ")
                    + TextFormat.plural(current.getSetCount(), "set") + " logged so far.");
        }
        weekCount.setText(String.valueOf(data.weekCount()));

        routines = data.routines();
        routineModel.setRowCount(0);
        for (Routine r : routines) {
            routineModel.addRow(new Object[]{r.name(), r.items().size()});
        }
        if (!routines.isEmpty()) {
            routineTable.setRowSelectionInterval(0, 0);
        }

        lastBars.removeAll();
        WorkoutSummary last = data.last();
        if (last == null) {
            lastTitle.setText("No completed workouts yet");
            lastText.setText("Your last workout and its muscle split will show here.");
        } else {
            lastTitle.setText(last.workout().getDisplayName() + "  ·  " + TextFormat.relativeDate(
                    last.workout().getDate(), LocalDate.now()));
            String took = last.duration() == null ? "" : TextFormat.duration(last.duration()) + "  ·  ";
            lastText.setText(took + TextFormat.plural(last.sets(), "set") + "  ·  " + TextFormat.weightWithUnit(last.volume()));
            lastBars.add(SummaryView.splitBars(last.split()), BorderLayout.NORTH);
        }
        lastBars.revalidate();
        lastBars.repaint();
    }

    private static String greetingFor(LocalTime time) {
        if (time.getHour() < 12) {
            return "Good morning";
        }
        return time.getHour() < 18 ? "Good afternoon" : "Good evening";
    }
}
