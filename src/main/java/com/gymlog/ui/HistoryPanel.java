package com.gymlog.ui;

import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;
import com.gymlog.model.WorkoutStatus;
import com.gymlog.service.WorkoutService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** History tab: all workouts on top, the sets of the selected workout below. */
public class HistoryPanel extends JPanel {
    private static final String[] FILTERS = {"All", "In progress", "Completed"};

    private final WorkoutService service;
    private final JComboBox<String> filterBox = new JComboBox<>(FILTERS);
    private final ReadOnlyTableModel workoutModel = new ReadOnlyTableModel(
            new String[]{"No.", "Date", "Status", "Sets", "Volume (kg)"},
            new Class<?>[]{Integer.class, LocalDate.class, String.class, Integer.class, BigDecimal.class});
    private final DataTable workoutTable = new DataTable(workoutModel);
    private final ReadOnlyTableModel setModel = new ReadOnlyTableModel(
            new String[]{"#", "Exercise", "Muscle group", "Reps", "Weight (kg)", "Volume"},
            new Class<?>[]{Integer.class, String.class, String.class, Integer.class,
                    BigDecimal.class, BigDecimal.class});
    private final DataTable setTable = new DataTable(setModel);
    private List<Workout> shown = new ArrayList<>();

    public HistoryPanel(WorkoutService service) {
        this.service = service;
        setLayout(new BorderLayout(5, 5));

        workoutTable.setAutoCreateRowSorter(true);
        workoutTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        top.add(new JLabel("Show:"));
        top.add(filterBox);
        top.add(refreshButton);

        JScrollPane workoutScroll = new JScrollPane(workoutTable);
        workoutScroll.setBorder(BorderFactory.createTitledBorder("Workouts"));
        JScrollPane setScroll = new JScrollPane(setTable);
        setScroll.setBorder(BorderFactory.createTitledBorder("Sets of the selected workout"));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, workoutScroll, setScroll);
        split.setResizeWeight(0.5);

        add(top, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        filterBox.addActionListener(e -> refresh());
        refreshButton.addActionListener(e -> refresh());
        workoutTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSets();
            }
        });
    }

    /** Reloads the workout list using the selected status filter. */
    public void refresh() {
        WorkoutStatus filter = switch (filterBox.getSelectedIndex()) {
            case 1 -> WorkoutStatus.IN_PROGRESS;
            case 2 -> WorkoutStatus.COMPLETED;
            default -> null;
        };
        BackgroundTask.run(this, null, () -> service.findAll(filter), workouts -> {
            shown = workouts;
            workoutTable.setEmptyMessage(switch (filterBox.getSelectedIndex()) {   // empty states
                case 1 -> "No workout is in progress.";
                case 2 -> "No completed workouts yet.";
                default -> "No workouts yet. Start one on the Workout screen.";
            });
            setTable.setEmptyMessage("Select a workout above to see its sets.");
            setModel.setRowCount(0);
            workoutModel.setRowCount(0);
            for (Workout w : workouts) {
                workoutModel.addRow(new Object[]{w.getId(), w.getDate(), w.getStatus().label(),
                        w.getSetCount(), w.getTotalVolume()});
            }
        }, null);
    }

    private void loadSets() {
        int viewRow = workoutTable.getSelectedRow();
        if (viewRow < 0) {
            setModel.setRowCount(0);
            setTable.setEmptyMessage("Select a workout above to see its sets.");
            return;
        }
        int workoutId = shown.get(workoutTable.convertRowIndexToModel(viewRow)).getId();
        BackgroundTask.run(this, null, () -> service.findSets(workoutId), sets -> {
            if (workoutId != selectedWorkoutId()) {            // the user clicked another row meanwhile
                return;
            }
            setModel.setRowCount(0);
            setTable.setEmptyMessage("This workout has no sets yet.");
            int number = 1;
            for (WorkoutSet set : sets) {
                setModel.addRow(new Object[]{number++, set.getExercise().getName(),
                        set.getExercise().getMuscleGroup(), set.getReps(), set.getWeightKg(), set.volume()});
            }
        }, null);
    }

    private int selectedWorkoutId() {
        int viewRow = workoutTable.getSelectedRow();
        return viewRow < 0 ? -1 : shown.get(workoutTable.convertRowIndexToModel(viewRow)).getId();
    }
}
