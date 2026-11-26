package com.gymlog.ui;

import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;
import com.gymlog.model.WorkoutStatus;
import com.gymlog.service.WorkoutService;
import com.gymlog.util.TextFormat;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** History tab: all workouts on top, the sets of the selected workout below. */
public class HistoryPanel extends JPanel {
    private static final String[] FILTERS = {"All", "In progress", "Completed"};

    private final WorkoutService service;
    private final JComboBox<String> filterBox = new JComboBox<>(FILTERS);
    private final JTextField fromField = new JTextField(10);  // yyyy-MM-dd, empty = no date filter
    private final JTextField toField = new JTextField(10);
    private final ReadOnlyTableModel workoutModel = new ReadOnlyTableModel(
            new String[]{"No.", "Date", "Workout", "Status", "Sets", "Duration", "Volume (kg)"},
            new Class<?>[]{Integer.class, LocalDate.class, String.class, String.class, Integer.class, String.class,
                    BigDecimal.class});
    private final DataTable workoutTable = new DataTable(workoutModel);
    private final ReadOnlyTableModel setModel = new ReadOnlyTableModel(
            new String[]{"#", "Exercise", "Muscle", "Reps", "Weight (kg)", "Volume"},
            new Class<?>[]{Integer.class, String.class, String.class, Integer.class,
                    BigDecimal.class, BigDecimal.class});
    private final DataTable setTable = new DataTable(setModel);
    private final JLabel countLabel = new JLabel(" ");
    private List<Workout> shown = new ArrayList<>();

    public HistoryPanel(WorkoutService service) {
        this.service = service;
        Ui.page(this);

        workoutTable.setAutoCreateRowSorter(true);
        workoutTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton refreshButton = Ui.primary("Apply");
        JButton clearButton = Ui.secondary("Clear");
        fromField.putClientProperty("JTextField.placeholderText", "yyyy-MM-dd");
        toField.putClientProperty("JTextField.placeholderText", "yyyy-MM-dd");
        fromField.setToolTipText("yyyy-MM-dd, for example 2026-11-01");
        toField.setToolTipText("yyyy-MM-dd, for example 2026-11-30");

        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 20));
        tables.setOpaque(false);
        tables.add(Ui.card("Workouts", null, Ui.scroll(workoutTable)));
        tables.add(Ui.card("Sets of the selected workout", null, Ui.scroll(setTable)));

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.add(Ui.card(null, null, Ui.row(Ui.muted("Show"), filterBox, Ui.muted("From"), fromField,
                Ui.muted("To"), toField, refreshButton, clearButton)), BorderLayout.NORTH);
        body.add(tables, BorderLayout.CENTER);

        add(Ui.header("History", countLabel), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        filterBox.addActionListener(e -> refresh());
        refreshButton.addActionListener(e -> refresh());
        fromField.addActionListener(e -> refresh());           // Enter in a date field applies the filter
        toField.addActionListener(e -> refresh());
        clearButton.addActionListener(e -> {
            fromField.setText("");
            toField.setText("");
            refresh();
        });
        workoutTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSets();
            }
        });        workoutTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int id = selectedWorkoutId();
                if (e.getClickCount() == 2 && id > 0) {        // double-click a workout for its summary
                    BackgroundTask.run(HistoryPanel.this, null, () -> service.summary(id),
                            summary -> SummaryView.show(HistoryPanel.this, summary, "Workout summary"), null);
                }
            }
        });
    }

    /** Reloads the workout list using the status filter and the From/To dates. */
    public void refresh() {
        WorkoutStatus filter = switch (filterBox.getSelectedIndex()) {
            case 1 -> WorkoutStatus.IN_PROGRESS;
            case 2 -> WorkoutStatus.COMPLETED;
            default -> null;
        };
        String from = fromField.getText();                     // read on the Swing thread, checked in the service
        String to = toField.getText();
        boolean datesUsed = !from.isBlank() || !to.isBlank();
        BackgroundTask.run(this, null, () -> service.findAll(filter, from, to), workouts -> {
            shown = workouts;
            countLabel.setText(TextFormat.plural(workouts.size(), "workout")
                    + (datesUsed ? " between these dates" : ""));
            if (datesUsed) {                                   // empty states
                workoutTable.setEmptyMessage("No workouts match these dates.");
            } else {
                workoutTable.setEmptyMessage(switch (filterBox.getSelectedIndex()) {
                    case 1 -> "No workout is in progress.";
                    case 2 -> "No completed workouts yet.";
                    default -> "No workouts yet. Start one on the Workout screen.";
                });
            }
            setTable.setEmptyMessage("Select a workout above to see its sets.");
            setModel.setRowCount(0);
            workoutModel.setRowCount(0);
            for (Workout w : workouts) {
                workoutModel.addRow(new Object[]{w.getId(), w.getDate(), w.getDisplayName(), w.getStatus().label(),
                        w.getSetCount(), TextFormat.duration(w.duration(LocalDateTime.now())), w.getTotalVolume()});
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
                        set.getExercise().getMuscle(), set.getReps(), set.getWeightKg(), set.volume()});
            }
        }, null);
    }

    private int selectedWorkoutId() {
        int viewRow = workoutTable.getSelectedRow();
        return viewRow < 0 ? -1 : shown.get(workoutTable.convertRowIndexToModel(viewRow)).getId();
    }
}
