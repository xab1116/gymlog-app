package com.gymlog.ui;

import com.gymlog.model.Exercise;
import com.gymlog.model.Routine;
import com.gymlog.model.RoutineItem;
import com.gymlog.service.ExerciseService;
import com.gymlog.service.RoutineService;
import com.gymlog.service.WorkoutService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.IntConsumer;

/** Routines tab: create, rename, and delete routines, choose their exercises and targets, and start one. */
public class RoutinesPanel extends JPanel {
    private final RoutineService routineService;
    private final ExerciseService exerciseService;
    private final IntConsumer startRoutine;                    // starts a routine's workout and opens the Workout screen

    private final ReadOnlyTableModel routineModel = new ReadOnlyTableModel(new String[]{"Routine", "Exercises"},
            new Class<?>[]{String.class, Integer.class});
    private final DataTable routineTable = new DataTable(routineModel);
    private final ReadOnlyTableModel itemModel = new ReadOnlyTableModel(
            new String[]{"#", "Exercise", "Muscle", "Sets", "Reps"},
            new Class<?>[]{Integer.class, String.class, String.class, Integer.class, Integer.class});
    private final DataTable itemTable = new DataTable(itemModel);
    private final JLabel countLabel = new JLabel(" ");
    private final JLabel detailTitle = new JLabel("Exercises");
    private List<Routine> routines = new ArrayList<>();
    private List<Exercise> activeExercises = new ArrayList<>();
    private int selectedId = -1;                               // the routine shown on the right, kept after a reload
    private int selectItemAfterReload = -1;

    private record Data(List<Routine> routines, List<Exercise> exercises) {
    }

    public RoutinesPanel(RoutineService routineService, ExerciseService exerciseService, IntConsumer startRoutine) {
        this.routineService = routineService;
        this.exerciseService = exerciseService;
        this.startRoutine = startRoutine;
        Ui.page(this);

        routineTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        routineTable.setEmptyMessage("No routines yet. Click New Routine.");
        itemTable.setEmptyMessage("No exercises yet. Click Add Exercise.");
        itemTable.getColumnModel().getColumn(1).setPreferredWidth(260);

        JButton newButton = Ui.primary("New Routine");
        JButton renameButton = Ui.secondary("Rename");
        JButton deleteButton = Ui.danger("Delete");
        JButton startButton = Ui.primary("Start Workout");
        JButton addButton = Ui.secondary("+  Add Exercise");
        JButton targetButton = Ui.secondary("Sets & Reps");
        JButton upButton = Ui.secondary("Move Up");
        JButton downButton = Ui.secondary("Move Down");
        JButton removeButton = Ui.danger("Remove");

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        left.add(Ui.scroll(routineTable), BorderLayout.CENTER);
        left.add(Ui.row(renameButton, deleteButton), BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setOpaque(false);
        right.add(Ui.scroll(itemTable), BorderLayout.CENTER);
        right.add(Ui.row(addButton, targetButton, upButton, downButton, removeButton), BorderLayout.SOUTH);

        detailTitle.setFont(Theme.HEADING);
        RoundedPanel detail = new RoundedPanel(Theme.CARD);
        detail.setLayout(new BorderLayout(0, 12));
        JPanel detailHead = new JPanel(new BorderLayout());
        detailHead.setOpaque(false);
        detailHead.add(detailTitle, BorderLayout.WEST);
        detailHead.add(Ui.row(startButton), BorderLayout.EAST);
        detail.add(detailHead, BorderLayout.NORTH);
        detail.add(right, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setOpaque(false);
        RoundedPanel list = Ui.card("My routines", null, left);
        list.setPreferredSize(new java.awt.Dimension(300, 0));
        body.add(list, BorderLayout.WEST);
        body.add(detail, BorderLayout.CENTER);

        add(Ui.header("Routines", countLabel, newButton), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        routineTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Routine r = selectedRoutine(false);
                selectedId = r == null ? -1 : r.id();
                showItems(r);
            }
        });
        newButton.addActionListener(e -> createRoutine());
        renameButton.addActionListener(e -> renameRoutine());
        deleteButton.addActionListener(e -> deleteRoutine());
        startButton.addActionListener(e -> {
            Routine r = selectedRoutine(true);
            if (r != null) {
                startRoutine.accept(r.id());
            }
        });
        addButton.addActionListener(e -> addExercise());
        targetButton.addActionListener(e -> editTarget());
        upButton.addActionListener(e -> move(-1));
        downButton.addActionListener(e -> move(1));
        removeButton.addActionListener(e -> removeExercise());
    }

    public void refresh() {
        BackgroundTask.run(this, null, () -> new Data(routineService.findAll(), exerciseService.findActive()), data -> {
            routines = data.routines();
            activeExercises = data.exercises();
            countLabel.setText(routines.size() == 1 ? "1 routine" : routines.size() + " routines");
            routineModel.setRowCount(0);
            int keep = -1;
            for (int i = 0; i < routines.size(); i++) {
                Routine r = routines.get(i);
                routineModel.addRow(new Object[]{r.name(), r.items().size()});
                if (r.id() == selectedId) {
                    keep = i;
                }
            }
            if (keep < 0 && !routines.isEmpty()) {
                keep = 0;
            }
            if (keep >= 0) {
                routineTable.setRowSelectionInterval(keep, keep);
            } else {
                showItems(null);
            }
            if (selectItemAfterReload >= 0 && selectItemAfterReload < itemTable.getRowCount()) {
                itemTable.setRowSelectionInterval(selectItemAfterReload, selectItemAfterReload);
            }
            selectItemAfterReload = -1;
        }, null);
    }

