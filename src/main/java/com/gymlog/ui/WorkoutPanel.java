package com.gymlog.ui;

import com.gymlog.model.Exercise;
import com.gymlog.model.Muscle;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;
import com.gymlog.service.ExerciseService;
import com.gymlog.service.WorkoutService;
import com.gymlog.util.TextFormat;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Workout tab: start a workout, log sets one by one, then finish or discard it. */
public class WorkoutPanel extends JPanel {
    private final WorkoutService workoutService;
    private final ExerciseService exerciseService;

    private final JLabel statusLabel = new JLabel();
    private final JButton startButton = Ui.primary("Start Workout");
    private final JButton finishButton = Ui.primary("Finish Workout");
    private final JButton discardButton = Ui.danger("Discard Workout");

    private final JComboBox<String> groupFilter = new JComboBox<>(new String[]{"All groups"});
    private final JComboBox<Exercise> exerciseBox = new JComboBox<>();
    private final JComboBox<Integer> repsBox = repsChoices();
    private final JTextField weightField = new JTextField(6);
    private final JButton addSetButton = Ui.primary("Add Set");
    private final JLabel lastTimeLabel = new JLabel(" ");
    private final JButton removeSetButton = Ui.danger("Remove Set");
    private final JButton editSetButton = Ui.secondary("Edit Set");

    private final ReadOnlyTableModel model = new ReadOnlyTableModel(
            new String[]{"#", "Exercise", "Muscle", "Reps", "Weight (kg)", "Volume"},
            new Class<?>[]{Integer.class, String.class, String.class, Integer.class,
                    BigDecimal.class, BigDecimal.class});
    private final DataTable table = new DataTable(model);
    private final JLabel totalLabel = new JLabel();

    private Workout current;                                   // null when no workout is in progress
    private List<WorkoutSet> shown = new ArrayList<>();
    private List<Exercise> allExercises = new ArrayList<>();   // every active exercise; the box shows one group

    /** Everything this tab needs, loaded together in the background. */
    private record Data(Workout workout, List<WorkoutSet> sets, List<Exercise> exercises) {
    }

