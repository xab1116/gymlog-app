# GymLog

[![build](https://github.com/xabx6/gymlog-app/actions/workflows/ci.yml/badge.svg?branch=resume)](https://github.com/xabx6/gymlog-app/actions/workflows/ci.yml)

A desktop workout logger for the gym: log every set (exercise, reps, weight) as you train, review your history,
and see your progress on a dashboard. Built with **Java 21, Swing, JDBC, and MySQL 8**, in a layered
architecture with business rules enforced in the service layer and in the database.

| Dashboard | Workout |
| --- | --- |
| ![Dashboard](documentation/screenshots/dashboard.png) | ![Workout](documentation/screenshots/workout.png) |

| Exercises | History |
| --- | --- |
| ![Exercises](documentation/screenshots/exercises.png) | ![History](documentation/screenshots/history.png) |

| Exercise details |
| --- |
| ![Exercise details](documentation/screenshots/details.png) |

## Features
- **Live set logging.** A workout is saved the moment you start it and every set the moment you add it, so closing
  the app (or a crash) never loses a workout.
- **Edit and remove sets**, finish or discard a workout, with a "Last time" hint showing your previous set of the
  same exercise.
- **Dashboard** with totals, a weekly bar chart, and a GitHub-style yearly calendar, all drawn with Graphics2D
  (no chart library).
- **History** with status and date-range filters, and a **progress report** (personal records and volume per
  muscle group).
- **Exercise library of 870+ exercises** from the open [free-exercise-db](https://github.com/yuhonas/free-exercise-db),
  each with its muscle, equipment, level, category, and step-by-step instructions (double-click a row).
- **Muscle groups with subgroups:** Chest; Back (Lats, Middle Back, Lower Back); Shoulders (Delts, Traps, Neck);
  Arms (Biceps, Triceps, Forearms); Legs (Quadriceps, Hamstrings, Glutes, Calves, Adductors, Abductors);
  Core (Abdominals). Filter by group, then by muscle.
- **Your own exercises** can be added, but only with a muscle that belongs to the chosen group: the form only offers
  that group's muscles, the service checks it, and a foreign key in the database makes a wrong pair impossible.
  Exercises with history are deactivated, not deleted.
- **Responsive UI:** database work never runs on the Swing thread, and the app fails fast with a clear message when
  the database is unreachable (5 s login timeout).
- **Modern look** with FlatLaf, one shared theme, and the same card layout on every screen.

## Tech stack
| | |
| --- | --- |
| Language | Java 21 (records, switch expressions, pattern matching for instanceof) |
| UI | Swing, FlatLaf, custom Graphics2D components, SwingWorker for background work |
| Data | MySQL 8, JDBC with PreparedStatement and try-with-resources, one transaction for multi-table deletes |
| Build | Maven (shade plugin builds one runnable jar) |
| Tests | JUnit 5, 53 tests, run by GitHub Actions on every push |

## Architecture
```
 ui  (Swing panels)  ──►  service  (business rules)  ──►  dao interfaces  ──►  Jdbc*Dao  ──►  MySQL
        │                                                                          │
        └── BackgroundTask (SwingWorker): every database call runs off the EDT     └── the only place with SQL
```
- **Layers with one job each.** Panels only show data and read input; services hold every rule and user message;
  DAOs hold all SQL. The UI never talks to the database directly.
- **DAO interfaces** (`WorkoutDao`, `ExerciseDao`) keep the services independent of JDBC. The tests swap in
  in-memory implementations, so the business rules are tested without a database.
- **Errors by kind.** `ValidationException`, `DomainException`, and `NotFoundException` are checked exceptions with a
  message for the user; `DataAccessException` is unchecked and wraps `SQLException`, so JDBC never leaks upward.
- **Defense in depth.** Important rules are enforced three times: the UI prevents the mistake (for example the reps
  drop-down only offers 1 to 50), the service refuses it with a message, and a database CHECK constraint is the last line.

## Business rules
| ID | Rule | Enforced in |
| --- | --- | --- |
| BR-01 | Exercise name unique (any case) and not blank, max 80 characters; the muscle must belong to the chosen group; equipment from a fixed list | `ExerciseService`, UNIQUE, `fk_exercise_muscle` |
| BR-02 | Reps per set 1 to 50 | reps drop-down, `WorkoutService.parseReps()`, `chk_reps` |
| BR-03 | Weight 0 to 500 kg (0 = bodyweight) | `WorkoutService.parseWeight()`, `chk_weight` |
| BR-04 | Only active exercises can be logged | `WorkoutService.addSet()` |
| BR-05 | Only one workout in progress at a time | `WorkoutService.start()` |
| BR-06 | Sets change only while IN_PROGRESS; status only moves IN_PROGRESS to COMPLETED | `WorkoutStatus`, `WorkoutService` |
| BR-07 | An exercise with logged sets cannot be deleted (deactivate it instead) | `ExerciseService.delete()` |
| BR-08 | At most 40 sets per workout | `WorkoutService.addSet()` |

## Database
```
muscle_group (id, name)                         Chest, Back, Shoulders, Arms, Legs, Core
muscle       (id, name, muscle_group_id FK)     17 subgroups, e.g. Biceps -> Arms
exercise     (id, name UNIQUE, muscle_id FK, equipment, level CHECK, category, instructions, active)
workout      (id, workout_date, status CHECK)
workout_set  (id, workout_id FK, exercise_id FK, reps CHECK 1-50, weight_kg CHECK 0-500)
```
An exercise points to one muscle, and the muscle decides the group, so the group is never stored twice and can never
disagree with the muscle. `db/seed_data.sql` is generated from free-exercise-db by `db/generate_seed.py`.

## Getting started
1. Install JDK 21, Maven 3.9, and MySQL 8.0.16 or later.
2. Create the database and a user (as the MySQL admin):
   ```sql
   CREATE DATABASE gymlog;
   CREATE USER 'gym_user'@'localhost' IDENTIFIED BY 'change_me';
   GRANT ALL PRIVILEGES ON gymlog.* TO 'gym_user'@'localhost';
   ```
3. Load the tables and the 870+ exercises (run from the project folder):
   ```
   mysql -u gym_user -p gymlog < db/schema.sql
   mysql -u gym_user -p gymlog < db/seed_data.sql
   ```
   `schema.sql` drops and recreates the tables, so running it again erases all data.
   Upgrading a v1 database? Run `db/migrate_v2.sql` instead of `schema.sql` (it keeps your workouts), then the seed.
4. Copy `config/config.properties.example` to `config/config.properties` and fill in your password.
   This file is gitignored, so credentials never reach the repository.
5. Build and run **from the project folder** (the app reads `config/config.properties` from the current folder):
   ```
   mvn clean package
   java -jar target/gymlog.jar
   ```

## Tests
```
mvn test
```
53 JUnit 5 tests cover every business rule (BR-01 to BR-08, including the muscle-must-match-group rule), editing
and removing sets, the history date filter, the last-time hint, and the status rules. They run against in-memory DAOs in `src/test`, so they need no database
and run in under a second. GitHub Actions runs them on every push.

## Project layout
```
src/main/java/com/gymlog/
  Main.java
  ui/         MainFrame, DashboardPanel, WorkoutPanel, ExercisePanel, HistoryPanel, BackgroundTask, Ui, Theme,
              DataTable, ReadOnlyTableModel, NavButton, RoundedPanel, StatCard, WeekBarChart, YearCalendar
  service/    ExerciseService, WorkoutService
  dao/        ExerciseDao, WorkoutDao, JdbcExerciseDao, JdbcWorkoutDao, DbConnection
  model/      Exercise, Muscle, Workout, WorkoutSet, WorkoutStatus, DashboardStats, LastSet
  exception/  ValidationException, DomainException, NotFoundException, DataAccessException
  report/     ProgressReport
  util/       TextFormat
src/test/java/com/gymlog/   WorkoutServiceTest, ExerciseServiceTest, WorkoutStatusTest, in-memory fake DAOs
db/                         schema.sql, seed_data.sql (generated), generate_seed.py, migrate_v2.sql
```

## Background and credits
GymLog started as the final project for CS0070 Java Programming at FEU Tech, built by **Abdullah Banaag** and
**Kendrick Ethan De Vera** (the graded release is the `v1.1` tag). This `v2.0` version was extended by Abdullah
Banaag: a redesigned UI with FlatLaf and a shared card layout on every screen, a normalized exercise database with
870+ exercises and muscle subgroups, aligned table headers, a JUnit 5 test suite with in-memory DAOs, and continuous
integration.

- Project structure and business-rule format: [QuickBite template](https://github.com/robitussin/quickbites)
- UI design principles: [emilkowalski/skills](https://github.com/emilkowalski/skills) (MIT)
- Dashboard concept (stat cards, week chart, workout calendar): [Marko1310/workoutTracker](https://github.com/Marko1310/workoutTracker)
- Exercise data: [free-exercise-db](https://github.com/yuhonas/free-exercise-db) by yuhonas (Unlicense, public domain)
- Look and feel: [FlatLaf](https://www.formdev.com/flatlaf/) (Apache 2.0)
