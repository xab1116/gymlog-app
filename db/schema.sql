-- GymLog schema (MySQL 8.0.16 or later, so CHECK constraints are enforced)
-- Fresh install:  mysql -u gym_user -p gymlog < db/schema.sql   then   < db/seed_data.sql
-- Upgrading instead? v1: migrate_v2.sql, seed_data.sql, migrate_v3.sql, migrate_v4.sql; v2: migrate_v3 and v4; v3: v4.

DROP TABLE IF EXISTS workout_set;
DROP TABLE IF EXISTS workout_exercise;
DROP TABLE IF EXISTS workout;
DROP TABLE IF EXISTS routine_exercise;
DROP TABLE IF EXISTS routine;
DROP TABLE IF EXISTS exercise;
DROP TABLE IF EXISTS muscle;
DROP TABLE IF EXISTS muscle_group;

CREATE TABLE muscle_group (
    id   INT         PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- a muscle belongs to exactly one group (Biceps -> Arms), so an exercise only needs to point to its muscle
CREATE TABLE muscle (
    id              INT         PRIMARY KEY,
    name            VARCHAR(30) NOT NULL UNIQUE,
    muscle_group_id INT         NOT NULL,
    CONSTRAINT fk_muscle_group FOREIGN KEY (muscle_group_id) REFERENCES muscle_group (id)
) ENGINE=InnoDB;

CREATE TABLE exercise (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(80)  NOT NULL UNIQUE,
    muscle_id    INT          NOT NULL,
    equipment    VARCHAR(30)  NULL,
    level        VARCHAR(12)  NULL,
    category     VARCHAR(30)  NULL,
    instructions TEXT         NULL,
    active       BOOLEAN      NOT NULL DEFAULT TRUE,
    -- the muscle decides the group, so an exercise can never be filed under the wrong group (BR-01)
    CONSTRAINT fk_exercise_muscle FOREIGN KEY (muscle_id) REFERENCES muscle (id),
    CONSTRAINT chk_level CHECK (level IS NULL OR level IN ('beginner', 'intermediate', 'expert'))
) ENGINE=InnoDB;

-- a routine is a saved plan: an ordered list of exercises with target sets and reps
CREATE TABLE routine (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(60) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE routine_exercise (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    routine_id  INT NOT NULL,
    exercise_id INT NOT NULL,
    position    INT NOT NULL,
    target_sets INT NOT NULL,
    target_reps INT NOT NULL,
    CONSTRAINT fk_routine_item_routine  FOREIGN KEY (routine_id)  REFERENCES routine (id) ON DELETE CASCADE,
    CONSTRAINT fk_routine_item_exercise FOREIGN KEY (exercise_id) REFERENCES exercise (id),
    CONSTRAINT uq_routine_exercise UNIQUE (routine_id, exercise_id),
    CONSTRAINT chk_target_sets CHECK (target_sets BETWEEN 1 AND 10),
    CONSTRAINT chk_target_reps CHECK (target_reps BETWEEN 1 AND 50)
) ENGINE=InnoDB;

CREATE TABLE workout (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    workout_date DATE         NOT NULL,
    status       VARCHAR(12)  NOT NULL,
    name         VARCHAR(60)  NULL,                 -- the routine's name, or NULL for an empty workout
    routine_id   INT          NULL,
    started_at   DATETIME     NULL,                 -- NULL only for workouts logged before v3
    finished_at  DATETIME     NULL,
    CONSTRAINT chk_workout_status CHECK (status IN ('IN_PROGRESS', 'COMPLETED')),
    CONSTRAINT fk_workout_routine FOREIGN KEY (routine_id) REFERENCES routine (id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- the exercises of a workout, in order (an exercise card exists before its first set is logged)
CREATE TABLE workout_exercise (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    workout_id  INT NOT NULL,
    exercise_id INT NOT NULL,
    position    INT NOT NULL,
    CONSTRAINT fk_workout_exercise_workout  FOREIGN KEY (workout_id)  REFERENCES workout (id),
    CONSTRAINT fk_workout_exercise_exercise FOREIGN KEY (exercise_id) REFERENCES exercise (id),
    CONSTRAINT uq_workout_exercise UNIQUE (workout_id, exercise_id)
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

-- Muscle groups and the muscles (subgroups) inside each one.
-- Reference data: the app reads this list for its drop-downs, and exercise.muscle_id must point to one of these rows.
INSERT INTO muscle_group (id, name) VALUES
    (1, 'Chest'), (2, 'Back'), (3, 'Shoulders'), (4, 'Arms'), (5, 'Legs'), (6, 'Core');

INSERT INTO muscle (id, name, muscle_group_id) VALUES
    (1,  'Chest',       1),
    (2,  'Lats',        2),
    (3,  'Middle Back', 2),
    (4,  'Lower Back',  2),
    (5,  'Delts',       3),
    (6,  'Traps',       3),
    (7,  'Neck',        3),
    (8,  'Biceps',      4),
    (9,  'Triceps',     4),
    (10, 'Forearms',    4),
    (11, 'Quadriceps',  5),
    (12, 'Hamstrings',  5),
    (13, 'Glutes',      5),
    (14, 'Calves',      5),
    (15, 'Adductors',   5),
    (16, 'Abductors',   5),
    (17, 'Abdominals',  6);