    public WorkoutPanel(WorkoutService workoutService, ExerciseService exerciseService) {
        this.workoutService = workoutService;
        this.exerciseService = exerciseService;
        Ui.page(this);

        // A 50-character name would make the drop-down very wide and push Add Set off the screen.
        // The prototype fixes the width to a normal name; a long name ends in "..." and the tooltip shows all of it.
        exerciseBox.setPrototypeDisplayValue(
                new Exercise(0, "Barbell Bench Press - Medium Grip", new Muscle(0, "Quadriceps", "Legs"), true));
        exerciseBox.addActionListener(e -> {
            Object selected = exerciseBox.getSelectedItem();
            exerciseBox.setToolTipText(selected == null ? null : selected.toString());
            loadLastTime();                                    // a new exercise was picked
        });
        repsBox.setSelectedItem(10);                           // a common starting point
        weightField.putClientProperty("JTextField.placeholderText", "e.g. 60");

        // "Last time" hint on its own line under the fields, so a long text never pushes Add Set away
        lastTimeLabel.setForeground(Theme.MUTED_TEXT);
        totalLabel.setForeground(Theme.MUTED_TEXT);

        JPanel logContent = new JPanel(new BorderLayout(0, 10));
        logContent.setOpaque(false);
        JPanel fields = new JPanel(new GridLayout(2, 1, 0, 10));
        fields.setOpaque(false);
        fields.add(Ui.row(Ui.muted("Group"), groupFilter, Ui.muted("Exercise"), exerciseBox));
        fields.add(Ui.row(Ui.muted("Reps"), repsBox, Ui.muted("Weight (kg)"), weightField, addSetButton));
        logContent.add(fields, BorderLayout.CENTER);
        groupFilter.addActionListener(e -> fillExercises());   // the exercise list shows only this group
        logContent.add(lastTimeLabel, BorderLayout.SOUTH);

        JPanel setsContent = new JPanel(new BorderLayout(0, 12));
        setsContent.setOpaque(false);
        setsContent.add(Ui.scroll(table), BorderLayout.CENTER);
        setsContent.add(Ui.row(editSetButton, removeSetButton), BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.add(Ui.card("Log a set", null, logContent), BorderLayout.NORTH);
        body.add(Ui.card("Sets", totalLabel, setsContent), BorderLayout.CENTER);

        add(Ui.header("Workout", statusLabel, startButton, finishButton, discardButton), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        startButton.addActionListener(e -> startWorkout());
        finishButton.addActionListener(e -> finishWorkout());
        discardButton.addActionListener(e -> discardWorkout());
        addSetButton.addActionListener(e -> addSet());
        weightField.addActionListener(e -> addSet());         // Enter in the weight field also adds the set
        removeSetButton.addActionListener(e -> removeSet());
        editSetButton.addActionListener(e -> editSet());

        showState();
    }

    /**
     * A reps drop-down with 1 to 50 (BR-02), used on the screen and in the Edit Set dialog.
     * The numbers come from the service, so the drop-down and the rule can never disagree.
     */
    private static JComboBox<Integer> repsChoices() {
        JComboBox<Integer> box = new JComboBox<>();
        for (int r = WorkoutService.MIN_REPS; r <= WorkoutService.MAX_REPS; r++) {
            box.addItem(r);
        }
        box.setMaximumRowCount(12);                            // show 12 numbers at a time, then scroll
        return box;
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
        allExercises = data.exercises();
        if (groupFilter.getItemCount() == 1) {                 // the group names, once
            allExercises.stream().map(Exercise::getMuscleGroup).distinct().forEach(groupFilter::addItem);
        }
        fillExercises();

        current = data.workout();
        shown = data.sets();
        model.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        int number = 1;
        for (WorkoutSet set : shown) {
            model.addRow(new Object[]{number++, set.getExercise().getName(), set.getExercise().getMuscle(),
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

    /** Fills the exercise drop-down with the active exercises of the picked group, keeping the selection. */
    private void fillExercises() {
        Exercise selected = (Exercise) exerciseBox.getSelectedItem();
        String group = (String) groupFilter.getSelectedItem();
        exerciseBox.removeAllItems();
        for (Exercise e : allExercises) {
            if ("All groups".equals(group) || e.getMuscleGroup().equals(group)) {
                exerciseBox.addItem(e);
            }
        }
        if (selected != null) {                                // keep the same exercise selected
            for (int i = 0; i < exerciseBox.getItemCount(); i++) {
                if (exerciseBox.getItemAt(i).getId() == selected.getId()) {
                    exerciseBox.setSelectedIndex(i);
                }
            }
        }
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
        editSetButton.setEnabled(active);
        exerciseBox.setEnabled(active);
        groupFilter.setEnabled(active);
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

    /** Opens a small dialog with the selected set's reps and weight, then saves the changes. */
    private void editSet() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a set first.");
            return;
        }
        WorkoutSet set = shown.get(row);

        JComboBox<Integer> editReps = repsChoices();
        editReps.setSelectedItem(set.getReps());               // pre-filled with the current values
        JTextField editWeight = new JTextField(set.getWeightKg().toPlainString(), 6);
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Reps:"));
        form.add(editReps);
        form.add(new JLabel("Weight (kg):"));
        form.add(editWeight);

        int answer = JOptionPane.showConfirmDialog(this, form,
                "Edit Set #" + (row + 1) + " - " + set.getExercise().getName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        int workoutId = current.getId();
        int setId = set.getId();
        String reps = String.valueOf(editReps.getSelectedItem());
        String weight = editWeight.getText();
        BackgroundTask.run(this, editSetButton, () -> {
            workoutService.editSet(workoutId, setId, reps, weight);
            return null;
        }, done -> refresh(), this::refresh);                  // reload after success, and after a failed save
    }

    /** Shows the newest completed set of the picked exercise, loaded in the background. */
    private void loadLastTime() {
        Exercise picked = (Exercise) exerciseBox.getSelectedItem();
        if (picked == null) {
            lastTimeLabel.setText(" ");                        // a space keeps the line's height
            return;
        }
        int exerciseId = picked.getId();
        BackgroundTask.run(this, null, () -> workoutService.lastTime(exerciseId), last -> {
            Exercise now = (Exercise) exerciseBox.getSelectedItem();
            if (now == null || now.getId() != exerciseId) {    // the user picked another exercise meanwhile
                return;
            }
            lastTimeLabel.setText(last == null
                    ? "No history for this exercise yet."
                    : "Last time: " + TextFormat.kg(last.weightKg()) + " kg x " + last.reps()
                            + " (" + last.date() + ")");
        }, null);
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
