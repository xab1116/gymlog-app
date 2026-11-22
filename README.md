# GymLog - Simple Workout Logger

A small Java Swing + JDBC + MySQL application for logging gym workouts.
Started from the course's sample project structure (ui -> service -> dao -> MySQL), then adapted for gym logging.

## Setup
1. Install JDK 21, Maven 3.9, and MySQL 8.0.16 or later.
2. Create the database and user:
   ```sql
   CREATE DATABASE gymlog;
   CREATE USER 'gym_user'@'localhost' IDENTIFIED BY 'change_me';
   GRANT ALL PRIVILEGES ON gymlog.* TO 'gym_user'@'localhost';
   ```
3. Load the tables and (optionally) starter data:
   ```
   mysql -u gym_user -p gymlog < db/schema.sql
   mysql -u gym_user -p gymlog < db/seed_data.sql
   ```
4. Copy `config/config.properties.example` to `config/config.properties` and edit it.
5. Build and run **from the project folder** (the app reads `config/config.properties` from the current folder):
   ```
   mvn clean package
   java -jar target/gymlog.jar
   ```

## Project layout
```
src/main/java/com/gymlog/
  Main.java
  ui/         MainFrame, ExercisePanel, WorkoutPanel, HistoryPanel, BackgroundTask
  service/    ExerciseService, WorkoutService
  model/      Exercise, Workout, WorkoutSet, WorkoutStatus
  dao/        ExerciseDao, JdbcExerciseDao, WorkoutDao, JdbcWorkoutDao, DbConnection
  exception/  ValidationException, DomainException, NotFoundException, DataAccessException
  report/     ProgressReport
db/           schema.sql, seed_data.sql
```

## Business rules
| ID | Rule | Where |
| --- | --- | --- |
| BR-01 | Exercise name unique and not blank | ExerciseService, UNIQUE constraint |
| BR-02 | Reps per set 1 to 50 | WorkoutService, CHECK constraint |
| BR-03 | Weight 0 to 500 kg (0 = bodyweight) | WorkoutService |
| BR-04 | A workout needs at least one set | WorkoutService.saveWorkout() |
