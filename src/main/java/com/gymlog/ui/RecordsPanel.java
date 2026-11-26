package com.gymlog.ui;

import com.gymlog.model.Exercise;
import com.gymlog.model.PersonalRecord;
import com.gymlog.model.ProgressPoint;
import com.gymlog.service.WorkoutService;
import com.gymlog.util.TextFormat;
import com.gymlog.util.Units;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/** Records tab: the best sets of every exercise from completed workouts, and a chart of one exercise over time. */
public class RecordsPanel extends JPanel {
    private static final String[] METRICS = {"Estimated 1RM", "Heaviest set", "Volume"};

    private final WorkoutService service;
    private final JTextField searchField = new JTextField(20);
    private final ReadOnlyTableModel model = new ReadOnlyTableModel(
            new String[]{"Exercise", "Muscle", "Heaviest (kg)", "On", "Est. 1RM (kg)", "Most reps",
                    "Best set (kg)"},
            new Class<?>[]{String.class, String.class, BigDecimal.class, LocalDate.class, BigDecimal.class,
                    Integer.class, BigDecimal.class});
    private final DataTable table = new DataTable(model);
    private final JLabel countLabel = new JLabel(" ");
    private final JLabel chartTitle = new JLabel("Progress");
    private final JComboBox<String> metricBox = new JComboBox<>(METRICS);
    private final ProgressChart chart = new ProgressChart();
    private final JLabel unitLabel = Ui.muted(" ");
    private List<PersonalRecord> records = new ArrayList<>();
    private List<PersonalRecord> shown = new ArrayList<>();      // the rows of the table, in model order
    private List<ProgressPoint> points = new ArrayList<>();
    private int chartExerciseId = -1;

    public RecordsPanel(WorkoutService service) {
        this.service = service;
        Ui.page(this);
        table.setAutoCreateRowSorter(true);                    // click a header to sort, e.g. by 1-rep max
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(240);
        searchField.putClientProperty("JTextField.placeholderText", "Search by exercise");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { showRecords(); }
            @Override public void removeUpdate(DocumentEvent e) { showRecords(); }
            @Override public void changedUpdate(DocumentEvent e) { showRecords(); }
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadChart();                                   // the chart follows the selected exercise
            }
        });
        metricBox.addActionListener(e -> showChart());

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(Ui.row(searchField, Ui.muted("Est. 1RM = estimated one-rep max, weight x (1 + reps / 30) (Epley). "
                + "Best set = the highest reps x weight in one set.")), BorderLayout.NORTH);
        content.add(Ui.scroll(table), BorderLayout.CENTER);

        chartTitle.setFont(Theme.HEADING);
        JPanel chartHead = new JPanel(new BorderLayout());
        chartHead.setOpaque(false);
        chartHead.add(chartTitle, BorderLayout.WEST);
        chartHead.add(Ui.row(Ui.muted("Show"), metricBox, unitLabel), BorderLayout.EAST);
        RoundedPanel chartCard = new RoundedPanel(Theme.CARD);
        chartCard.setLayout(new BorderLayout(0, 8));
        chartCard.add(chartHead, BorderLayout.NORTH);
        chartCard.add(chart, BorderLayout.CENTER);
        chartCard.setPreferredSize(new Dimension(400, 280));

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.add(Ui.card("Personal records", null, content), BorderLayout.CENTER);
        body.add(chartCard, BorderLayout.SOUTH);

        add(Ui.header("Records", countLabel), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    public void refresh() {
        BackgroundTask.run(this, null, service::records, list -> {
            records = list;
            chartExerciseId = -1;                              // reload the chart too (data or unit may have changed)
            showRecords();
        }, null);
    }

    private void showRecords() {
        String words = searchField.getText().toLowerCase(Locale.ROOT).trim();
        model.setRowCount(0);
        shown = new ArrayList<>();
        for (PersonalRecord r : records) {
            if (!words.isEmpty() && !r.exercise().getName().toLowerCase(Locale.ROOT).contains(words)) {
                continue;
            }
            shown.add(r);
            model.addRow(new Object[]{r.exercise().getName(), r.exercise().getMuscle(), r.heaviest(), r.heaviestDate(),
                    r.estimatedOneRepMax(), r.mostReps(), r.bestSetVolume()});
        }
        countLabel.setText(TextFormat.plural(records.size(), "exercise") + " with a record, from completed workouts");
        table.setEmptyMessage(records.isEmpty() ? "No records yet. Finish a workout to set your first ones."
                : "No exercise matches your search.");
        if (!shown.isEmpty()) {
            table.setRowSelectionInterval(0, 0);               // chart the first exercise straight away
        } else {
            chartExerciseId = -1;
            points = new ArrayList<>();
            chartTitle.setText("Progress");
            showChart();
        }
    }

    /** Loads the selected exercise's history in the background, then draws it. */
    private void loadChart() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        Exercise exercise = shown.get(table.convertRowIndexToModel(viewRow)).exercise();   // the table may be sorted
        if (exercise.getId() == chartExerciseId) {
            return;
        }
        chartExerciseId = exercise.getId();
        chartTitle.setText("Progress: " + exercise.getName());
        BackgroundTask.run(this, null, () -> service.progress(exercise.getId()), list -> {
            if (exercise.getId() != chartExerciseId) {         // another exercise was picked meanwhile
                return;
            }
            points = list;
            showChart();
        }, null);
    }

    /** Draws the chosen measure of the loaded points, converted to kg or lb. */
    private void showChart() {
        Function<ProgressPoint, BigDecimal> measure = switch (metricBox.getSelectedIndex()) {
            case 1 -> ProgressPoint::heaviest;
            case 2 -> ProgressPoint::volume;
            default -> ProgressPoint::estimatedOneRepMax;
        };
        List<LocalDate> dates = new ArrayList<>();
        List<BigDecimal> values = new ArrayList<>();
        for (ProgressPoint p : points) {
            dates.add(p.date());
            values.add(Units.fromKg(measure.apply(p), Units.current()));
        }
        String what = METRICS[metricBox.getSelectedIndex()] + " (" + Units.label() + ")";
        unitLabel.setText("in " + Units.label() + ", one point per training day");
        chart.setData(dates, values, chartExerciseId < 0 ? "Select an exercise above to see its progress."
                : "No completed workouts with this exercise yet.");
        chart.setToolTipText(what + ", one point per training day");
    }
}
