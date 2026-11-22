package com.gymlog.ui;

import com.gymlog.model.Exercise;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;
import com.gymlog.service.ExerciseService;
import com.gymlog.service.WorkoutService;
import com.gymlog.util.TextFormat;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Workout tab: start a workout, log sets one by one, then finish or discard it. */
public class WorkoutPanel extends JPanel {
    private final WorkoutService workoutService;
    private final ExerciseService exerciseService;

    private final JLabel statusLabel = new JLabel();
    private final JButton startButton = new JButton("Start Workout");
    private final JButton finishButton = new JButton("Finish Workout");
    private final JButton discardButton = new JButton("Discard Workout");

    private final JComboBox<Exercise> exerciseBox = new JComboBox<>();
    private final JComboBox<Integer> repsBox = new JComboBox<>();
    private final JTextField weightField = new JTextField(6);
    private final JButton addSetButton = new JButton("Add Set");
    private final JButton removeSetButton = new JButton("Remove Set");

    private final ReadOnlyTableModel model = new ReadOnlyTableModel(
            new String[]{"#", "Exercise", "Muscle group", "Reps", "Weight (kg)", "Volume"},
            new Class<?>[]{Integer.class, String.class, String.class, Integer.class,
                    BigDecimal.class, BigDecimal.class});
    private final DataTable table = new DataTable(model);
    private final JLabel totalLabel = new JLabel();

    private Workout current;                                   // null when no workout is in progress
    private List<WorkoutSet> shown = new ArrayList<>();

    /** Everything this tab needs, loaded together in the background. */
    private record Data(Workout workout, List<WorkoutSet> sets, List<Exercise> exercises) {
    }

    public WorkoutPanel(WorkoutService workoutService, ExerciseService exerciseService) {
        this.workoutService = workoutService;
        this.exerciseService = exerciseService;
        setLayout(new BorderLayout(5, 5));

        // Buttons first and the label last: when the label text changes, the buttons do not move.
        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusRow.add(startButton);
        statusRow.add(finishButton);
        statusRow.add(discardButton);
        statusRow.add(statusLabel);

        // A 50-character name would make the drop-down very wide and push Add Set off the screen.
        // The prototype fixes the width to a normal name; a long name ends in "..." and the tooltip shows all of it.
        exerciseBox.setPrototypeDisplayValue(new Exercise(0, "Incline Dumbbell Press", "Shoulders", true));
        exerciseBox.addActionListener(e -> {
            Object selected = exerciseBox.getSelectedItem();
            exerciseBox.setToolTipText(selected == null ? null : selected.toString());
        });

        // Reps drop-down: only 1 to 50 can be picked (BR-02). The numbers come from the service,
        // so the drop-down and the rule can never disagree. The service still checks the value too.
        for (int r = WorkoutService.MIN_REPS; r <= WorkoutService.MAX_REPS; r++) {
            repsBox.addItem(r);
        }
        repsBox.setSelectedItem(10);                           // a common starting point
        repsBox.setMaximumRowCount(12);                        // show 12 numbers at a time, then scroll

        JPanel setRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        setRow.setBorder(BorderFactory.createTitledBorder("Log a set"));
        setRow.add(new JLabel("Exercise:"));
        setRow.add(exerciseBox);
        setRow.add(new JLabel("Reps:"));
        setRow.add(repsBox);
        setRow.add(new JLabel("Weight (kg):"));
        setRow.add(weightField);
        setRow.add(addSetButton);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(statusRow);
        top.add(setRow);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(removeSetButton);
        bottom.add(totalLabel);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        startButton.addActionListener(e -> startWorkout());
        finishButton.addActionListener(e -> finishWorkout());
        discardButton.addActionListener(e -> discardWorkout());
        addSetButton.addActionListener(e -> addSet());
        weightField.addActionListener(e -> addSet());         // Enter in the weight field also adds the set
        removeSetButton.addActionListener(e -> removeSet());

        showState();
    }

