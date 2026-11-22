package com.gymlog.ui;

import com.gymlog.dao.ExerciseDao;
import com.gymlog.dao.JdbcExerciseDao;
import com.gymlog.dao.JdbcWorkoutDao;
import com.gymlog.dao.WorkoutDao;
import com.gymlog.service.ExerciseService;
import com.gymlog.service.WorkoutService;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** The main window. It creates the DAOs and services and hands them to the panels. */
public class MainFrame extends JFrame {
    private final WorkoutService workoutService;
    private final ExercisePanel exercisePanel;
    private final WorkoutPanel workoutPanel;
    private final HistoryPanel historyPanel;
    private final JButton reportButton = new JButton("Report");

    public MainFrame() {
        super("GymLog - Simple Workout Logger");

        ExerciseDao exerciseDao = new JdbcExerciseDao();
        WorkoutDao workoutDao = new JdbcWorkoutDao();
        ExerciseService exerciseService = new ExerciseService(exerciseDao);
        workoutService = new WorkoutService(workoutDao, exerciseDao);

        exercisePanel = new ExercisePanel(exerciseService);
        workoutPanel = new WorkoutPanel(exerciseService, workoutService);
        historyPanel = new HistoryPanel(workoutService);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Exercises", exercisePanel);
        tabs.addTab("Workout", workoutPanel);
        tabs.addTab("History", historyPanel);
        tabs.addChangeListener(e -> {                        // always show fresh data when a tab opens
            switch (tabs.getSelectedIndex()) {
                case 0 -> exercisePanel.refresh();
                case 1 -> workoutPanel.refresh();
                default -> historyPanel.refresh();
            }
        });

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(reportButton);
        reportButton.addActionListener(e -> showReport());

        add(tabs, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);

        exercisePanel.refresh();
    }

    private void showReport() {
        String input = JOptionPane.showInputDialog(this, "Report date (yyyy-MM-dd):", LocalDate.now().toString());
        if (input == null) {
            return;
        }
        LocalDate date;
        try {
            date = LocalDate.parse(input.trim());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Use the date format yyyy-MM-dd.");
            return;
        }
        BackgroundTask.run(this, reportButton, () -> workoutService.progressReport(date), report -> {
            JTextArea text = new JTextArea(report.toText(), 12, 35);
            text.setEditable(false);
            text.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 13));
            JOptionPane.showMessageDialog(this, new JScrollPane(text), "Progress Report",
                    JOptionPane.INFORMATION_MESSAGE);
        }, null);
    }
}
