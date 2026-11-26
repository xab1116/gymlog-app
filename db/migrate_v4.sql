-- Upgrades a GymLog v3 database to v4: one consistent spelling for exercise names (see db/names.py),
-- e.g. Pullups / Pull Ups / Pullup -> Pull-Up, Hammer Curls -> Hammer Curl, One Arm -> One-Arm.
-- Run once:  mysql -u gym_user -p gymlog < db/migrate_v4.sql      (keeps every workout, set, and routine)
--
-- Each rename is safe even if you already made an exercise with the new name yourself:
-- then the old exercise's sets, cards, and routine entries move to yours, and the old one is deleted.

START TRANSACTION;

-- Ankle On The Knee  ->  Ankle on the Knee
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Ankle On The Knee');
SET @new = (SELECT id FROM exercise WHERE name = 'Ankle on the Knee' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Ankle on the Knee' WHERE id = @old AND @new IS NULL;

-- Around The Worlds  ->  Around the Worlds
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Around The Worlds');
SET @new = (SELECT id FROM exercise WHERE name = 'Around the Worlds' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Around the Worlds' WHERE id = @old AND @new IS NULL;

-- Back Flyes - With Bands  ->  Back Fly - With Bands
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Back Flyes - With Bands');
SET @new = (SELECT id FROM exercise WHERE name = 'Back Fly - With Bands' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Back Fly - With Bands' WHERE id = @old AND @new IS NULL;

-- Barbell Bench Press - Medium Grip  ->  Barbell Bench Press - Medium-Grip
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Barbell Bench Press - Medium Grip');
SET @new = (SELECT id FROM exercise WHERE name = 'Barbell Bench Press - Medium-Grip' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Barbell Bench Press - Medium-Grip' WHERE id = @old AND @new IS NULL;

-- Barbell Curls Lying Against An Incline  ->  Barbell Curl Lying Against an Incline
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Barbell Curls Lying Against An Incline');
SET @new = (SELECT id FROM exercise WHERE name = 'Barbell Curl Lying Against an Incline' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Barbell Curl Lying Against an Incline' WHERE id = @old AND @new IS NULL;

-- Barbell Incline Bench Press - Medium Grip  ->  Barbell Incline Bench Press - Medium-Grip
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Barbell Incline Bench Press - Medium Grip');
SET @new = (SELECT id FROM exercise WHERE name = 'Barbell Incline Bench Press - Medium-Grip' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Barbell Incline Bench Press - Medium-Grip' WHERE id = @old AND @new IS NULL;

-- Barbell Shrug Behind The Back  ->  Barbell Shrug Behind the Back
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Barbell Shrug Behind The Back');
SET @new = (SELECT id FROM exercise WHERE name = 'Barbell Shrug Behind the Back' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Barbell Shrug Behind the Back' WHERE id = @old AND @new IS NULL;

-- Barbell Squat To A Bench  ->  Barbell Squat to a Bench
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Barbell Squat To A Bench');
SET @new = (SELECT id FROM exercise WHERE name = 'Barbell Squat to a Bench' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Barbell Squat to a Bench' WHERE id = @old AND @new IS NULL;

-- Barbell Step Ups  ->  Barbell Step-Up
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Barbell Step Ups');
SET @new = (SELECT id FROM exercise WHERE name = 'Barbell Step-Up' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Barbell Step-Up' WHERE id = @old AND @new IS NULL;

-- Bench Dips  ->  Bench Dip
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Bench Dips');
SET @new = (SELECT id FROM exercise WHERE name = 'Bench Dip' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Bench Dip' WHERE id = @old AND @new IS NULL;

-- Bent Over Barbell Row  ->  Bent-Over Barbell Row
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Bent Over Barbell Row');
SET @new = (SELECT id FROM exercise WHERE name = 'Bent-Over Barbell Row' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Bent-Over Barbell Row' WHERE id = @old AND @new IS NULL;

-- Bent Over Dumbbell Rear Delt Raise With Head On Bench  ->  Bent-Over Dumbbell Rear Delt Raise with Head on Bench
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Bent Over Dumbbell Rear Delt Raise With Head On Bench');
SET @new = (SELECT id FROM exercise WHERE name = 'Bent-Over Dumbbell Rear Delt Raise with Head on Bench' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Bent-Over Dumbbell Rear Delt Raise with Head on Bench' WHERE id = @old AND @new IS NULL;

-- Bent Over Low-Pulley Side Lateral  ->  Bent-Over Low-Pulley Side Lateral
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Bent Over Low-Pulley Side Lateral');
SET @new = (SELECT id FROM exercise WHERE name = 'Bent-Over Low-Pulley Side Lateral' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Bent-Over Low-Pulley Side Lateral' WHERE id = @old AND @new IS NULL;

-- Bent Over One-Arm Long Bar Row  ->  Bent-Over One-Arm Long Bar Row
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Bent Over One-Arm Long Bar Row');
SET @new = (SELECT id FROM exercise WHERE name = 'Bent-Over One-Arm Long Bar Row' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Bent-Over One-Arm Long Bar Row' WHERE id = @old AND @new IS NULL;

-- Bent Over Two-Arm Long Bar Row  ->  Bent-Over Two-Arm Long Bar Row
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Bent Over Two-Arm Long Bar Row');
SET @new = (SELECT id FROM exercise WHERE name = 'Bent-Over Two-Arm Long Bar Row' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Bent-Over Two-Arm Long Bar Row' WHERE id = @old AND @new IS NULL;

-- Bent Over Two-Dumbbell Row  ->  Bent-Over Two-Dumbbell Row
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Bent Over Two-Dumbbell Row');
SET @new = (SELECT id FROM exercise WHERE name = 'Bent-Over Two-Dumbbell Row' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Bent-Over Two-Dumbbell Row' WHERE id = @old AND @new IS NULL;

-- Bent Over Two-Dumbbell Row With Palms In  ->  Bent-Over Two-Dumbbell Row with Palms In
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Bent Over Two-Dumbbell Row With Palms In');
SET @new = (SELECT id FROM exercise WHERE name = 'Bent-Over Two-Dumbbell Row with Palms In' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Bent-Over Two-Dumbbell Row with Palms In' WHERE id = @old AND @new IS NULL;

-- Bodyweight Flyes  ->  Bodyweight Fly
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Bodyweight Flyes');
SET @new = (SELECT id FROM exercise WHERE name = 'Bodyweight Fly' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Bodyweight Fly' WHERE id = @old AND @new IS NULL;

-- Bosu Ball Cable Crunch With Side Bends  ->  Bosu Ball Cable Crunch with Side Bends
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Bosu Ball Cable Crunch With Side Bends');
SET @new = (SELECT id FROM exercise WHERE name = 'Bosu Ball Cable Crunch with Side Bends' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Bosu Ball Cable Crunch with Side Bends' WHERE id = @old AND @new IS NULL;

-- Bottoms-Up Clean From The Hang Position  ->  Bottoms-Up Clean from the Hang Position
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Bottoms-Up Clean From The Hang Position');
SET @new = (SELECT id FROM exercise WHERE name = 'Bottoms-Up Clean from the Hang Position' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Bottoms-Up Clean from the Hang Position' WHERE id = @old AND @new IS NULL;

-- Bradford/Rocky Presses  ->  Bradford/Rocky Press
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Bradford/Rocky Presses');
SET @new = (SELECT id FROM exercise WHERE name = 'Bradford/Rocky Press' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Bradford/Rocky Press' WHERE id = @old AND @new IS NULL;

-- Cable Deadlifts  ->  Cable Deadlift
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Cable Deadlifts');
SET @new = (SELECT id FROM exercise WHERE name = 'Cable Deadlift' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Cable Deadlift' WHERE id = @old AND @new IS NULL;

-- Cable Hammer Curls - Rope Attachment  ->  Cable Hammer Curl - Rope Attachment
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Cable Hammer Curls - Rope Attachment');
SET @new = (SELECT id FROM exercise WHERE name = 'Cable Hammer Curl - Rope Attachment' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Cable Hammer Curl - Rope Attachment' WHERE id = @old AND @new IS NULL;

-- Cable One Arm Tricep Extension  ->  Cable One-Arm Tricep Extension
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Cable One Arm Tricep Extension');
SET @new = (SELECT id FROM exercise WHERE name = 'Cable One-Arm Tricep Extension' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Cable One-Arm Tricep Extension' WHERE id = @old AND @new IS NULL;

-- Cable Rope Rear-Delt Rows  ->  Cable Rope Rear-Delt Row
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Cable Rope Rear-Delt Rows');
SET @new = (SELECT id FROM exercise WHERE name = 'Cable Rope Rear-Delt Row' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Cable Rope Rear-Delt Row' WHERE id = @old AND @new IS NULL;

-- Cable Shrugs  ->  Cable Shrug
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Cable Shrugs');
SET @new = (SELECT id FROM exercise WHERE name = 'Cable Shrug' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Cable Shrug' WHERE id = @old AND @new IS NULL;

-- Calf Press On The Leg Press Machine  ->  Calf Press on the Leg Press Machine
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Calf Press On The Leg Press Machine');
SET @new = (SELECT id FROM exercise WHERE name = 'Calf Press on the Leg Press Machine' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Calf Press on the Leg Press Machine' WHERE id = @old AND @new IS NULL;

-- Calf Raise On A Dumbbell  ->  Calf Raise on a Dumbbell
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Calf Raise On A Dumbbell');
SET @new = (SELECT id FROM exercise WHERE name = 'Calf Raise on a Dumbbell' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Calf Raise on a Dumbbell' WHERE id = @old AND @new IS NULL;

-- Calf Raises - With Bands  ->  Calf Raise - With Bands
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Calf Raises - With Bands');
SET @new = (SELECT id FROM exercise WHERE name = 'Calf Raise - With Bands' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Calf Raise - With Bands' WHERE id = @old AND @new IS NULL;

-- Chest And Front Of Shoulder Stretch  ->  Chest and Front of Shoulder Stretch
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Chest And Front Of Shoulder Stretch');
SET @new = (SELECT id FROM exercise WHERE name = 'Chest and Front of Shoulder Stretch' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Chest and Front of Shoulder Stretch' WHERE id = @old AND @new IS NULL;

-- Chin To Chest Stretch  ->  Chin to Chest Stretch
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Chin To Chest Stretch');
SET @new = (SELECT id FROM exercise WHERE name = 'Chin to Chest Stretch' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Chin to Chest Stretch' WHERE id = @old AND @new IS NULL;

-- Close-Grip EZ Bar Curl  ->  Close-Grip EZ-Bar Curl
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Close-Grip EZ Bar Curl');
SET @new = (SELECT id FROM exercise WHERE name = 'Close-Grip EZ-Bar Curl' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Close-Grip EZ-Bar Curl' WHERE id = @old AND @new IS NULL;

-- Concentration Curls  ->  Concentration Curl
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Concentration Curls');
SET @new = (SELECT id FROM exercise WHERE name = 'Concentration Curl' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Concentration Curl' WHERE id = @old AND @new IS NULL;

-- Crunch - Legs On Exercise Ball  ->  Crunch - Legs on Exercise Ball
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Crunch - Legs On Exercise Ball');
SET @new = (SELECT id FROM exercise WHERE name = 'Crunch - Legs on Exercise Ball' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Crunch - Legs on Exercise Ball' WHERE id = @old AND @new IS NULL;

-- Crunches  ->  Crunch
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Crunches');
SET @new = (SELECT id FROM exercise WHERE name = 'Crunch' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Crunch' WHERE id = @old AND @new IS NULL;

-- Decline Close-Grip Bench To Skull Crusher  ->  Decline Close-Grip Bench to Skull Crusher
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Decline Close-Grip Bench To Skull Crusher');
SET @new = (SELECT id FROM exercise WHERE name = 'Decline Close-Grip Bench to Skull Crusher' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Decline Close-Grip Bench to Skull Crusher' WHERE id = @old AND @new IS NULL;

-- Decline Dumbbell Flyes  ->  Decline Dumbbell Fly
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Decline Dumbbell Flyes');
SET @new = (SELECT id FROM exercise WHERE name = 'Decline Dumbbell Fly' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Decline Dumbbell Fly' WHERE id = @old AND @new IS NULL;

-- Decline EZ Bar Triceps Extension  ->  Decline EZ-Bar Triceps Extension
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Decline EZ Bar Triceps Extension');
SET @new = (SELECT id FROM exercise WHERE name = 'Decline EZ-Bar Triceps Extension' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Decline EZ-Bar Triceps Extension' WHERE id = @old AND @new IS NULL;

-- Dips - Chest Version  ->  Dip - Chest Version
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Dips - Chest Version');
SET @new = (SELECT id FROM exercise WHERE name = 'Dip - Chest Version' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Dip - Chest Version' WHERE id = @old AND @new IS NULL;

-- Dips - Triceps Version  ->  Dip - Triceps Version
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Dips - Triceps Version');
SET @new = (SELECT id FROM exercise WHERE name = 'Dip - Triceps Version' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Dip - Triceps Version' WHERE id = @old AND @new IS NULL;

-- Donkey Calf Raises  ->  Donkey Calf Raise
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Donkey Calf Raises');
SET @new = (SELECT id FROM exercise WHERE name = 'Donkey Calf Raise' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Donkey Calf Raise' WHERE id = @old AND @new IS NULL;

-- Dumbbell Bench Press with Neutral Grip  ->  Dumbbell Bench Press with Neutral-Grip
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Dumbbell Bench Press with Neutral Grip');
SET @new = (SELECT id FROM exercise WHERE name = 'Dumbbell Bench Press with Neutral-Grip' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Dumbbell Bench Press with Neutral-Grip' WHERE id = @old AND @new IS NULL;

-- Dumbbell Flyes  ->  Dumbbell Fly
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Dumbbell Flyes');
SET @new = (SELECT id FROM exercise WHERE name = 'Dumbbell Fly' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Dumbbell Fly' WHERE id = @old AND @new IS NULL;

-- Dumbbell Lunges  ->  Dumbbell Lunge
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Dumbbell Lunges');
SET @new = (SELECT id FROM exercise WHERE name = 'Dumbbell Lunge' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Dumbbell Lunge' WHERE id = @old AND @new IS NULL;

-- Dumbbell Squat To A Bench  ->  Dumbbell Squat to a Bench
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Dumbbell Squat To A Bench');
SET @new = (SELECT id FROM exercise WHERE name = 'Dumbbell Squat to a Bench' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Dumbbell Squat to a Bench' WHERE id = @old AND @new IS NULL;

-- Dumbbell Step Ups  ->  Dumbbell Step-Up
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Dumbbell Step Ups');
SET @new = (SELECT id FROM exercise WHERE name = 'Dumbbell Step-Up' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Dumbbell Step-Up' WHERE id = @old AND @new IS NULL;

-- Elevated Cable Rows  ->  Elevated Cable Row
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Elevated Cable Rows');
SET @new = (SELECT id FROM exercise WHERE name = 'Elevated Cable Row' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Elevated Cable Row' WHERE id = @old AND @new IS NULL;

-- Finger Curls  ->  Finger Curl
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Finger Curls');
SET @new = (SELECT id FROM exercise WHERE name = 'Finger Curl' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Finger Curl' WHERE id = @old AND @new IS NULL;

-- Flat Bench Cable Flyes  ->  Flat Bench Cable Fly
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Flat Bench Cable Flyes');
SET @new = (SELECT id FROM exercise WHERE name = 'Flat Bench Cable Fly' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Flat Bench Cable Fly' WHERE id = @old AND @new IS NULL;

-- Flexor Incline Dumbbell Curls  ->  Flexor Incline Dumbbell Curl
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Flexor Incline Dumbbell Curls');
SET @new = (SELECT id FROM exercise WHERE name = 'Flexor Incline Dumbbell Curl' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Flexor Incline Dumbbell Curl' WHERE id = @old AND @new IS NULL;

-- Frog Sit-Ups  ->  Frog Sit-Up
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Frog Sit-Ups');
SET @new = (SELECT id FROM exercise WHERE name = 'Frog Sit-Up' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Frog Sit-Up' WHERE id = @old AND @new IS NULL;

-- Front Barbell Squat To A Bench  ->  Front Barbell Squat to a Bench
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Front Barbell Squat To A Bench');
SET @new = (SELECT id FROM exercise WHERE name = 'Front Barbell Squat to a Bench' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Front Barbell Squat to a Bench' WHERE id = @old AND @new IS NULL;

-- Front Leg Raises  ->  Front Leg Raise
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Front Leg Raises');
SET @new = (SELECT id FROM exercise WHERE name = 'Front Leg Raise' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Front Leg Raise' WHERE id = @old AND @new IS NULL;

-- Front Raise And Pullover  ->  Front Raise and Pullover
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Front Raise And Pullover');
SET @new = (SELECT id FROM exercise WHERE name = 'Front Raise and Pullover' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Front Raise and Pullover' WHERE id = @old AND @new IS NULL;

-- Front Squats With Two Kettlebells  ->  Front Squat with Two Kettlebells
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Front Squats With Two Kettlebells');
SET @new = (SELECT id FROM exercise WHERE name = 'Front Squat with Two Kettlebells' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Front Squat with Two Kettlebells' WHERE id = @old AND @new IS NULL;

-- Gironda Sternum Chins  ->  Gironda Sternum Chin-Up
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Gironda Sternum Chins');
SET @new = (SELECT id FROM exercise WHERE name = 'Gironda Sternum Chin-Up' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Gironda Sternum Chin-Up' WHERE id = @old AND @new IS NULL;

-- Hammer Curls  ->  Hammer Curl
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Hammer Curls');
SET @new = (SELECT id FROM exercise WHERE name = 'Hammer Curl' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Hammer Curl' WHERE id = @old AND @new IS NULL;

-- Handstand Push-Ups  ->  Handstand Push-Up
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Handstand Push-Ups');
SET @new = (SELECT id FROM exercise WHERE name = 'Handstand Push-Up' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Handstand Push-Up' WHERE id = @old AND @new IS NULL;

-- High Cable Curls  ->  High Cable Curl
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'High Cable Curls');
SET @new = (SELECT id FROM exercise WHERE name = 'High Cable Curl' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'High Cable Curl' WHERE id = @old AND @new IS NULL;

-- Hug A Ball  ->  Hug a Ball
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Hug A Ball');
SET @new = (SELECT id FROM exercise WHERE name = 'Hug a Ball' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Hug a Ball' WHERE id = @old AND @new IS NULL;

-- Hug Knees To Chest  ->  Hug Knees to Chest
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Hug Knees To Chest');
SET @new = (SELECT id FROM exercise WHERE name = 'Hug Knees to Chest' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Hug Knees to Chest' WHERE id = @old AND @new IS NULL;

-- Hyperextensions (Back Extensions)  ->  Hyperextensions (Back Extension)
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Hyperextensions (Back Extensions)');
SET @new = (SELECT id FROM exercise WHERE name = 'Hyperextensions (Back Extension)' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Hyperextensions (Back Extension)' WHERE id = @old AND @new IS NULL;

-- Hyperextensions With No Hyperextension Bench  ->  Hyperextensions with No Hyperextension Bench
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Hyperextensions With No Hyperextension Bench');
SET @new = (SELECT id FROM exercise WHERE name = 'Hyperextensions with No Hyperextension Bench' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Hyperextensions with No Hyperextension Bench' WHERE id = @old AND @new IS NULL;

-- Incline Dumbbell Bench With Palms Facing In  ->  Incline Dumbbell Bench with Palms Facing In
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Incline Dumbbell Bench With Palms Facing In');
SET @new = (SELECT id FROM exercise WHERE name = 'Incline Dumbbell Bench with Palms Facing In' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Incline Dumbbell Bench with Palms Facing In' WHERE id = @old AND @new IS NULL;

-- Incline Dumbbell Flyes  ->  Incline Dumbbell Fly
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Incline Dumbbell Flyes');
SET @new = (SELECT id FROM exercise WHERE name = 'Incline Dumbbell Fly' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Incline Dumbbell Fly' WHERE id = @old AND @new IS NULL;

-- Incline Dumbbell Flyes - With A Twist  ->  Incline Dumbbell Fly - With a Twist
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Incline Dumbbell Flyes - With A Twist');
SET @new = (SELECT id FROM exercise WHERE name = 'Incline Dumbbell Fly - With a Twist' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Incline Dumbbell Fly - With a Twist' WHERE id = @old AND @new IS NULL;

-- Incline Hammer Curls  ->  Incline Hammer Curl
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Incline Hammer Curls');
SET @new = (SELECT id FROM exercise WHERE name = 'Incline Hammer Curl' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Incline Hammer Curl' WHERE id = @old AND @new IS NULL;

-- Incline Push-Up Reverse Grip  ->  Incline Push-Up Reverse-Grip
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Incline Push-Up Reverse Grip');
SET @new = (SELECT id FROM exercise WHERE name = 'Incline Push-Up Reverse-Grip' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Incline Push-Up Reverse-Grip' WHERE id = @old AND @new IS NULL;

-- Isometric Neck Exercise - Front And Back  ->  Isometric Neck Exercise - Front and Back
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Isometric Neck Exercise - Front And Back');
SET @new = (SELECT id FROM exercise WHERE name = 'Isometric Neck Exercise - Front and Back' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Isometric Neck Exercise - Front and Back' WHERE id = @old AND @new IS NULL;

-- Jefferson Squats  ->  Jefferson Squat
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Jefferson Squats');
SET @new = (SELECT id FROM exercise WHERE name = 'Jefferson Squat' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Jefferson Squat' WHERE id = @old AND @new IS NULL;

-- Kettlebell One-Legged Deadlift  ->  Kettlebell One-Leg Deadlift
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Kettlebell One-Legged Deadlift');
SET @new = (SELECT id FROM exercise WHERE name = 'Kettlebell One-Leg Deadlift' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Kettlebell One-Leg Deadlift' WHERE id = @old AND @new IS NULL;

-- Kettlebell Pass Between The Legs  ->  Kettlebell Pass Between the Legs
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Kettlebell Pass Between The Legs');
SET @new = (SELECT id FROM exercise WHERE name = 'Kettlebell Pass Between the Legs' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Kettlebell Pass Between the Legs' WHERE id = @old AND @new IS NULL;

-- Knee Across The Body  ->  Knee Across the Body
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Knee Across The Body');
SET @new = (SELECT id FROM exercise WHERE name = 'Knee Across the Body' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Knee Across the Body' WHERE id = @old AND @new IS NULL;

-- Knee/Hip Raise On Parallel Bars  ->  Knee/Hip Raise on Parallel Bars
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Knee/Hip Raise On Parallel Bars');
SET @new = (SELECT id FROM exercise WHERE name = 'Knee/Hip Raise on Parallel Bars' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Knee/Hip Raise on Parallel Bars' WHERE id = @old AND @new IS NULL;

-- Kneeling Cable Crunch With Alternating Oblique Twists  ->  Kneeling Cable Crunch with Alternating Oblique Twists
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Kneeling Cable Crunch With Alternating Oblique Twists');
SET @new = (SELECT id FROM exercise WHERE name = 'Kneeling Cable Crunch with Alternating Oblique Twists' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Kneeling Cable Crunch with Alternating Oblique Twists' WHERE id = @old AND @new IS NULL;

-- Leg Extensions  ->  Leg Extension
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Leg Extensions');
SET @new = (SELECT id FROM exercise WHERE name = 'Leg Extension' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Leg Extension' WHERE id = @old AND @new IS NULL;

-- Looking At Ceiling  ->  Looking at Ceiling
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Looking At Ceiling');
SET @new = (SELECT id FROM exercise WHERE name = 'Looking at Ceiling' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Looking at Ceiling' WHERE id = @old AND @new IS NULL;

-- Low Pulley Row To Neck  ->  Low Pulley Row to Neck
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Low Pulley Row To Neck');
SET @new = (SELECT id FROM exercise WHERE name = 'Low Pulley Row to Neck' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Low Pulley Row to Neck' WHERE id = @old AND @new IS NULL;

-- Lying Close-Grip Bar Curl On High Pulley  ->  Lying Close-Grip Bar Curl on High Pulley
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Lying Close-Grip Bar Curl On High Pulley');
SET @new = (SELECT id FROM exercise WHERE name = 'Lying Close-Grip Bar Curl on High Pulley' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Lying Close-Grip Bar Curl on High Pulley' WHERE id = @old AND @new IS NULL;

-- Lying Close-Grip Barbell Triceps Extension Behind The Head  ->  Lying Close-Grip Barbell Triceps Extension Behind the Head
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Lying Close-Grip Barbell Triceps Extension Behind The Head');
SET @new = (SELECT id FROM exercise WHERE name = 'Lying Close-Grip Barbell Triceps Extension Behind the Head' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Lying Close-Grip Barbell Triceps Extension Behind the Head' WHERE id = @old AND @new IS NULL;

-- Lying Close-Grip Barbell Triceps Press To Chin  ->  Lying Close-Grip Barbell Triceps Press to Chin
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Lying Close-Grip Barbell Triceps Press To Chin');
SET @new = (SELECT id FROM exercise WHERE name = 'Lying Close-Grip Barbell Triceps Press to Chin' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Lying Close-Grip Barbell Triceps Press to Chin' WHERE id = @old AND @new IS NULL;

-- Lying Leg Curls  ->  Lying Leg Curl
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Lying Leg Curls');
SET @new = (SELECT id FROM exercise WHERE name = 'Lying Leg Curl' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Lying Leg Curl' WHERE id = @old AND @new IS NULL;

-- Machine Preacher Curls  ->  Machine Preacher Curl
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Machine Preacher Curls');
SET @new = (SELECT id FROM exercise WHERE name = 'Machine Preacher Curl' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Machine Preacher Curl' WHERE id = @old AND @new IS NULL;

-- Narrow Stance Hack Squats  ->  Narrow Stance Hack Squat
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Narrow Stance Hack Squats');
SET @new = (SELECT id FROM exercise WHERE name = 'Narrow Stance Hack Squat' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Narrow Stance Hack Squat' WHERE id = @old AND @new IS NULL;

-- Narrow Stance Squats  ->  Narrow Stance Squat
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Narrow Stance Squats');
SET @new = (SELECT id FROM exercise WHERE name = 'Narrow Stance Squat' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Narrow Stance Squat' WHERE id = @old AND @new IS NULL;

-- Oblique Crunches  ->  Oblique Crunch
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Oblique Crunches');
SET @new = (SELECT id FROM exercise WHERE name = 'Oblique Crunch' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Oblique Crunch' WHERE id = @old AND @new IS NULL;

-- Oblique Crunches - On The Floor  ->  Oblique Crunch - On the Floor
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Oblique Crunches - On The Floor');
SET @new = (SELECT id FROM exercise WHERE name = 'Oblique Crunch - On the Floor' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Oblique Crunch - On the Floor' WHERE id = @old AND @new IS NULL;

-- One Arm Against Wall  ->  One-Arm Against Wall
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One Arm Against Wall');
SET @new = (SELECT id FROM exercise WHERE name = 'One-Arm Against Wall' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One-Arm Against Wall' WHERE id = @old AND @new IS NULL;

-- One Arm Chin-Up  ->  One-Arm Chin-Up
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One Arm Chin-Up');
SET @new = (SELECT id FROM exercise WHERE name = 'One-Arm Chin-Up' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One-Arm Chin-Up' WHERE id = @old AND @new IS NULL;

-- One Arm Dumbbell Bench Press  ->  One-Arm Dumbbell Bench Press
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One Arm Dumbbell Bench Press');
SET @new = (SELECT id FROM exercise WHERE name = 'One-Arm Dumbbell Bench Press' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One-Arm Dumbbell Bench Press' WHERE id = @old AND @new IS NULL;

-- One Arm Dumbbell Preacher Curl  ->  One-Arm Dumbbell Preacher Curl
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One Arm Dumbbell Preacher Curl');
SET @new = (SELECT id FROM exercise WHERE name = 'One-Arm Dumbbell Preacher Curl' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One-Arm Dumbbell Preacher Curl' WHERE id = @old AND @new IS NULL;

-- One Arm Floor Press  ->  One-Arm Floor Press
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One Arm Floor Press');
SET @new = (SELECT id FROM exercise WHERE name = 'One-Arm Floor Press' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One-Arm Floor Press' WHERE id = @old AND @new IS NULL;

-- One Arm Lat Pulldown  ->  One-Arm Lat Pulldown
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One Arm Lat Pulldown');
SET @new = (SELECT id FROM exercise WHERE name = 'One-Arm Lat Pulldown' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One-Arm Lat Pulldown' WHERE id = @old AND @new IS NULL;

-- One Arm Pronated Dumbbell Triceps Extension  ->  One-Arm Pronated Dumbbell Triceps Extension
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One Arm Pronated Dumbbell Triceps Extension');
SET @new = (SELECT id FROM exercise WHERE name = 'One-Arm Pronated Dumbbell Triceps Extension' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One-Arm Pronated Dumbbell Triceps Extension' WHERE id = @old AND @new IS NULL;

-- One Arm Supinated Dumbbell Triceps Extension  ->  One-Arm Supinated Dumbbell Triceps Extension
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One Arm Supinated Dumbbell Triceps Extension');
SET @new = (SELECT id FROM exercise WHERE name = 'One-Arm Supinated Dumbbell Triceps Extension' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One-Arm Supinated Dumbbell Triceps Extension' WHERE id = @old AND @new IS NULL;

-- One Knee To Chest  ->  One Knee to Chest
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One Knee To Chest');
SET @new = (SELECT id FROM exercise WHERE name = 'One Knee to Chest' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One Knee to Chest' WHERE id = @old AND @new IS NULL;

-- One Leg Barbell Squat  ->  One-Leg Barbell Squat
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One Leg Barbell Squat');
SET @new = (SELECT id FROM exercise WHERE name = 'One-Leg Barbell Squat' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One-Leg Barbell Squat' WHERE id = @old AND @new IS NULL;

-- One-Arm Kettlebell Military Press To The Side  ->  One-Arm Kettlebell Military Press to the Side
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One-Arm Kettlebell Military Press To The Side');
SET @new = (SELECT id FROM exercise WHERE name = 'One-Arm Kettlebell Military Press to the Side' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One-Arm Kettlebell Military Press to the Side' WHERE id = @old AND @new IS NULL;

-- One-Arm Kettlebell Swings  ->  One-Arm Kettlebell Swing
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One-Arm Kettlebell Swings');
SET @new = (SELECT id FROM exercise WHERE name = 'One-Arm Kettlebell Swing' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One-Arm Kettlebell Swing' WHERE id = @old AND @new IS NULL;

-- One-Arm Overhead Kettlebell Squats  ->  One-Arm Overhead Kettlebell Squat
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One-Arm Overhead Kettlebell Squats');
SET @new = (SELECT id FROM exercise WHERE name = 'One-Arm Overhead Kettlebell Squat' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One-Arm Overhead Kettlebell Squat' WHERE id = @old AND @new IS NULL;

-- One-Legged Cable Kickback  ->  One-Leg Cable Kickback
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'One-Legged Cable Kickback');
SET @new = (SELECT id FROM exercise WHERE name = 'One-Leg Cable Kickback' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'One-Leg Cable Kickback' WHERE id = @old AND @new IS NULL;

-- Pallof Press With Rotation  ->  Pallof Press with Rotation
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Pallof Press With Rotation');
SET @new = (SELECT id FROM exercise WHERE name = 'Pallof Press with Rotation' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Pallof Press with Rotation' WHERE id = @old AND @new IS NULL;

-- Palms-Down Dumbbell Wrist Curl Over A Bench  ->  Palms-Down Dumbbell Wrist Curl over a Bench
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Palms-Down Dumbbell Wrist Curl Over A Bench');
SET @new = (SELECT id FROM exercise WHERE name = 'Palms-Down Dumbbell Wrist Curl over a Bench' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Palms-Down Dumbbell Wrist Curl over a Bench' WHERE id = @old AND @new IS NULL;

-- Palms-Down Wrist Curl Over A Bench  ->  Palms-Down Wrist Curl over a Bench
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Palms-Down Wrist Curl Over A Bench');
SET @new = (SELECT id FROM exercise WHERE name = 'Palms-Down Wrist Curl over a Bench' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Palms-Down Wrist Curl over a Bench' WHERE id = @old AND @new IS NULL;

-- Palms-Up Barbell Wrist Curl Over A Bench  ->  Palms-Up Barbell Wrist Curl over a Bench
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Palms-Up Barbell Wrist Curl Over A Bench');
SET @new = (SELECT id FROM exercise WHERE name = 'Palms-Up Barbell Wrist Curl over a Bench' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Palms-Up Barbell Wrist Curl over a Bench' WHERE id = @old AND @new IS NULL;

-- Palms-Up Dumbbell Wrist Curl Over A Bench  ->  Palms-Up Dumbbell Wrist Curl over a Bench
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Palms-Up Dumbbell Wrist Curl Over A Bench');
SET @new = (SELECT id FROM exercise WHERE name = 'Palms-Up Dumbbell Wrist Curl over a Bench' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Palms-Up Dumbbell Wrist Curl over a Bench' WHERE id = @old AND @new IS NULL;

-- Pin Presses  ->  Pin Press
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Pin Presses');
SET @new = (SELECT id FROM exercise WHERE name = 'Pin Press' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Pin Press' WHERE id = @old AND @new IS NULL;

-- Plyo Kettlebell Pushups  ->  Plyo Kettlebell Push-Up
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Plyo Kettlebell Pushups');
SET @new = (SELECT id FROM exercise WHERE name = 'Plyo Kettlebell Push-Up' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Plyo Kettlebell Push-Up' WHERE id = @old AND @new IS NULL;

-- Plyo Push-up  ->  Plyo Push-Up
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Plyo Push-up');
SET @new = (SELECT id FROM exercise WHERE name = 'Plyo Push-Up' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Plyo Push-Up' WHERE id = @old AND @new IS NULL;

-- Pullups  ->  Pull-Up
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Pullups');
SET @new = (SELECT id FROM exercise WHERE name = 'Pull-Up' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Pull-Up' WHERE id = @old AND @new IS NULL;

-- Push Up to Side Plank  ->  Push-Up to Side Plank
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Push Up to Side Plank');
SET @new = (SELECT id FROM exercise WHERE name = 'Push-Up to Side Plank' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Push-Up to Side Plank' WHERE id = @old AND @new IS NULL;

-- Push-Ups - Close Triceps Position  ->  Push-Up - Close Triceps Position
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Push-Ups - Close Triceps Position');
SET @new = (SELECT id FROM exercise WHERE name = 'Push-Up - Close Triceps Position' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Push-Up - Close Triceps Position' WHERE id = @old AND @new IS NULL;

-- Push-Ups With Feet Elevated  ->  Push-Up with Feet Elevated
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Push-Ups With Feet Elevated');
SET @new = (SELECT id FROM exercise WHERE name = 'Push-Up with Feet Elevated' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Push-Up with Feet Elevated' WHERE id = @old AND @new IS NULL;

-- Push-Ups With Feet On An Exercise Ball  ->  Push-Up with Feet on an Exercise Ball
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Push-Ups With Feet On An Exercise Ball');
SET @new = (SELECT id FROM exercise WHERE name = 'Push-Up with Feet on an Exercise Ball' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Push-Up with Feet on an Exercise Ball' WHERE id = @old AND @new IS NULL;

-- Pushups  ->  Push-Up
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Pushups');
SET @new = (SELECT id FROM exercise WHERE name = 'Push-Up' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Push-Up' WHERE id = @old AND @new IS NULL;

-- Pushups (Close and Wide Hand Positions)  ->  Push-Up (Close and Wide Hand Positions)
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Pushups (Close and Wide Hand Positions)');
SET @new = (SELECT id FROM exercise WHERE name = 'Push-Up (Close and Wide Hand Positions)' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Push-Up (Close and Wide Hand Positions)' WHERE id = @old AND @new IS NULL;

-- Rear Leg Raises  ->  Rear Leg Raise
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Rear Leg Raises');
SET @new = (SELECT id FROM exercise WHERE name = 'Rear Leg Raise' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Rear Leg Raise' WHERE id = @old AND @new IS NULL;

-- Reverse Barbell Preacher Curls  ->  Reverse Barbell Preacher Curl
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Reverse Barbell Preacher Curls');
SET @new = (SELECT id FROM exercise WHERE name = 'Reverse Barbell Preacher Curl' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Reverse Barbell Preacher Curl' WHERE id = @old AND @new IS NULL;

-- Reverse Flyes  ->  Reverse Fly
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Reverse Flyes');
SET @new = (SELECT id FROM exercise WHERE name = 'Reverse Fly' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Reverse Fly' WHERE id = @old AND @new IS NULL;

-- Reverse Flyes With External Rotation  ->  Reverse Fly with External Rotation
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Reverse Flyes With External Rotation');
SET @new = (SELECT id FROM exercise WHERE name = 'Reverse Fly with External Rotation' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Reverse Fly with External Rotation' WHERE id = @old AND @new IS NULL;

-- Reverse Grip Bent-Over Rows  ->  Reverse-Grip Bent-Over Row
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Reverse Grip Bent-Over Rows');
SET @new = (SELECT id FROM exercise WHERE name = 'Reverse-Grip Bent-Over Row' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Reverse-Grip Bent-Over Row' WHERE id = @old AND @new IS NULL;

-- Reverse Grip Triceps Pushdown  ->  Reverse-Grip Triceps Pushdown
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Reverse Grip Triceps Pushdown');
SET @new = (SELECT id FROM exercise WHERE name = 'Reverse-Grip Triceps Pushdown' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Reverse-Grip Triceps Pushdown' WHERE id = @old AND @new IS NULL;

-- Reverse Machine Flyes  ->  Reverse Machine Fly
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Reverse Machine Flyes');
SET @new = (SELECT id FROM exercise WHERE name = 'Reverse Machine Fly' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Reverse Machine Fly' WHERE id = @old AND @new IS NULL;

-- Reverse Plate Curls  ->  Reverse Plate Curl
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Reverse Plate Curls');
SET @new = (SELECT id FROM exercise WHERE name = 'Reverse Plate Curl' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Reverse Plate Curl' WHERE id = @old AND @new IS NULL;

-- Ring Dips  ->  Ring Dip
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Ring Dips');
SET @new = (SELECT id FROM exercise WHERE name = 'Ring Dip' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Ring Dip' WHERE id = @old AND @new IS NULL;

-- Rocky Pull-Ups/Pulldowns  ->  Rocky Pull-Up/Pulldown
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Rocky Pull-Ups/Pulldowns');
SET @new = (SELECT id FROM exercise WHERE name = 'Rocky Pull-Up/Pulldown' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Rocky Pull-Up/Pulldown' WHERE id = @old AND @new IS NULL;

-- Round The World Shoulder Stretch  ->  Round the World Shoulder Stretch
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Round The World Shoulder Stretch');
SET @new = (SELECT id FROM exercise WHERE name = 'Round the World Shoulder Stretch' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Round the World Shoulder Stretch' WHERE id = @old AND @new IS NULL;

-- Seated Cable Rows  ->  Seated Cable Row
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Seated Cable Rows');
SET @new = (SELECT id FROM exercise WHERE name = 'Seated Cable Row' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Seated Cable Row' WHERE id = @old AND @new IS NULL;

-- Seated One-arm Cable Pulley Rows  ->  Seated One-Arm Cable Pulley Row
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Seated One-arm Cable Pulley Rows');
SET @new = (SELECT id FROM exercise WHERE name = 'Seated One-Arm Cable Pulley Row' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Seated One-Arm Cable Pulley Row' WHERE id = @old AND @new IS NULL;

-- Side Leg Raises  ->  Side Leg Raise
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Side Leg Raises');
SET @new = (SELECT id FROM exercise WHERE name = 'Side Leg Raise' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Side Leg Raise' WHERE id = @old AND @new IS NULL;

-- Side To Side Chins  ->  Side to Side Chin-Up
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Side To Side Chins');
SET @new = (SELECT id FROM exercise WHERE name = 'Side to Side Chin-Up' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Side to Side Chin-Up' WHERE id = @old AND @new IS NULL;

-- Single Leg Butt Kick  ->  Single-Leg Butt Kick
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Single Leg Butt Kick');
SET @new = (SELECT id FROM exercise WHERE name = 'Single-Leg Butt Kick' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Single-Leg Butt Kick' WHERE id = @old AND @new IS NULL;

-- Single Leg Glute Bridge  ->  Single-Leg Glute Bridge
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Single Leg Glute Bridge');
SET @new = (SELECT id FROM exercise WHERE name = 'Single-Leg Glute Bridge' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Single-Leg Glute Bridge' WHERE id = @old AND @new IS NULL;

-- Single Leg Push-off  ->  Single-Leg Push-off
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Single Leg Push-off');
SET @new = (SELECT id FROM exercise WHERE name = 'Single-Leg Push-off' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Single-Leg Push-off' WHERE id = @old AND @new IS NULL;

-- Sit Squats  ->  Sit Squat
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Sit Squats');
SET @new = (SELECT id FROM exercise WHERE name = 'Sit Squat' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Sit Squat' WHERE id = @old AND @new IS NULL;

-- Sledgehammer Swings  ->  Sledgehammer Swing
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Sledgehammer Swings');
SET @new = (SELECT id FROM exercise WHERE name = 'Sledgehammer Swing' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Sledgehammer Swing' WHERE id = @old AND @new IS NULL;

-- Smith Machine Bent Over Row  ->  Smith Machine Bent-Over Row
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Smith Machine Bent Over Row');
SET @new = (SELECT id FROM exercise WHERE name = 'Smith Machine Bent-Over Row' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Smith Machine Bent-Over Row' WHERE id = @old AND @new IS NULL;

-- Smith Machine Reverse Calf Raises  ->  Smith Machine Reverse Calf Raise
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Smith Machine Reverse Calf Raises');
SET @new = (SELECT id FROM exercise WHERE name = 'Smith Machine Reverse Calf Raise' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Smith Machine Reverse Calf Raise' WHERE id = @old AND @new IS NULL;

-- Speed Squats  ->  Speed Squat
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Speed Squats');
SET @new = (SELECT id FROM exercise WHERE name = 'Speed Squat' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Speed Squat' WHERE id = @old AND @new IS NULL;

-- Split Squats  ->  Split Squat
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Split Squats');
SET @new = (SELECT id FROM exercise WHERE name = 'Split Squat' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Split Squat' WHERE id = @old AND @new IS NULL;

-- Squats - With Bands  ->  Squat - With Bands
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Squats - With Bands');
SET @new = (SELECT id FROM exercise WHERE name = 'Squat - With Bands' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Squat - With Bands' WHERE id = @old AND @new IS NULL;

-- Standing Calf Raises  ->  Standing Calf Raise
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Standing Calf Raises');
SET @new = (SELECT id FROM exercise WHERE name = 'Standing Calf Raise' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Standing Calf Raise' WHERE id = @old AND @new IS NULL;

-- Standing Front Barbell Raise Over Head  ->  Standing Front Barbell Raise over Head
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Standing Front Barbell Raise Over Head');
SET @new = (SELECT id FROM exercise WHERE name = 'Standing Front Barbell Raise over Head' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Standing Front Barbell Raise over Head' WHERE id = @old AND @new IS NULL;

-- Standing One-Arm Dumbbell Curl Over Incline Bench  ->  Standing One-Arm Dumbbell Curl over Incline Bench
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Standing One-Arm Dumbbell Curl Over Incline Bench');
SET @new = (SELECT id FROM exercise WHERE name = 'Standing One-Arm Dumbbell Curl over Incline Bench' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Standing One-Arm Dumbbell Curl over Incline Bench' WHERE id = @old AND @new IS NULL;

-- Standing Palms-Up Barbell Behind The Back Wrist Curl  ->  Standing Palms-Up Barbell Behind the Back Wrist Curl
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Standing Palms-Up Barbell Behind The Back Wrist Curl');
SET @new = (SELECT id FROM exercise WHERE name = 'Standing Palms-Up Barbell Behind the Back Wrist Curl' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Standing Palms-Up Barbell Behind the Back Wrist Curl' WHERE id = @old AND @new IS NULL;

-- Standing Soleus And Achilles Stretch  ->  Standing Soleus and Achilles Stretch
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Standing Soleus And Achilles Stretch');
SET @new = (SELECT id FROM exercise WHERE name = 'Standing Soleus and Achilles Stretch' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Standing Soleus and Achilles Stretch' WHERE id = @old AND @new IS NULL;

-- Step-up with Knee Raise  ->  Step-Up with Knee Raise
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Step-up with Knee Raise');
SET @new = (SELECT id FROM exercise WHERE name = 'Step-Up with Knee Raise' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Step-Up with Knee Raise' WHERE id = @old AND @new IS NULL;

-- Straight Bar Bench Mid Rows  ->  Straight Bar Bench Mid Row
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Straight Bar Bench Mid Rows');
SET @new = (SELECT id FROM exercise WHERE name = 'Straight Bar Bench Mid Row' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Straight Bar Bench Mid Row' WHERE id = @old AND @new IS NULL;

-- Straight Raises on Incline Bench  ->  Straight Raise on Incline Bench
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Straight Raises on Incline Bench');
SET @new = (SELECT id FROM exercise WHERE name = 'Straight Raise on Incline Bench' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Straight Raise on Incline Bench' WHERE id = @old AND @new IS NULL;

-- Underhand Cable Pulldowns  ->  Underhand Cable Pulldown
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Underhand Cable Pulldowns');
SET @new = (SELECT id FROM exercise WHERE name = 'Underhand Cable Pulldown' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Underhand Cable Pulldown' WHERE id = @old AND @new IS NULL;

-- V-Bar Pullup  ->  V-Bar Pull-Up
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'V-Bar Pullup');
SET @new = (SELECT id FROM exercise WHERE name = 'V-Bar Pull-Up' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'V-Bar Pull-Up' WHERE id = @old AND @new IS NULL;

-- Weighted Crunches  ->  Weighted Crunch
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Weighted Crunches');
SET @new = (SELECT id FROM exercise WHERE name = 'Weighted Crunch' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Weighted Crunch' WHERE id = @old AND @new IS NULL;

-- Weighted Pull Ups  ->  Weighted Pull-Up
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Weighted Pull Ups');
SET @new = (SELECT id FROM exercise WHERE name = 'Weighted Pull-Up' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Weighted Pull-Up' WHERE id = @old AND @new IS NULL;

-- Weighted Sit-Ups - With Bands  ->  Weighted Sit-Up - With Bands
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Weighted Sit-Ups - With Bands');
SET @new = (SELECT id FROM exercise WHERE name = 'Weighted Sit-Up - With Bands' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Weighted Sit-Up - With Bands' WHERE id = @old AND @new IS NULL;

-- Wide-Grip Pulldown Behind The Neck  ->  Wide-Grip Pulldown Behind the Neck
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Wide-Grip Pulldown Behind The Neck');
SET @new = (SELECT id FROM exercise WHERE name = 'Wide-Grip Pulldown Behind the Neck' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Wide-Grip Pulldown Behind the Neck' WHERE id = @old AND @new IS NULL;

-- Zercher Squats  ->  Zercher Squat
SET @old = (SELECT id FROM exercise WHERE BINARY name = BINARY 'Zercher Squats');
SET @new = (SELECT id FROM exercise WHERE name = 'Zercher Squat' AND id <> COALESCE(@old, 0) LIMIT 1);
UPDATE workout_set SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM workout_exercise a JOIN workout_exercise b ON b.workout_id = a.workout_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE workout_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE a FROM routine_exercise a JOIN routine_exercise b ON b.routine_id = a.routine_id AND b.exercise_id = @new WHERE a.exercise_id = @old;
UPDATE routine_exercise SET exercise_id = @new WHERE exercise_id = @old AND @new IS NOT NULL;
DELETE FROM exercise WHERE id = @old AND @new IS NOT NULL;
UPDATE exercise SET name = 'Zercher Squat' WHERE id = @old AND @new IS NULL;

COMMIT;