    /** Reloads the current workout, its sets, and the active exercises from the database. */
    public void refresh() {
        BackgroundTask.run(this, null, () -> {
            Workout workout = workoutService.current();
            List<WorkoutSet> sets = workout == null ? List.of() : workoutService.findSets(workout.getId());
            return new Data(workout, sets, exerciseService.findActive());
        }, this::show, null);
    }

    private void show(Data data) {
        Exercise selected = (Exercise) exerciseBox.getSelectedItem();
        exerciseBox.removeAllItems();
        data.exercises().forEach(exerciseBox::addItem);
        if (selected != null) {                                // keep the same exercise selected
            for (Exercise e : data.exercises()) {
                if (e.getId() == selected.getId()) {
                    exerciseBox.setSelectedItem(e);
                }
            }
        }

        current = data.workout();
        shown = data.sets();
        model.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        int number = 1;
        for (WorkoutSet set : shown) {
            model.addRow(new Object[]{number++, set.getExercise().getName(), set.getExercise().getMuscleGroup(),
                    set.getReps(), set.getWeightKg(), set.volume()});
            total = total.add(set.volume());
        }
        totalLabel.setText("Total volume: " + TextFormat.kg(total) + " kg   "
                + TextFormat.plural(shown.size(), "set") + " logged (max " + WorkoutService.MAX_SETS + ")");

        if (current == null) {                                 // empty states for the sets table
            table.setEmptyMessage("No workout in progress. Click Start Workout to begin.");
        } else if (data.exercises().isEmpty()) {
            table.setEmptyMessage("No active exercises. Add one on the Exercises screen first.");
        } else {
            table.setEmptyMessage("No sets yet. Choose an exercise and reps, enter the weight, then click Add Set.");
        }
        showState();
    }

    /** Turns buttons on or off depending on whether a workout is in progress. */
    private void showState() {
        boolean active = current != null;
        statusLabel.setText(active
                ? "Workout #" + current.getId() + " started " + current.getDate() + " (in progress)"
                : "No workout in progress.");
        startButton.setEnabled(!active);
        finishButton.setEnabled(active);
        discardButton.setEnabled(active);
        addSetButton.setEnabled(active);
        removeSetButton.setEnabled(active);
        exerciseBox.setEnabled(active);
        repsBox.setEnabled(active);
        weightField.setEnabled(active);
    }

    private void startWorkout() {
        BackgroundTask.run(this, startButton, workoutService::start, workout -> refresh(), this::refresh);
    }

    private void addSet() {
        if (current == null || !addSetButton.isEnabled()) {   // ignore Enter while a save is running
            return;
        }
        int workoutId = current.getId();
        Exercise exercise = (Exercise) exerciseBox.getSelectedItem();
        String reps = String.valueOf(repsBox.getSelectedItem());   // the service takes text, like the weight
        String weight = weightField.getText();
        BackgroundTask.run(this, addSetButton, () -> {
            workoutService.addSet(workoutId, exercise, reps, weight);
            return null;
        }, done -> refresh(), this::refresh);                  // reps and weight stay as they are for the next set
    }

    private void removeSet() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a set first.");
            return;
        }
        int workoutId = current.getId();
        int setId = shown.get(row).getId();
        BackgroundTask.run(this, removeSetButton, () -> {
            workoutService.removeSet(workoutId, setId);
            return null;
        }, done -> refresh(), this::refresh);
    }

    private void finishWorkout() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Finish this workout with " + TextFormat.plural(shown.size(), "set")
                        + "? The sets can no longer be changed.", "Finish Workout",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        int workoutId = current.getId();
        BackgroundTask.run(this, finishButton, () -> {
            workoutService.finish(workoutId);
            return null;
        }, done -> {
            JOptionPane.showMessageDialog(this, "Workout #" + workoutId + " saved to History.");
            refresh();
        }, this::refresh);
    }

    private void discardWorkout() {
        String question = shown.isEmpty()
                ? "Discard this empty workout?"
                : "Discard this workout and its " + TextFormat.plural(shown.size(), "set") + "?";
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
