# GymLog - Sets, Reps, and Weight Logger

A Java Swing + JDBC + MySQL application for logging gym workouts set by set.

## Screenshots
| Dashboard | Workout |
| --- | --- |
| ![Dashboard](documentation/screenshots/dashboard.png) | ![Workout](documentation/screenshots/workout.png) |

| Exercises | History |
| --- | --- |
| ![Exercises](documentation/screenshots/exercises.png) | ![History](documentation/screenshots/history.png) |

## Setup
1. Install JDK 21, Maven 3.9, and MySQL 8.0.16 or later.
2. Create the database and user:
   ```sql
   CREATE DATABASE gymlog;
   CREATE USER 'gym_user'@'localhost' IDENTIFIED BY 'change_me';
   GRANT ALL PRIVILEGES ON gymlog.* TO 'gym_user'@'localhost';
   ```
3. Load the tables and (optionally) the starter exercises:
   ```
   mysql -u gym_user -p gymlog < db/schema.sql
   mysql -u gym_user -p gymlog < db/seed_data.sql
   ```
   Note: schema.sql drops and recreates the tables, so running it again erases all data.
4. Copy `config/config.properties.example` to `config/config.properties` and edit it.
5. Build and run **from the project folder** (the app reads `config/config.properties` from the current folder):
   ```
   mvn clean package
   java -jar target/gymlog.jar
   ```
   In NetBeans: File > Open Project, choose this folder, then Run.

## Project layout
```
src/main/java/com/gymlog/
  Main.java
  ui/         MainFrame, DashboardPanel, WorkoutPanel, ExercisePanel, HistoryPanel, BackgroundTask,
              ReadOnlyTableModel, DataTable, Theme, NavButton, RoundedPanel, StatCard, WeekBarChart, YearCalendar
  util/       TextFormat (plurals, kg numbers, relative dates; no database work)
  service/    ExerciseService, WorkoutService
  model/      Exercise, Workout, WorkoutSet, WorkoutStatus, DashboardStats, LastSet
  dao/        ExerciseDao, JdbcExerciseDao, WorkoutDao, JdbcWorkoutDao, DbConnection
  exception/  ValidationException, DomainException, NotFoundException, DataAccessException
  report/     ProgressReport
db/           schema.sql, seed_data.sql
```

## Screens
A dark sidebar (MainFrame + CardLayout) switches between Dashboard, Workout, Exercises, and History.
The Dashboard shows totals for completed workouts (workouts, sets, reps, volume = reps x weight in kg),
a bar chart of completed workouts per day this week, and a yearly workout calendar.
The cards, chart, and calendar are drawn with paintComponent / Graphics2D (no chart library).
Data path: DashboardPanel.refresh() -> BackgroundTask -> WorkoutService.dashboardStats() / completedPerDayThisWeek() /
completedPerDayInYear() -> JdbcWorkoutDao.findCompletedTotals() / countCompletedPerDay() -> MySQL.
The dashboard sits in a scroll pane and the calendar squares shrink on a small window, so the app fits a
1280 x 720 projector (minimum window size 1024 x 640).

On the Workout screen, Edit Set changes the reps and weight of the selected set, and a "Last time" line shows the
newest set of the picked exercise from a completed workout.
Data paths: WorkoutPanel.editSet() -> BackgroundTask -> WorkoutService.editSet() -> JdbcWorkoutDao.updateSet() -> MySQL;
WorkoutPanel.loadLastTime() -> BackgroundTask -> WorkoutService.lastTime() -> JdbcWorkoutDao.findLastCompletedSet() -> MySQL.

On the History screen, From and To dates (yyyy-MM-dd) filter the list; both empty means no date filter.
Data path: HistoryPanel.refresh() -> BackgroundTask -> WorkoutService.findAll(status, from, to)
-> JdbcWorkoutDao.findByDate() (or findAll() with no dates) -> MySQL.

## Business rules
| ID | Rule | Where |
| --- | --- | --- |
| BR-01 | Exercise name unique and not blank (max 50 characters); muscle group from the fixed list | ExerciseService.add()/update(), UNIQUE constraint, chk_muscle_group CHECK |
| BR-02 | Reps per set 1 to 50 | WorkoutPanel reps drop-downs (only offer 1 to 50), WorkoutService.parseReps() in addSet()/editSet(), CHECK constraint |
| BR-03 | Weight 0 to 500 kg, 0 = bodyweight | WorkoutService.parseWeight() in addSet()/editSet(), CHECK constraint |
| BR-04 | Only active exercises can be logged | WorkoutService.addSet() |
| BR-05 | Only one workout can be in progress at a time | WorkoutService.start() |
| BR-06 | Sets change (add, edit, remove) only while IN_PROGRESS; status moves IN_PROGRESS to COMPLETED only | WorkoutStatus.isEditable()/canTransitionTo(), WorkoutService.addSet()/editSet()/removeSet()/finish() |
| BR-07 | An exercise with logged sets cannot be deleted (deactivate it instead) | ExerciseService.delete() |
| BR-08 | At most 40 sets per workout | WorkoutService.addSet() |

## Credits
- Project structure and business-rule format: [QuickBite template](https://github.com/robitussin/quickbites) (robitussin/quickbites)
- UI design principles: [emilkowalski/skills](https://github.com/emilkowalski/skills) (MIT)
- Dashboard concept (stat cards, week chart, workout calendar): [Marko1310/workoutTracker](https://github.com/Marko1310/workoutTracker)
