package com.gymlog.ui;

import com.gymlog.exception.ValidationException;
import com.gymlog.model.Exercise;
import com.gymlog.model.WorkoutSet;
import com.gymlog.service.ExerciseService;
import com.gymlog.service.WorkoutService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Workout tab: build a list of sets, then save the workout. */
public class WorkoutPanel extends JPanel {
    private final ExerciseService exerciseService;
    private final WorkoutService workoutService;
    private final JComboBox<Exercise> exerciseBox = new JComboBox<>();
    private final JSpinner repsSpinner = new JSpinner(new SpinnerNumberModel(10, 0, 99, 1));
    private final JTextField weightField = new JTextField(6);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Exercise", "Reps", "Weight (kg)", "Volume"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel totalLabel = new JLabel("Total volume: 0.00");
    private final JButton saveButton = new JButton("Save Workout");
    private final List<WorkoutSet> sets = new ArrayList<>();

    public WorkoutPanel(ExerciseService exerciseService, WorkoutService workoutService) {
        this.exerciseService = exerciseService;
        this.workoutService = workoutService;
        setLayout(new BorderLayout(5, 5));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Set");
        top.add(new JLabel("Exercise:"));
        top.add(exerciseBox);
        top.add(new JLabel("Reps:"));
        top.add(repsSpinner);
        top.add(new JLabel("Weight (kg):"));
        top.add(weightField);
        top.add(addButton);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton removeButton = new JButton("Remove Selected");
        bottom.add(removeButton);
        bottom.add(saveButton);
        bottom.add(totalLabel);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addSet());
        removeButton.addActionListener(e -> removeSet());
        saveButton.addActionListener(e -> saveWorkout());
    }

    /** Reloads the exercise drop-down from the database. */
    public void refresh() {
        BackgroundTask.run(this, null, exerciseService::findAll, exercises -> {
            exerciseBox.removeAllItems();
            exercises.forEach(exerciseBox::addItem);
        }, null);
    }

    private void addSet() {
        Exercise exercise = (Exercise) exerciseBox.getSelectedItem();
        if (exercise == null) {
            return;
        }
        int reps = (Integer) repsSpinner.getValue();
        BigDecimal weight;
        try {
            workoutService.validateReps(reps);
            weight = workoutService.parseWeight(weightField.getText());
        } catch (ValidationException e) {
            BackgroundTask.showError(this, e);
            return;
        }
        sets.add(new WorkoutSet(exercise, reps, weight));
        showSets();
    }

    private void removeSet() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            sets.remove(row);
            showSets();
        }
    }

    private void showSets() {
        model.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (WorkoutSet set : sets) {
            model.addRow(new Object[]{set.getExercise().getName(), set.getReps(),
                    set.getWeightKg().toPlainString(), set.volume().toPlainString()});
            total = total.add(set.volume());
        }
        totalLabel.setText("Total volume: " + total.toPlainString());
    }

    private void saveWorkout() {
        List<WorkoutSet> requested = new ArrayList<>(sets);
        BackgroundTask.run(this, saveButton,
                () -> workoutService.saveWorkout(requested),
                workoutId -> {
                    JOptionPane.showMessageDialog(this, "Workout #" + workoutId + " saved.");
                    sets.clear();
                    showSets();
                }, this::refresh);
    }
}
