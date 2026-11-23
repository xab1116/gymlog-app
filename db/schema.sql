-- GymLog schema (MySQL 8.0.16 or later, so CHECK constraints are enforced)
-- Run:  mysql -u gym_user -p gymlog < db/schema.sql

DROP TABLE IF EXISTS workout_set;
DROP TABLE IF EXISTS workout;
DROP TABLE IF EXISTS exercise;

CREATE TABLE exercise (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(50)  NOT NULL UNIQUE,
    muscle_group VARCHAR(20)  NOT NULL,
    active       BOOLEAN      NOT NULL DEFAULT TRUE,
    -- same list as ExerciseService.MUSCLE_GROUPS (BR-01)
    CONSTRAINT chk_muscle_group CHECK (muscle_group IN ('Chest', 'Back', 'Legs', 'Shoulders', 'Arms', 'Core'))
) ENGINE=InnoDB;

CREATE TABLE workout (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    workout_date DATE         NOT NULL,
    status       VARCHAR(12)  NOT NULL,
    CONSTRAINT chk_workout_status CHECK (status IN ('IN_PROGRESS', 'COMPLETED'))
) ENGINE=InnoDB;

CREATE TABLE workout_set (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    workout_id  INT           NOT NULL,
    exercise_id INT           NOT NULL,
    reps        INT           NOT NULL,
    weight_kg   DECIMAL(5,2)  NOT NULL,
    CONSTRAINT fk_set_workout  FOREIGN KEY (workout_id)  REFERENCES workout (id),
    CONSTRAINT fk_set_exercise FOREIGN KEY (exercise_id) REFERENCES exercise (id),
    CONSTRAINT chk_reps   CHECK (reps BETWEEN 1 AND 50),
    CONSTRAINT chk_weight CHECK (weight_kg BETWEEN 0 AND 500)
) ENGINE=InnoDB;
