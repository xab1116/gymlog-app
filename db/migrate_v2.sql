-- Upgrades a GymLog v1 database to v2 without losing workouts or sets.
-- Run once:  mysql -u gym_user -p gymlog < db/migrate_v2.sql   then   < db/seed_data.sql
-- v1 stored one of six group names in exercise.muscle_group; v2 points every exercise to a muscle (subgroup).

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

-- 1. new columns (muscle_id stays empty for a moment)
ALTER TABLE exercise DROP CHECK chk_muscle_group;
ALTER TABLE exercise
    MODIFY name VARCHAR(80) NOT NULL,
    ADD COLUMN muscle_id    INT         NULL AFTER name,
    ADD COLUMN equipment    VARCHAR(30) NULL AFTER muscle_id,
    ADD COLUMN level        VARCHAR(12) NULL AFTER equipment,
    ADD COLUMN category     VARCHAR(30) NULL AFTER level,
    ADD COLUMN instructions TEXT        NULL AFTER category;

-- 2. every old exercise gets the main muscle of its old group...
UPDATE exercise SET muscle_id = CASE muscle_group
    WHEN 'Chest'     THEN 1
    WHEN 'Back'      THEN 3
    WHEN 'Shoulders' THEN 5
    WHEN 'Arms'      THEN 8
    WHEN 'Legs'      THEN 11
    ELSE 17 END;

-- ...and a better match where the name makes it clear
UPDATE exercise SET muscle_id = 2  WHERE muscle_group = 'Back' AND (name LIKE '%pulldown%' OR name LIKE '%pull-up%' OR name LIKE '%pullup%' OR name LIKE 'lat %');
UPDATE exercise SET muscle_id = 12 WHERE muscle_group = 'Legs' AND (name LIKE '%deadlift%' OR name LIKE '%RDL%' OR name LIKE '%RLDL%' OR name LIKE '%leg curl%');
UPDATE exercise SET muscle_id = 9  WHERE muscle_group = 'Arms' AND (name LIKE '%tricep%' OR name LIKE '%pushdown%' OR name LIKE '%skull%' OR name LIKE '%dip%');
UPDATE exercise SET muscle_id = 14 WHERE muscle_group = 'Legs' AND name LIKE '%calf%';

-- 3. now every exercise has a muscle: make it required and drop the old column
ALTER TABLE exercise
    MODIFY muscle_id INT NOT NULL,
    ADD CONSTRAINT fk_exercise_muscle FOREIGN KEY (muscle_id) REFERENCES muscle (id),
    ADD CONSTRAINT chk_level CHECK (level IS NULL OR level IN ('beginner', 'intermediate', 'expert')),
    DROP COLUMN muscle_group;
