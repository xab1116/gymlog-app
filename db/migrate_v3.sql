-- Upgrades a GymLog v2 database to v3: routines, workout duration, and the exercises of each workout.
-- Run once:  mysql -u gym_user -p gymlog < db/migrate_v3.sql   (keeps every workout and set)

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

ALTER TABLE workout
    ADD COLUMN name        VARCHAR(60) NULL,
    ADD COLUMN routine_id  INT         NULL,
    ADD COLUMN started_at  DATETIME    NULL,
    ADD COLUMN finished_at DATETIME    NULL,
    ADD CONSTRAINT fk_workout_routine FOREIGN KEY (routine_id) REFERENCES routine (id) ON DELETE SET NULL;

CREATE TABLE workout_exercise (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    workout_id  INT NOT NULL,
    exercise_id INT NOT NULL,
    position    INT NOT NULL,
    CONSTRAINT fk_workout_exercise_workout  FOREIGN KEY (workout_id)  REFERENCES workout (id),
    CONSTRAINT fk_workout_exercise_exercise FOREIGN KEY (exercise_id) REFERENCES exercise (id),
    CONSTRAINT uq_workout_exercise UNIQUE (workout_id, exercise_id)
) ENGINE=InnoDB;

-- every old workout gets its exercises, in the order their first set was logged
INSERT INTO workout_exercise (workout_id, exercise_id, position)
SELECT workout_id, exercise_id, ROW_NUMBER() OVER (PARTITION BY workout_id ORDER BY MIN(id))
FROM workout_set
GROUP BY workout_id, exercise_id;

