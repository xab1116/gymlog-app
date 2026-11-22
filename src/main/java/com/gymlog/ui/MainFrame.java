package com.gymlog.ui;

import com.gymlog.dao.ExerciseDao;
import com.gymlog.dao.JdbcExerciseDao;
import com.gymlog.dao.JdbcWorkoutDao;
import com.gymlog.dao.WorkoutDao;
import com.gymlog.service.ExerciseService;
import com.gymlog.service.WorkoutService;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;

/** The main window. It creates the DAOs and services and hands them to the panels. */
public class MainFrame extends JFrame {
    private final WorkoutService workoutService;
    private final ExercisePanel exercisePanel;
    private final WorkoutPanel workoutPanel;
    private final HistoryPanel historyPanel;
    private final DashboardPanel dashboardPanel;
    private final JButton reportButton = new JButton("Progress Report");

    public MainFrame() {
        super("GymLog - Sets, Reps, and Weight Logger");

        ExerciseDao exerciseDao = new JdbcExerciseDao();
        WorkoutDao workoutDao = new JdbcWorkoutDao();
        ExerciseService exerciseService = new ExerciseService(exerciseDao);
        workoutService = new WorkoutService(workoutDao, exerciseDao);

        workoutPanel = new WorkoutPanel(workoutService, exerciseService);
        exercisePanel = new ExercisePanel(exerciseService);
        historyPanel = new HistoryPanel(workoutService);
        dashboardPanel = new DashboardPanel(workoutService);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Workout", workoutPanel);
        tabs.addTab("Exercises", exercisePanel);
        tabs.addTab("History", historyPanel);
        tabs.addTab("Dashboard", dashboardPanel);
        tabs.addChangeListener(e -> {                        // always show fresh data when a tab opens
            switch (tabs.getSelectedIndex()) {
                case 0 -> workoutPanel.refresh();
                case 1 -> exercisePanel.refresh();
                case 2 -> historyPanel.refresh();
                default -> dashboardPanel.refresh();
            }
        });

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(reportButton);
        reportButton.addActionListener(e -> showReport());

        add(tabs, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 760);                                  // room for the chart and calendar
        setLocationRelativeTo(null);

        workoutPanel.refresh();
    }

    private void showReport() {
        JTextField fromField = new JTextField(LocalDate.now().minusDays(30).toString(), 10);
        JTextField toField = new JTextField(LocalDate.now().toString(), 10);
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("From (yyyy-MM-dd):"));
        panel.add(fromField);
        panel.add(new JLabel("To (yyyy-MM-dd):"));
        panel.add(toField);

        int answer = JOptionPane.showConfirmDialog(this, panel, "Progress Report",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        String from = fromField.getText();
        String to = toField.getText();
        BackgroundTask.run(this, reportButton, () -> workoutService.report(from, to), report -> {
            JTextArea text = new JTextArea(report.toText(), 18, 45);
            text.setEditable(false);
            text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            JOptionPane.showMessageDialog(this, new JScrollPane(text), "Progress Report",
                    JOptionPane.INFORMATION_MESSAGE);
        }, null);
    }
}
