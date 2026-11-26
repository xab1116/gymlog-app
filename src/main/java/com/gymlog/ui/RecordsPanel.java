package com.gymlog.ui;

import com.gymlog.model.PersonalRecord;
import com.gymlog.service.WorkoutService;
import com.gymlog.util.TextFormat;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Records tab: the best sets of every exercise you have done in a completed workout. */
public class RecordsPanel extends JPanel {
    private final WorkoutService service;
    private final JTextField searchField = new JTextField(20);
    private final ReadOnlyTableModel model = new ReadOnlyTableModel(
            new String[]{"Exercise", "Muscle", "Heaviest (kg)", "On", "Est. 1RM (kg)", "Most reps",
                    "Best set (kg)"},
            new Class<?>[]{String.class, String.class, BigDecimal.class, LocalDate.class, BigDecimal.class,
                    Integer.class, BigDecimal.class});
    private final DataTable table = new DataTable(model);
    private final JLabel countLabel = new JLabel(" ");
    private List<PersonalRecord> records = new ArrayList<>();

    public RecordsPanel(WorkoutService service) {
        this.service = service;
        Ui.page(this);
        table.setAutoCreateRowSorter(true);                    // click a header to sort, e.g. by 1-rep max
        table.getColumnModel().getColumn(0).setPreferredWidth(240);
        searchField.putClientProperty("JTextField.placeholderText", "Search by exercise");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { showRecords(); }
            @Override public void removeUpdate(DocumentEvent e) { showRecords(); }
            @Override public void changedUpdate(DocumentEvent e) { showRecords(); }
        });

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(Ui.row(searchField, Ui.muted("Est. 1RM = estimated one-rep max, weight x (1 + reps / 30) (Epley). "
                + "Best set = the highest reps x kg in one set.")),
                BorderLayout.NORTH);
        content.add(Ui.scroll(table), BorderLayout.CENTER);

        add(Ui.header("Records", countLabel), BorderLayout.NORTH);
        add(Ui.card("Personal records", null, content), BorderLayout.CENTER);
    }

    public void refresh() {
        BackgroundTask.run(this, null, service::records, list -> {
            records = list;
            showRecords();
        }, null);
    }

    private void showRecords() {
        String words = searchField.getText().toLowerCase(Locale.ROOT).trim();
        model.setRowCount(0);
        for (PersonalRecord r : records) {
            if (!words.isEmpty() && !r.exercise().getName().toLowerCase(Locale.ROOT).contains(words)) {
                continue;
            }
            model.addRow(new Object[]{r.exercise().getName(), r.exercise().getMuscle(), r.heaviest(), r.heaviestDate(),
                    r.estimatedOneRepMax(), r.mostReps(), r.bestSetVolume()});
        }
        countLabel.setText(TextFormat.plural(records.size(), "exercise") + " with a record, from completed workouts");
        table.setEmptyMessage(records.isEmpty() ? "No records yet. Finish a workout to set your first ones."
                : "No exercise matches your search.");
    }
}
