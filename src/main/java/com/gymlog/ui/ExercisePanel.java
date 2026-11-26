package com.gymlog.ui;

import com.gymlog.model.Exercise;
import com.gymlog.model.Muscle;
import com.gymlog.service.ExerciseService;
import com.gymlog.util.TextFormat;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/** Exercises tab: browse, search, and filter the exercise library by group and muscle; add, edit, and delete. */
public class ExercisePanel extends JPanel {
    private static final String ALL_GROUPS = "All groups";
    private static final String ALL_MUSCLES = "All muscles";
    private static final String NO_EQUIPMENT = "(none)";

    private final ExerciseService service;
    private final JTextField searchField = new JTextField(16);
    private final JComboBox<String> groupBox = new JComboBox<>();
    private final JComboBox<String> muscleBox = new JComboBox<>();
    private final ReadOnlyTableModel model = new ReadOnlyTableModel(
            new String[]{"Name", "Group", "Muscle", "Equipment", "Level", "Active"},
            new Class<?>[]{String.class, String.class, String.class, String.class, String.class, String.class});
    private final DataTable table = new DataTable(model);
    private final JLabel countLabel = new JLabel(" ");
    private List<Exercise> shown = new ArrayList<>();
    private List<Muscle> muscles;                              // the muscle list, read from the database once
    private boolean filling;                                   // true while the code fills a drop-down

    private record Data(List<Muscle> muscles, List<Exercise> exercises) {
    }

    private record Form(String name, String muscleGroup, String muscle, String equipment, boolean active) {
    }

