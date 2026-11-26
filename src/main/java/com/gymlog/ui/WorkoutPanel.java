package com.gymlog.ui;

import com.gymlog.model.Exercise;
import com.gymlog.model.LastSet;
import com.gymlog.model.Routine;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutExercise;
import com.gymlog.model.WorkoutSet;
import com.gymlog.service.ExerciseService;
import com.gymlog.service.RoutineService;
import com.gymlog.service.WorkoutService;
import com.gymlog.util.TextFormat;
import com.gymlog.util.Units;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Workout tab: start an empty workout or a routine, then each exercise is a card with its own sets.
 * Exercises are added with a search box; a clock shows how long the workout has been going.
 */
public class WorkoutPanel extends JPanel {
    private final WorkoutService workoutService;
    private final ExerciseService exerciseService;
    private final RoutineService routineService;

    private final JLabel statusLabel = new JLabel(" ");
    private final JButton startButton = Ui.primary("Start Empty Workout");
    private final JButton routineButton = Ui.secondary("Start a Routine");
    private final JButton finishButton = Ui.primary("Finish");
    private final JButton discardButton = Ui.danger("Discard");
    private final RestTimer restTimer = new RestTimer();
    private final JPanel cards = new JPanel();              // the exercise cards, one under the other
    private final Timer clock = new Timer(1000, e -> showStatus());   // ticks on the Swing thread, no database work

    private Workout current;                                   // null when no workout is in progress
    private List<WorkoutExercise> shown = new ArrayList<>();
    private List<Exercise> activeExercises = new ArrayList<>();

    /** Everything this tab needs, loaded together in the background. */
    private record Data(Workout workout, List<WorkoutExercise> cards, List<Exercise> exercises) {
    }