    private void showItems(Routine routine) {
        itemModel.setRowCount(0);
        detailTitle.setText(routine == null ? "Exercises" : routine.name());
        if (routine == null) {
            return;
        }
        int number = 1;
        for (RoutineItem item : routine.items()) {
            itemModel.addRow(new Object[]{number++, item.exercise().getName(), item.exercise().getMuscle(),
                    item.targetSets(), item.targetReps()});
        }
    }

    private Routine selectedRoutine(boolean warn) {
        int row = routineTable.getSelectedRow();
        if (row < 0 || row >= routines.size()) {
            if (warn) {
                JOptionPane.showMessageDialog(this, "Select a routine first.");
            }
            return null;
        }
        return routines.get(row);
    }

    private int selectedItem() {
        int row = itemTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an exercise in the routine first.");
        }
        return row;
    }

    /** Runs a change in the background, then reloads; on an error the message is shown and the screen reloads. */
    private void change(Callable<?> work) {
        BackgroundTask.run(this, null, work, done -> refresh(), this::refresh);
    }

    private void createRoutine() {
        String name = JOptionPane.showInputDialog(this, "Routine name (for example Push Day):", "New Routine",
                JOptionPane.PLAIN_MESSAGE);
        if (name == null) {
            return;
        }
        BackgroundTask.run(this, null, () -> routineService.create(name), id -> {
            selectedId = id;
            refresh();
        }, null);
    }

    private void renameRoutine() {
        Routine r = selectedRoutine(true);
        if (r == null) {
            return;
        }
        String name = (String) JOptionPane.showInputDialog(this, "New name:", "Rename Routine",
                JOptionPane.PLAIN_MESSAGE, null, null, r.name());
        if (name != null) {
            change(() -> {
                routineService.rename(r.id(), name);
                return null;
            });
        }
    }

    private void deleteRoutine() {
        Routine r = selectedRoutine(true);
        if (r != null && JOptionPane.showConfirmDialog(this, "Delete the routine " + r.name()
                + "? Workouts you already did with it are kept.", "Delete Routine", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION) {
            selectedId = -1;
            change(() -> {
                routineService.delete(r.id());
                return null;
            });
        }
    }

    private void addExercise() {
        Routine r = selectedRoutine(true);
        if (r == null) {
            return;
        }
        Exercise picked = ExercisePicker.pick(this, "Add Exercise to " + r.name(), activeExercises);
        if (picked == null) {
            return;
        }
        String[] target = askTarget(picked.getName(), 3, 10);
        if (target != null) {
            change(() -> {
                routineService.addExercise(r.id(), picked, target[0], target[1]);
                return null;
            });
        }
    }

    private void editTarget() {
        Routine r = selectedRoutine(true);
        int index = r == null ? -1 : selectedItem();
        if (index < 0) {
            return;
        }
        RoutineItem item = r.items().get(index);
        String[] target = askTarget(item.exercise().getName(), item.targetSets(), item.targetReps());
        if (target != null) {
            change(() -> {
                routineService.updateTarget(r.id(), index, target[0], target[1]);
                return null;
            });
        }
    }

    private void move(int delta) {
        Routine r = selectedRoutine(true);
        int index = r == null ? -1 : selectedItem();
        if (index < 0) {
            return;
        }
        BackgroundTask.run(this, null, () -> {
            routineService.moveExercise(r.id(), index, delta);
            return null;
        }, done -> {
            selectItemAfterReload = Math.max(0, Math.min(r.items().size() - 1, index + delta));
            refresh();                                         // the moved exercise stays selected
        }, this::refresh);
    }

    private void removeExercise() {
        Routine r = selectedRoutine(true);
        int index = r == null ? -1 : selectedItem();
        if (index >= 0) {
            change(() -> {
                routineService.removeExercise(r.id(), index);
                return null;
            });
        }
    }

    /** Asks for target sets (1-10) and reps (1-50) with two drop-downs. Returns null if cancelled. */
    private String[] askTarget(String exerciseName, int sets, int reps) {
        JComboBox<Integer> setsBox = new JComboBox<>();
        for (int s = RoutineService.MIN_SETS; s <= RoutineService.MAX_SETS; s++) {
            setsBox.addItem(s);
        }
        JComboBox<Integer> repsBox = new JComboBox<>();
        for (int r = WorkoutService.MIN_REPS; r <= WorkoutService.MAX_REPS; r++) {
            repsBox.addItem(r);
        }
        setsBox.setSelectedItem(sets);
        repsBox.setSelectedItem(reps);
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Sets"));
        form.add(setsBox);
        form.add(new JLabel("Reps per set"));
        form.add(repsBox);
        int answer = JOptionPane.showConfirmDialog(this, form, "Target for " + exerciseName,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return answer == JOptionPane.OK_OPTION
                ? new String[]{String.valueOf(setsBox.getSelectedItem()), String.valueOf(repsBox.getSelectedItem())}
                : null;
    }
}
