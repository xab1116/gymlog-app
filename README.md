# GymLog

[![build](https://github.com/xab1116/gymlog-app/actions/workflows/ci.yml/badge.svg?branch=resume)](https://github.com/xab1116/gymlog-app/actions/workflows/ci.yml)

A desktop workout logger for the gym: log every set (exercise, reps, weight) as you train, review your history,
and see your progress on a dashboard. Built with **Java 21, Swing, JDBC, and MySQL 8**, in a layered
architecture with business rules enforced in the service layer and in the database.

| Home | Workout |
| --- | --- |
| ![Home](documentation/screenshots/home.png) | ![Workout](documentation/screenshots/workout.png) |

| Routines | Records |
| --- | --- |
| ![Routines](documentation/screenshots/routines.png) | ![Records](documentation/screenshots/records.png) |

| History | Dashboard |
| --- | --- |
| ![History](documentation/screenshots/history.png) | ![Dashboard](documentation/screenshots/dashboard.png) |

| Exercise library | Exercise search | Finish summary |
| --- | --- | --- |
| ![Exercises](documentation/screenshots/exercises.png) | ![Exercise search](documentation/screenshots/picker.png) | ![Summary](documentation/screenshots/summary.png) |

## Features
- **Home screen** (where the app opens): start or continue a workout, start one of your routines, this week's count,
  and your last workout with its muscle split.
- **Workouts made of exercise cards.** Start an empty workout or a routine, add exercises with a search box
  (type any part of the name: "incl db" finds Incline Dumbbell Press), and log each set inside its exercise's card.
  Each card shows the routine target ("4 x 8, 3 of 4 sets done") and what you lifted last time, and pre-fills the next set.
- **Rest timer:** after every set a countdown starts (30 s to 5 min, remembered), with +15 s and Skip, and a beep
  when the rest is over.
- **Live logging and a running clock.** A workout is saved the moment you start it and every set the moment you add
  it, so closing the app never loses a workout; the header shows the time since you started.
- **Finish summary:** duration, sets, volume, and the **muscle split** (share of sets per muscle group).
- **Routines:** create, rename, and delete routines; add exercises with target sets and reps; reorder them; start one.
- **Records:** for every exercise, the heaviest weight (and when), estimated one-rep max (Epley), most reps, and best set,
  plus a **progress chart** (estimated 1RM, heaviest set, or volume per training day), drawn with Graphics2D.
- **History** with status and date filters, workout name and duration; double-click a workout for its summary.
- **Exercise library of 870+ exercises** from the open [free-exercise-db](https://github.com/yuhonas/free-exercise-db),
  each with its muscle, equipment, level, category, and step-by-step instructions (double-click a row).
- **Muscle groups with subgroups:** Chest; Back (Lats, Middle Back, Lower Back); Shoulders (Delts, Traps, Neck);
  Arms (Biceps, Triceps, Forearms); Legs (Quadriceps, Hamstrings, Glutes, Calves, Adductors, Abductors);
  Core (Abdominals).
- **One spelling for every name:** Pull-Up (never Pullups / Pull Ups), Hammer Curl, One-Arm, EZ-Bar. The library is
  cleaned by `db/names.py`, and names you type get the same rules, so "push up" is caught as a duplicate of Push-Up.
- **Your own exercises** can be added, but only with a muscle that belongs to the chosen group: the form only offers
  that group's muscles, the service checks it, and a foreign key in the database makes a wrong pair impossible.
- **kg or lb:** switch the unit from the sidebar (remembered between runs). Everything is stored in kg, so
  switching never changes your data; what you see and type is converted (the 500 kg limit becomes 1,102.3 lb).
- **Dashboard** with totals, a weekly bar chart, and a GitHub-style yearly calendar, drawn with Graphics2D.
- **Responsive UI:** database work never runs on the Swing thread, and the app fails fast with a clear message when
  the database is unreachable (5 s login timeout).

## Tech stack
| | |
| --- | --- |
| Language | Java 21 (records, switch expressions, pattern matching for instanceof) |
| UI | Swing, FlatLaf, custom Graphics2D components, SwingWorker for background work |
| Data | MySQL 8, JDBC with PreparedStatement and try-with-resources, one transaction for multi-table deletes |
| Build | Maven (shade plugin builds one runnable jar) |
| Tests | JUnit 5, 107 tests, run by GitHub Actions on every push |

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
| BR-09 | A workout has each exercise at most once, at most 20 exercises, active ones only | `WorkoutService.addExercise()`, `uq_workout_exercise` |
| BR-10 | Routine name unique (any case), max 60 characters; at most 15 exercises, each once; targets 1-10 sets of 1-50 reps | `RoutineService`, UNIQUE, `uq_routine_exercise`, `chk_target_sets`, `chk_target_reps` |

## Database
```
muscle_group (id, name)                         Chest, Back, Shoulders, Arms, Legs, Core
muscle       (id, name, muscle_group_id FK)     17 subgroups, e.g. Biceps -> Arms
exercise     (id, name UNIQUE, muscle_id FK, equipment, level CHECK, category, instructions, active)
routine          (id, name UNIQUE)
routine_exercise (id, routine_id FK cascade, exercise_id FK, position, target_sets CHECK, target_reps CHECK)
workout          (id, workout_date, status CHECK, name, routine_id FK set null, started_at, finished_at)
workout_exercise (id, workout_id FK, exercise_id FK, position)   -- the exercise cards of a workout
workout_set      (id, workout_id FK, exercise_id FK, reps CHECK 1-50, weight_kg CHECK 0-500)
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
3. Load the tables, the 870+ exercises, and three starter routines (run from the project folder):
   ```
   mysql -u gym_user -p gymlog < db/schema.sql
   mysql -u gym_user -p gymlog < db/seed_data.sql
   mysql -u gym_user -p gymlog < db/starter_routines.sql
   ```
   `schema.sql` drops and recreates the tables, so running it again erases all data.
   Upgrading an older database instead (keeps your workouts): from v1 run `migrate_v2.sql`, the seed,
   `migrate_v3.sql`, then `migrate_v4.sql`; from v2 run `migrate_v3.sql` and `migrate_v4.sql`; from v3 only
   `migrate_v4.sql` (and optionally `starter_routines.sql`).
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
107 JUnit 5 tests cover every business rule (BR-01 to BR-10), routines, exercise cards, workout duration, the muscle
split, personal records (including the Epley one-rep max), progress per day, kg/lb conversion, the history date filter, and the status rules. They run against in-memory DAOs in `src/test`, so they need no database
and run in under a second. GitHub Actions runs them on every push.

## Project layout
```
src/main/java/com/gymlog/
  Main.java
  ui/         MainFrame, HomePanel, WorkoutPanel, RoutinesPanel, HistoryPanel, RecordsPanel, ExercisePanel,
              DashboardPanel, ExercisePicker, SummaryView, ProgressChart, RestTimer, BackgroundTask, Ui, Theme, DataTable,
              ReadOnlyTableModel, NavButton, RoundedPanel, StatCard, WeekBarChart, YearCalendar
  service/    ExerciseService, WorkoutService, RoutineService
  dao/        ExerciseDao, WorkoutDao, RoutineDao, JdbcExerciseDao, JdbcWorkoutDao, JdbcRoutineDao, DbConnection
  model/      Exercise, Muscle, Workout, WorkoutSet, WorkoutStatus, WorkoutExercise, WorkoutSummary, Routine,
              RoutineItem, PersonalRecord, ProgressPoint, LoggedSet, DashboardStats, LastSet
  exception/  ValidationException, DomainException, NotFoundException, DataAccessException
  report/     ProgressReport
  util/       TextFormat, Units, ExerciseNames
src/test/java/com/gymlog/   WorkoutServiceTest, WorkoutFlowTest, RoutineServiceTest, ExerciseServiceTest,
                            WorkoutStatusTest, in-memory fake DAOs
db/                         schema.sql, seed_data.sql (generated), generate_seed.py, names.py, starter_routines.sql,
                            migrate_v2.sql, migrate_v3.sql, migrate_v4.sql
```

## Background and credits
GymLog started as the final project for CS0070 Java Programming at FEU Tech, built by **Abdullah Banaag** and
**Kendrick Ethan De Vera** (the graded release is the `v1.1` tag). This `v2.0` version was extended by Abdullah
Banaag: a Home screen, workouts built from exercise cards with a search box, routines, personal records, workout
duration and muscle split, a redesigned UI with FlatLaf, a normalized exercise database with 870+ exercises and muscle
subgroups, a JUnit 5 test suite with in-memory DAOs, and continuous integration.

- Project structure and business-rule format: [QuickBite template](https://github.com/robitussin/quickbites)
- UI design principles: [emilkowalski/skills](https://github.com/emilkowalski/skills) (MIT)
- Dashboard concept (stat cards, week chart, workout calendar): [Marko1310/workoutTracker](https://github.com/Marko1310/workoutTracker)
- Exercise data: [free-exercise-db](https://github.com/yuhonas/free-exercise-db) by yuhonas (Unlicense, public domain)
- Look and feel: [FlatLaf](https://www.formdev.com/flatlaf/) (Apache 2.0)
