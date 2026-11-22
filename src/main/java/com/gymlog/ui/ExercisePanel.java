package com.gymlog.ui;

import com.gymlog.model.Exercise;
import com.gymlog.service.ExerciseService;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/** Exercises tab: view the exercises and add new ones. */
public class ExercisePanel extends JPanel {
    private final ExerciseService service;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Name", "Muscle group"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private record Form(String name, String muscleGroup) {
    }

    public ExercisePanel(ExerciseService service) {
        this.service = service;
        setLayout(new BorderLayout(5, 5));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Exercise");
        bottom.add(addButton);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addExercise());
    }

    /** Reloads the table from the database. */
    public void refresh() {
        BackgroundTask.run(this, null, service::findAll, this::show, null);
    }

    private void show(List<Exercise> exercises) {
        model.setRowCount(0);
        for (Exercise exercise : exercises) {
            model.addRow(new Object[]{exercise.getName(), exercise.getMuscleGroup()});
        }
    }

    private void addExercise() {
        Form form = openForm();
        if (form == null) {
            return;
        }
        BackgroundTask.run(this, null, () -> {
            service.add(form.name(), form.muscleGroup());
            return null;
        }, done -> refresh(), null);
    }

    /** Shows the Add form. Returns null if the user cancels. */
    private Form openForm() {
        JTextField name = new JTextField(20);
        JTextField muscleGroup = new JTextField(20);

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Name"));
        panel.add(name);
        panel.add(new JLabel("Muscle group"));
        panel.add(muscleGroup);

        int answer = JOptionPane.showConfirmDialog(this, panel, "Add Exercise",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return null;
        }
        return new Form(name.getText(), muscleGroup.getText());
    }
}
