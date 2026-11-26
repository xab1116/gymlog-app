package com.gymlog.ui;

import com.gymlog.model.Exercise;
import com.gymlog.service.ExerciseService;
import com.gymlog.util.TextFormat;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/** Exercises tab: view, search, filter, add, edit, and delete exercises. */
public class ExercisePanel extends JPanel {
    private static final String ALL = "All";

    private final ExerciseService service;
    private final JTextField searchField = new JTextField(15);
    private final JComboBox<String> groupBox = new JComboBox<>();
    private final ReadOnlyTableModel model = new ReadOnlyTableModel(
            new String[]{"Name", "Muscle group", "Active"},
            new Class<?>[]{String.class, String.class, String.class});
    private final DataTable table = new DataTable(model);
    private final JLabel countLabel = new JLabel(" ");
    private List<Exercise> shown = new ArrayList<>();

    private record Form(String name, String muscleGroup, boolean active) {
    }

    public ExercisePanel(ExerciseService service) {
        this.service = service;
        Ui.page(this);

        groupBox.addItem(ALL);
        ExerciseService.MUSCLE_GROUPS.forEach(groupBox::addItem);
        table.setAutoCreateRowSorter(true);                    // click a header to sort
        searchField.putClientProperty("JTextField.placeholderText", "Search by name");

        JButton searchButton = Ui.secondary("Search");
        JButton clearButton = Ui.secondary("Clear");
        JButton addButton = Ui.primary("Add Exercise");
        JButton editButton = Ui.secondary("Edit");
        JButton deleteButton = Ui.danger("Delete");

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(Ui.row(searchField, Ui.muted("Muscle group"), groupBox, searchButton, clearButton),
                BorderLayout.NORTH);
        content.add(Ui.scroll(table), BorderLayout.CENTER);
        content.add(Ui.row(editButton, deleteButton), BorderLayout.SOUTH);

        add(Ui.header("Exercises", countLabel, addButton), BorderLayout.NORTH);
        add(Ui.card("Exercise library", null, content), BorderLayout.CENTER);

        searchButton.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());        // Enter in the search box also searches
        groupBox.addActionListener(e -> refresh());
        clearButton.addActionListener(e -> {
            searchField.setText("");
            groupBox.setSelectedItem(ALL);                     // this also triggers refresh()
        });
        addButton.addActionListener(e -> addExercise());
        editButton.addActionListener(e -> editExercise());
        deleteButton.addActionListener(e -> deleteExercise());
    }

    /** Reloads the table using the current search filters. */
    public void refresh() {
        String keyword = searchField.getText();
        String group = selectedGroup();
        boolean filtered = !keyword.isBlank() || !group.isEmpty();
        BackgroundTask.run(this, null, () -> service.search(keyword, group), exercises -> {
            table.setEmptyMessage(filtered                   // empty state: say why the list is empty
                    ? "No exercises match your search. Click Clear to see all exercises."
                    : "No exercises yet. Click Add Exercise to create one.");
            show(exercises);
        }, null);
    }

    private void show(List<Exercise> exercises) {
        shown = exercises;
        countLabel.setText(TextFormat.plural(exercises.size(), "exercise") + " shown");
        model.setRowCount(0);
        for (Exercise exercise : shown) {
            model.addRow(new Object[]{exercise.getName(), exercise.getMuscleGroup(),
                    exercise.isActive() ? "Yes" : "No"});
        }
    }

    private String selectedGroup() {
        Object selected = groupBox.getSelectedItem();
        return selected == null || ALL.equals(selected) ? "" : selected.toString();
    }

    private void addExercise() {
        Form form = openForm(null);
        if (form == null) {
            return;
        }
        BackgroundTask.run(this, null, () -> {
            service.add(form.name(), form.muscleGroup(), form.active());
            return null;
        }, done -> refresh(), null);
    }

    private void editExercise() {
        Exercise selected = selectedExercise();
        if (selected == null) {
            return;
        }
        Form form = openForm(selected);
        if (form == null) {
            return;
        }
        BackgroundTask.run(this, null, () -> {
            service.update(selected.getId(), form.name(), form.muscleGroup(), form.active());
            return null;
        }, done -> refresh(), this::refresh);
    }

    private void deleteExercise() {
        Exercise selected = selectedExercise();
        if (selected == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + selected.getName() + "?",
                "Delete Exercise", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        BackgroundTask.run(this, null, () -> {
            service.delete(selected.getId());
            return null;
        }, done -> refresh(), this::refresh);
    }

    private Exercise selectedExercise() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select an exercise first.");
            return null;
        }
        return shown.get(table.convertRowIndexToModel(viewRow));   // the table may be sorted
    }

    /** Shows the Add/Edit form. Returns null if the user cancels. */
    private Form openForm(Exercise existing) {
        JTextField name = new JTextField(existing == null ? "" : existing.getName(), 20);
        JComboBox<String> group = new JComboBox<>(ExerciseService.MUSCLE_GROUPS.toArray(new String[0]));
        if (existing != null) {
            group.setSelectedItem(existing.getMuscleGroup());
        }
        JCheckBox active = new JCheckBox("Active", existing == null || existing.isActive());

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Name"));
        panel.add(name);
        panel.add(new JLabel("Muscle group"));
        panel.add(group);
        panel.add(new JLabel(""));
        panel.add(active);

        int answer = JOptionPane.showConfirmDialog(this, panel,
                existing == null ? "Add Exercise" : "Edit Exercise",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return null;
        }
        return new Form(name.getText(), (String) group.getSelectedItem(), active.isSelected());
    }
}