    public WorkoutPanel(WorkoutService workoutService, ExerciseService exerciseService, RoutineService routineService) {
        this.workoutService = workoutService;
        this.exerciseService = exerciseService;
        this.routineService = routineService;
        Ui.page(this);

        cards.setLayout(new BoxLayout(cards, BoxLayout.Y_AXIS));
        cards.setOpaque(false);
        JPanel top = new JPanel(new BorderLayout());          // keeps the cards at the top of the scroll area
        top.setOpaque(false);
        top.add(cards, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(top);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.add(Ui.header("Workout", statusLabel, startButton, routineButton, finishButton, discardButton),
                BorderLayout.NORTH);
        header.add(restTimer, BorderLayout.SOUTH);           // the rest countdown, under the buttons
        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        startButton.addActionListener(e -> startEmpty());
        routineButton.addActionListener(e -> chooseRoutine());
        finishButton.addActionListener(e -> finishWorkout());
        discardButton.addActionListener(e -> discardWorkout());
        clock.start();
        showState();
    }

    /** Reloads the current workout, its exercise cards, and the active exercises from the database. */
    public void refresh() {
        BackgroundTask.run(this, null, () -> {
            Workout workout = workoutService.current();
            List<WorkoutExercise> list = workout == null ? List.of() : workoutService.exercisesOf(workout.getId());
            return new Data(workout, list, exerciseService.findActive());
        }, this::show, null);
    }

    private void show(Data data) {
        current = data.workout();
        shown = data.cards();
        activeExercises = data.exercises();
        cards.removeAll();
        if (current == null) {
            cards.add(emptyState());
        } else {
            for (WorkoutExercise card : shown) {
                addRow(exerciseCard(card));
            }
            JButton addExercise = Ui.secondary("+  Add Exercise");
            addExercise.addActionListener(e -> addExercise());
            JPanel row = Ui.row(addExercise);
            if (shown.isEmpty()) {
                row = Ui.row(addExercise, Ui.muted("Search the library and add your first exercise."));
            }
            addRow(row);
        }
        cards.revalidate();
        cards.repaint();
        showState();
    }

    private void addRow(JPanel row) {
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        cards.add(row);
        cards.add(Box.createVerticalStrut(16));
    }

    private JPanel emptyState() {
        JLabel title = new JLabel("No workout in progress");
        title.setFont(Theme.HEADING);
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 6));
        text.setOpaque(false);
        text.add(title);
        text.add(Ui.muted("Start an empty workout and add exercises as you go, or start one of your routines."));
        return Ui.card(null, null, text);
    }

    /** One exercise: its name and muscle, the routine target and last time, its sets, and the fields for the next set. */
    private JPanel exerciseCard(WorkoutExercise card) {
        Exercise exercise = card.exercise();
        List<WorkoutSet> sets = card.sets();

        ReadOnlyTableModel model = new ReadOnlyTableModel(new String[]{"#", "Reps", "Weight (kg)", "Volume"},
                new Class<?>[]{Integer.class, Integer.class, BigDecimal.class, BigDecimal.class});
        int number = 1;
        for (WorkoutSet set : sets) {
            model.addRow(new Object[]{number++, set.getReps(), set.getWeightKg(), set.volume()});
        }
        DataTable table = new DataTable(model);

        // the next set starts with the last values: this workout's last set, else the target, else last time
        JComboBox<Integer> reps = repsChoices();
        JTextField weight = new JTextField(6);
        weight.putClientProperty("JTextField.placeholderText", Units.label());
        LastSet last = card.last();
        if (!sets.isEmpty()) {
            WorkoutSet previous = sets.get(sets.size() - 1);
            reps.setSelectedItem(previous.getReps());
            weight.setText(TextFormat.weightInput(previous.getWeightKg()));
        } else if (card.target() != null) {
            reps.setSelectedItem(card.target().targetReps());
            weight.setText(last == null ? "" : TextFormat.weightInput(last.weightKg()));
        } else if (last != null) {
            reps.setSelectedItem(last.reps());
            weight.setText(TextFormat.weightInput(last.weightKg()));
        } else {
            reps.setSelectedItem(10);
        }

        JButton add = Ui.primary("Add Set");
        JButton edit = Ui.secondary("Edit Set");
        JButton removeSet = Ui.danger("Remove Set");
        JButton remove = Ui.danger("Remove Exercise");
        Runnable addSet = () -> {
            int workoutId = current.getId();
            String r = String.valueOf(reps.getSelectedItem());
            String w = weight.getText();
            Units.WeightUnit unit = Units.current();
            BackgroundTask.run(this, add, () -> {
                workoutService.addSet(workoutId, exercise, r, w, unit);
                return null;
            }, done -> {
                restTimer.start();                             // rest starts now
                refresh();
            }, this::refresh);
        };
        add.addActionListener(e -> addSet.run());
        weight.addActionListener(e -> addSet.run());           // Enter in the weight field also adds the set
        edit.addActionListener(e -> editSet(table, sets, exercise));
        removeSet.addActionListener(e -> removeSet(table, sets));
        remove.addActionListener(e -> removeExercise(exercise, sets.size()));

        JLabel name = new JLabel(exercise.getName());
        name.setFont(Theme.HEADING);
        JLabel muscle = Ui.muted(exercise.getMuscleGroup() + " / " + exercise.getMuscle());
        JPanel title = Ui.row(name, muscle);

        List<String> hints = new ArrayList<>();
        if (card.target() != null) {
            hints.add("Target " + card.target().targetSets() + " x " + card.target().targetReps()
                    + "  (" + sets.size() + " of " + card.target().targetSets() + " sets done)");
        }
        hints.add(last == null ? "No history for this exercise yet"
                : "Last time: " + TextFormat.weightWithUnit(last.weightKg()) + " x " + last.reps() + " (" + last.date() + ")");
        JLabel hint = Ui.muted(String.join("    ·    ", hints));

        JPanel head = new JPanel(new BorderLayout(0, 4));
        head.setOpaque(false);
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(title, BorderLayout.WEST);
        titleRow.add(Ui.row(remove), BorderLayout.EAST);
        head.add(titleRow, BorderLayout.NORTH);
        head.add(hint, BorderLayout.SOUTH);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(Ui.row(Ui.muted("Reps"), reps, Ui.muted("Weight (" + Units.label() + ")"), weight, add),
                BorderLayout.WEST);
        bottom.add(Ui.row(FlowLayout.RIGHT, edit, removeSet), BorderLayout.EAST);

        RoundedPanel box = new RoundedPanel(Theme.CARD);
        box.setLayout(new BorderLayout(0, 10));
        box.add(head, BorderLayout.NORTH);
        box.add(setList(table, sets.isEmpty()), BorderLayout.CENTER);
        box.add(bottom, BorderLayout.SOUTH);
        return box;
    }

    /**
     * The sets of one card at their full height (no scroll bar inside a card): the column titles and every row.
     * A card without sets shows a short hint instead.
     */
    private static JPanel setList(DataTable table, boolean empty) {
        JPanel list = new JPanel(new BorderLayout());
        list.setOpaque(false);
        list.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE));
        if (empty) {
            JLabel hint = Ui.muted("No sets yet. Pick the reps, type the weight, then click Add Set.");
            hint.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
            list.add(hint, BorderLayout.CENTER);
        } else {
            list.add(table.getTableHeader(), BorderLayout.NORTH);
            list.add(table, BorderLayout.CENTER);
        }
        return list;
    }

    /** A reps drop-down with 1 to 50 (BR-02), used on each card and in the Edit Set dialog. */
    private static JComboBox<Integer> repsChoices() {
        JComboBox<Integer> box = new JComboBox<>();
        for (int r = WorkoutService.MIN_REPS; r <= WorkoutService.MAX_REPS; r++) {
            box.addItem(r);
        }
        box.setMaximumRowCount(12);
        return box;
    }

    /** The clock line under the title: name, start time, running time, sets, and volume. Called every second. */
    private void showStatus() {
        if (current == null) {
            statusLabel.setText("No workout in progress.");
            return;
        }
        int setCount = shown.stream().mapToInt(c -> c.sets().size()).sum();
        BigDecimal volume = BigDecimal.ZERO;
        for (WorkoutExercise c : shown) {
            for (WorkoutSet s : c.sets()) {
                volume = volume.add(s.volume());
            }
        }
        String started = current.getStartedAt() == null ? "" :
                "started " + current.getStartedAt().format(DateTimeFormatter.ofPattern("HH:mm")) + "  ·  "
                        + TextFormat.clock(current.duration(LocalDateTime.now())) + "  ·  ";
        statusLabel.setText(current.getDisplayName() + "  ·  " + started + TextFormat.plural(setCount, "set")
                + "  ·  " + TextFormat.weightWithUnit(volume));
    }

    /** Turns the header buttons on or off depending on whether a workout is in progress. */
    private void showState() {
        boolean active = current != null;
        startButton.setVisible(!active);
        routineButton.setVisible(!active);
        finishButton.setVisible(active);
        discardButton.setVisible(active);
        restTimer.setVisible(active);
        if (!active) {
            restTimer.reset();
        }
        showStatus();
    }

    /** Starts an empty workout. Also called from the Home screen. */
    public void startEmpty() {
        BackgroundTask.run(this, startButton, workoutService::start, workout -> refresh(), this::refresh);
    }

    /** Asks which routine to start (the list is loaded in the background first). */
    private void chooseRoutine() {
        BackgroundTask.run(this, routineButton, routineService::findAll, routines -> {
            if (routines.isEmpty()) {
                JOptionPane.showMessageDialog(this, "You have no routines yet. Create one on the Routines screen.");
                return;
            }
            JComboBox<Routine> box = new JComboBox<>(routines.toArray(new Routine[0]));
            int answer = JOptionPane.showConfirmDialog(this, Ui.row(Ui.muted("Routine"), box), "Start a Routine",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer == JOptionPane.OK_OPTION && box.getSelectedItem() != null) {
                startRoutine(((Routine) box.getSelectedItem()).id());
            }
        }, null);
    }

    /** Starts a routine's workout. Also called from the Home and Routines screens. */
    public void startRoutine(int routineId) {
        BackgroundTask.run(this, null, () -> workoutService.startRoutine(routineId), workout -> refresh(), this::refresh);
    }

    private void addExercise() {
        if (current == null) {
            return;
        }
        Exercise picked = ExercisePicker.pick(this, "Add Exercise", activeExercises);
        if (picked == null) {
            return;
        }
        int workoutId = current.getId();
        BackgroundTask.run(this, null, () -> {
            workoutService.addExercise(workoutId, picked);
            return null;
        }, done -> refresh(), this::refresh);
    }

    private void removeExercise(Exercise exercise, int setCount) {
        String question = setCount == 0 ? "Remove " + exercise.getName() + " from this workout?"
                : "Remove " + exercise.getName() + " and its " + TextFormat.plural(setCount, "set") + "?";
        if (JOptionPane.showConfirmDialog(this, question, "Remove Exercise", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) {
            return;
        }
        int workoutId = current.getId();
        BackgroundTask.run(this, null, () -> {
            workoutService.removeExercise(workoutId, exercise.getId());
            return null;
        }, done -> refresh(), this::refresh);
    }

    private void removeSet(DataTable table, List<WorkoutSet> sets) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a set first.");
            return;
        }
        int workoutId = current.getId();
        int setId = sets.get(row).getId();
        BackgroundTask.run(this, null, () -> {
            workoutService.removeSet(workoutId, setId);
            return null;
        }, done -> refresh(), this::refresh);
    }

    /** Opens a small dialog with the selected set's reps and weight, then saves the changes. */
    private void editSet(DataTable table, List<WorkoutSet> sets, Exercise exercise) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a set first.");
            return;
        }
        WorkoutSet set = sets.get(row);
        JComboBox<Integer> editReps = repsChoices();
        editReps.setSelectedItem(set.getReps());               // pre-filled with the current values
        JTextField editWeight = new JTextField(TextFormat.weightInput(set.getWeightKg()), 6);
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Reps:"));
        form.add(editReps);
        form.add(new JLabel("Weight (" + Units.label() + "):"));
        form.add(editWeight);

        int answer = JOptionPane.showConfirmDialog(this, form, "Edit Set " + (row + 1) + " - " + exercise.getName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        int workoutId = current.getId();
        int setId = set.getId();
        String reps = String.valueOf(editReps.getSelectedItem());
        String weight = editWeight.getText();
        Units.WeightUnit unit = Units.current();
        BackgroundTask.run(this, null, () -> {
            workoutService.editSet(workoutId, setId, reps, weight, unit);
            return null;
        }, done -> refresh(), this::refresh);
    }

    private void finishWorkout() {
        int setCount = shown.stream().mapToInt(c -> c.sets().size()).sum();
        int answer = JOptionPane.showConfirmDialog(this,
                "Finish this workout with " + TextFormat.plural(setCount, "set") + "? The sets can no longer be changed.",
                "Finish Workout", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        int workoutId = current.getId();
        BackgroundTask.run(this, finishButton, () -> {
            workoutService.finish(workoutId);
            return workoutService.summary(workoutId);
        }, summary -> {
            refresh();
            SummaryView.show(this, summary, "Workout complete");
        }, this::refresh);
    }

    private void discardWorkout() {
        int setCount = shown.stream().mapToInt(c -> c.sets().size()).sum();
        String question = setCount == 0 ? "Discard this empty workout?"
                : "Discard this workout and its " + TextFormat.plural(setCount, "set") + "?";
        int answer = JOptionPane.showConfirmDialog(this, question, "Discard Workout",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        int workoutId = current.getId();
        BackgroundTask.run(this, discardButton, () -> {
            workoutService.discard(workoutId);
            return null;
        }, done -> refresh(), this::refresh);
    }
}
