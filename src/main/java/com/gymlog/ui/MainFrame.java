package com.gymlog.ui;

import com.gymlog.dao.ExerciseDao;
import com.gymlog.dao.JdbcExerciseDao;
import com.gymlog.dao.JdbcRoutineDao;
import com.gymlog.dao.RoutineDao;
import com.gymlog.dao.JdbcWorkoutDao;
import com.gymlog.dao.WorkoutDao;
import com.gymlog.service.ExerciseService;
import com.gymlog.service.RoutineService;
import com.gymlog.service.WorkoutService;
import com.gymlog.util.Units;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * The main window. It creates the DAOs and services and hands them to the panels.
 * A dark sidebar on the left picks which screen the CardLayout shows on the right.
 */
public class MainFrame extends JFrame {
    private static final String[] SCREENS = {"Home", "Workout", "Routines", "History", "Records", "Exercises", "Dashboard"};
    public static final String VERSION = "v2.0";                // shown under the logo and in the title; update with each git tag

    private final WorkoutService workoutService;
    private final HomePanel homePanel;
    private final RoutinesPanel routinesPanel;
    private final RecordsPanel recordsPanel;
    private final DashboardPanel dashboardPanel;
    private final ExercisePanel exercisePanel;
    private final WorkoutPanel workoutPanel;
    private final HistoryPanel historyPanel;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);   // holds all screens, shows one at a time
    private final List<NavButton> navButtons = new ArrayList<>();
    private final NavButton reportButton = new NavButton("Progress Report");
    private final NavButton unitButton = new NavButton(unitText());
    private String currentScreen = "Home";

    public MainFrame() {
        super("GymLog " + VERSION + " - Sets, Reps, and Weight Logger");

        ExerciseDao exerciseDao = new JdbcExerciseDao();
        WorkoutDao workoutDao = new JdbcWorkoutDao();
        RoutineDao routineDao = new JdbcRoutineDao();
        ExerciseService exerciseService = new ExerciseService(exerciseDao);
        RoutineService routineService = new RoutineService(routineDao, exerciseDao);
        workoutService = new WorkoutService(workoutDao, exerciseDao, routineDao);

        dashboardPanel = new DashboardPanel(workoutService);
        workoutPanel = new WorkoutPanel(workoutService, exerciseService, routineService);
        exercisePanel = new ExercisePanel(exerciseService);
        historyPanel = new HistoryPanel(workoutService);
        recordsPanel = new RecordsPanel(workoutService);
        // Home and Routines start workouts on the Workout screen, then switch to it
        IntConsumer startRoutine = id -> {
            workoutPanel.startRoutine(id);
            showScreen("Workout");
        };
        routinesPanel = new RoutinesPanel(routineService, exerciseService, startRoutine);
        homePanel = new HomePanel(workoutService, routineService, this::showScreen, () -> {
            workoutPanel.startEmpty();
            showScreen("Workout");
        }, startRoutine);

        // The dashboard sits in a scroll pane: on a small window (a 1280x720 projector) the calendar
        // is wider than the screen, so a scroll bar appears instead of the calendar being cut off.
        JScrollPane dashboardScroll = new JScrollPane(dashboardPanel);
        dashboardScroll.setBorder(null);
        dashboardScroll.getVerticalScrollBar().setUnitIncrement(16);     // normal mouse-wheel speed
        dashboardScroll.getHorizontalScrollBar().setUnitIncrement(16);
        content.add(homePanel, "Home");                      // the name is how CardLayout finds it
        content.add(workoutPanel, "Workout");
        content.add(routinesPanel, "Routines");
        content.add(historyPanel, "History");
        content.add(recordsPanel, "Records");
        content.add(exercisePanel, "Exercises");
        content.add(dashboardScroll, "Dashboard");

        reportButton.addActionListener(e -> showReport());
        unitButton.addActionListener(e -> switchUnit());

        add(buildSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        // Start at 1200 x 780, but never bigger than the usable screen (screen minus menu bar and dock).
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1200, screen.width), Math.min(780, screen.height));
        setMinimumSize(new Dimension(1024, 640));            // fits a 1280 x 720 projector
        setLocationRelativeTo(null);

        showScreen("Home");                                  // the app opens on the Home screen
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));   // items stacked top to bottom
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(210, 0));

        JLabel logo = new JLabel("GymLog");
        logo.setFont(Theme.LOGO);
        logo.setForeground(Color.WHITE);
        logo.setBorder(new EmptyBorder(28, 28, 2, 16));
        logo.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(logo);

        JLabel version = new JLabel(VERSION);                  // small and dim, right under the logo
        version.setFont(Theme.BODY);
        version.setForeground(Theme.SIDEBAR_TEXT);
        version.setBorder(new EmptyBorder(0, 28, 24, 16));
        version.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(version);

        for (String name : SCREENS) {
            NavButton button = new NavButton(name);
            button.addActionListener(e -> showScreen(name));
            navButtons.add(button);
            sidebar.add(button);
        }

        sidebar.add(Box.createVerticalGlue());               // pushes the report button to the bottom
        sidebar.add(unitButton);
        sidebar.add(reportButton);
        sidebar.add(Box.createVerticalStrut(20));
        return sidebar;
    }

    /** Shows one screen, highlights its sidebar button, and reloads its data. */
    private void showScreen(String name) {
        currentScreen = name;
        cardLayout.show(content, name);
        for (NavButton button : navButtons) {
            button.setActive(button.getText().equals(name));
        }
        switch (name) {                                      // always show fresh data when a screen opens
            case "Home" -> homePanel.refresh();
            case "Workout" -> workoutPanel.refresh();
            case "Routines" -> routinesPanel.refresh();
            case "History" -> historyPanel.refresh();
            case "Records" -> recordsPanel.refresh();
            case "Exercises" -> exercisePanel.refresh();
            default -> dashboardPanel.refresh();
        }
    }

    /** Switches between kg and lb (remembered for next time) and redraws the open screen in the new unit. */
    private void switchUnit() {
        Units.set(Units.current() == Units.WeightUnit.KG ? Units.WeightUnit.LB : Units.WeightUnit.KG);
        unitButton.setText(unitText());
        showScreen(currentScreen);
        content.repaint();                                   // table headers read the unit when they paint
    }

    private static String unitText() {
        return "Units: " + Units.label() + "  (switch)";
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
            JTextArea text = new JTextArea(report.toText(), 20, 102);  // 102 columns fit an 80-character name
            text.setEditable(false);
            text.setFont(Theme.REPORT);
            JOptionPane.showMessageDialog(this, new JScrollPane(text), "Progress Report",
                    JOptionPane.INFORMATION_MESSAGE);
        }, null);
    }
}