    public ExercisePanel(ExerciseService service) {
        this.service = service;
        Ui.page(this);

        table.setAutoCreateRowSorter(true);                    // click a header to sort
        table.getColumnModel().getColumn(0).setPreferredWidth(260);
        searchField.putClientProperty("JTextField.placeholderText", "Search by name");
        groupBox.addItem(ALL_GROUPS);
        muscleBox.addItem(ALL_MUSCLES);

        JButton searchButton = Ui.secondary("Search");
        JButton clearButton = Ui.secondary("Clear");
        JButton addButton = Ui.primary("Add Exercise");
        JButton detailsButton = Ui.secondary("Details");
        JButton editButton = Ui.secondary("Edit");
        JButton deleteButton = Ui.danger("Delete");

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(Ui.row(searchField, groupBox, muscleBox, searchButton, clearButton), BorderLayout.NORTH);
        content.add(Ui.scroll(table), BorderLayout.CENTER);
        content.add(Ui.row(detailsButton, editButton, deleteButton), BorderLayout.SOUTH);

        add(Ui.header("Exercises", countLabel, addButton), BorderLayout.NORTH);
        add(Ui.card("Exercise library", null, content), BorderLayout.CENTER);

        searchButton.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());        // Enter in the search box also searches
        groupBox.addActionListener(e -> {
            if (!filling) {
                fillMuscleFilter();                            // only the muscles of the picked group
                refresh();
            }
        });
        muscleBox.addActionListener(e -> {
            if (!filling) {
                refresh();
            }
        });
        clearButton.addActionListener(e -> {
            searchField.setText("");
            filling = true;
            groupBox.setSelectedItem(ALL_GROUPS);
            filling = false;
            fillMuscleFilter();
            refresh();
        });
        addButton.addActionListener(e -> addExercise());
        detailsButton.addActionListener(e -> showDetails());
        editButton.addActionListener(e -> editExercise());
        deleteButton.addActionListener(e -> deleteExercise());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showDetails();                             // double-click a row to read how to do it
                }
            }
        });
    }

    /** Reloads the table using the current search filters (and the muscle list the first time). */
    public void refresh() {
        String keyword = searchField.getText();
        String group = selected(groupBox, ALL_GROUPS);
        String muscle = selected(muscleBox, ALL_MUSCLES);
        boolean filtered = !keyword.isBlank() || !group.isEmpty() || !muscle.isEmpty();
        List<Muscle> known = muscles;
        BackgroundTask.run(this, null,
                () -> new Data(known != null ? known : service.muscles(), service.search(keyword, group, muscle)),
                data -> {
                    if (muscles == null) {
                        muscles = data.muscles();
                        fillGroupFilter();
                    }
                    table.setEmptyMessage(filtered           // empty state: say why the list is empty
                            ? "No exercises match your search. Click Clear to see all exercises."
                            : "No exercises yet. Click Add Exercise to create one.");
                    show(data.exercises());
                }, null);
    }

    private void show(List<Exercise> exercises) {
        shown = exercises;
        countLabel.setText(TextFormat.plural(exercises.size(), "exercise") + " shown");
        model.setRowCount(0);
        for (Exercise e : shown) {
            model.addRow(new Object[]{e.getName(), e.getMuscleGroup(), e.getMuscle(), orDash(e.getEquipment()),
                    e.getLevel() == null ? "-" : TextFormat.capitalize(e.getLevel()), e.isActive() ? "Yes" : "No"});
        }
    }

    private void fillGroupFilter() {
        filling = true;
        groupBox.removeAllItems();
        groupBox.addItem(ALL_GROUPS);
        ExerciseService.groupsOf(muscles).forEach(groupBox::addItem);
        filling = false;
        fillMuscleFilter();
    }

    /** The muscle filter only offers the muscles of the picked group (or every muscle for "All groups"). */
    private void fillMuscleFilter() {
        if (muscles == null) {
            return;
        }
        String group = selected(groupBox, ALL_GROUPS);
        filling = true;
        muscleBox.removeAllItems();
        muscleBox.addItem(ALL_MUSCLES);
        for (Muscle m : group.isEmpty() ? muscles : ExerciseService.musclesOf(muscles, group)) {
            muscleBox.addItem(m.name());
        }
        filling = false;
    }

    private static String selected(JComboBox<String> box, String all) {
        Object item = box.getSelectedItem();
        return item == null || all.equals(item) ? "" : item.toString();
    }

    private static String orDash(String text) {
        return text == null || text.isBlank() ? "-" : text;
    }

    private void addExercise() {
        Form form = openForm(null);
        if (form == null) {
            return;
        }
        BackgroundTask.run(this, null, () -> {
            service.add(form.name(), form.muscleGroup(), form.muscle(), form.equipment(), form.active());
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
            service.update(selected.getId(), form.name(), form.muscleGroup(), form.muscle(), form.equipment(),
                    form.active());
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

    /** Shows the muscle, equipment, level, and the step-by-step instructions of the selected exercise. */
    private void showDetails() {
        Exercise e = selectedExercise();
        if (e == null) {
            return;
        }
        String facts = e.getMuscleGroup() + " / " + e.getMuscle()
                + "   |   Equipment: " + orDash(e.getEquipment())
                + "   |   Level: " + (e.getLevel() == null ? "-" : TextFormat.capitalize(e.getLevel()))
                + "   |   Category: " + orDash(e.getCategory());
        JTextArea steps = new JTextArea(e.getInstructions() == null
                ? "No instructions for this exercise." : numbered(e.getInstructions()));
        steps.setEditable(false);
        steps.setLineWrap(true);
        steps.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(steps);
        scroll.setPreferredSize(new Dimension(560, 280));

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.add(Ui.muted(facts), BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this, panel, e.getName(), JOptionPane.PLAIN_MESSAGE);
    }

    /** "Step one\nStep two" becomes "1. Step one\n\n2. Step two". */
    private static String numbered(String instructions) {
        String[] lines = instructions.split("\n");
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            text.append(i + 1).append(". ").append(lines[i]).append(i < lines.length - 1 ? "\n\n" : "");
        }
        return text.toString();
    }

    private Exercise selectedExercise() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select an exercise first.");
            return null;
        }
        return shown.get(table.convertRowIndexToModel(viewRow));   // the table may be sorted
    }

    /**
     * Shows the Add/Edit form. The muscle drop-down only offers the muscles of the chosen group,
     * so an exercise cannot be filed under the wrong group (the service and the database check it too).
     * Returns null if the user cancels.
     */
    private Form openForm(Exercise existing) {
        if (muscles == null) {
            JOptionPane.showMessageDialog(this, "The muscle list is still loading. Try again in a moment.");
            return null;
        }
        JTextField name = new JTextField(existing == null ? "" : existing.getName(), 24);
        JComboBox<String> group = new JComboBox<>(ExerciseService.groupsOf(muscles).toArray(new String[0]));
        JComboBox<String> muscle = new JComboBox<>();
        JComboBox<String> equipment = new JComboBox<>();
        equipment.addItem(NO_EQUIPMENT);
        ExerciseService.EQUIPMENT.forEach(equipment::addItem);
        JCheckBox active = new JCheckBox("Active", existing == null || existing.isActive());

        Runnable fillMuscles = () -> {
            muscle.removeAllItems();
            for (Muscle m : ExerciseService.musclesOf(muscles, (String) group.getSelectedItem())) {
                muscle.addItem(m.name());
            }
        };
        group.addActionListener(e -> fillMuscles.run());
        if (existing != null) {
            group.setSelectedItem(existing.getMuscleGroup());
            fillMuscles.run();
            muscle.setSelectedItem(existing.getMuscle());
            if (existing.getEquipment() != null) {
                equipment.setSelectedItem(existing.getEquipment());
            }
        } else {
            fillMuscles.run();
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Name"));
        panel.add(name);
        panel.add(new JLabel("Muscle group"));
        panel.add(group);
        panel.add(new JLabel("Muscle"));
        panel.add(muscle);
        panel.add(new JLabel("Equipment"));
        panel.add(equipment);
        panel.add(new JLabel(""));
        panel.add(active);

        int answer = JOptionPane.showConfirmDialog(this, panel,
                existing == null ? "Add Exercise" : "Edit Exercise",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return null;
        }
        String eq = (String) equipment.getSelectedItem();
        return new Form(name.getText(), (String) group.getSelectedItem(), (String) muscle.getSelectedItem(),
                NO_EQUIPMENT.equals(eq) ? "" : eq, active.isSelected());
    }
}
