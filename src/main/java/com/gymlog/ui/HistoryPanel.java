package com.gymlog.ui;

import com.gymlog.model.Workout;
import com.gymlog.service.WorkoutService;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** History tab: see all saved workouts. */
public class HistoryPanel extends JPanel {
    private final WorkoutService service;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"No.", "Date", "Status", "Volume (kg)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public HistoryPanel(WorkoutService service) {
        this.service = service;
        setLayout(new BorderLayout(5, 5));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        bottom.add(refreshButton);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refresh());
    }

    public void refresh() {
        BackgroundTask.run(this, null, service::findAll, workouts -> {
            model.setRowCount(0);
            for (Workout workout : workouts) {
                model.addRow(new Object[]{workout.getId(), workout.getDate(), workout.getStatus(),
                        workout.getTotalVolume().toPlainString()});
            }
        }, null);
    }
}
