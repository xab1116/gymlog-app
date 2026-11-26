-- Optional starter routines. Run after seed_data.sql. INSERT IGNORE: running it twice changes nothing.

INSERT IGNORE INTO routine (name) VALUES ('Push Day'), ('Pull Day'), ('Leg Day');

INSERT IGNORE INTO routine_exercise (routine_id, exercise_id, position, target_sets, target_reps)
SELECT r.id, e.id, 1, 4, 8 FROM routine r JOIN exercise e ON e.name = 'Barbell Bench Press - Medium Grip' WHERE r.name = 'Push Day'
UNION ALL SELECT r.id, e.id, 2, 3, 10 FROM routine r JOIN exercise e ON e.name = 'Incline Dumbbell Press' WHERE r.name = 'Push Day'
UNION ALL SELECT r.id, e.id, 3, 3, 8 FROM routine r JOIN exercise e ON e.name = 'Standing Military Press' WHERE r.name = 'Push Day'
UNION ALL SELECT r.id, e.id, 4, 3, 12 FROM routine r JOIN exercise e ON e.name = 'Side Lateral Raise' WHERE r.name = 'Push Day'
UNION ALL SELECT r.id, e.id, 5, 3, 12 FROM routine r JOIN exercise e ON e.name = 'Triceps Pushdown' WHERE r.name = 'Push Day';

INSERT IGNORE INTO routine_exercise (routine_id, exercise_id, position, target_sets, target_reps)
SELECT r.id, e.id, 1, 4, 8 FROM routine r JOIN exercise e ON e.name = 'Pullups' WHERE r.name = 'Pull Day'
UNION ALL SELECT r.id, e.id, 2, 4, 8 FROM routine r JOIN exercise e ON e.name = 'Bent Over Barbell Row' WHERE r.name = 'Pull Day'
UNION ALL SELECT r.id, e.id, 3, 3, 10 FROM routine r JOIN exercise e ON e.name = 'Wide-Grip Lat Pulldown' WHERE r.name = 'Pull Day'
UNION ALL SELECT r.id, e.id, 4, 3, 15 FROM routine r JOIN exercise e ON e.name = 'Face Pull' WHERE r.name = 'Pull Day'
UNION ALL SELECT r.id, e.id, 5, 3, 10 FROM routine r JOIN exercise e ON e.name = 'Barbell Curl' WHERE r.name = 'Pull Day'
UNION ALL SELECT r.id, e.id, 6, 3, 12 FROM routine r JOIN exercise e ON e.name = 'Hammer Curls' WHERE r.name = 'Pull Day';

INSERT IGNORE INTO routine_exercise (routine_id, exercise_id, position, target_sets, target_reps)
SELECT r.id, e.id, 1, 4, 6 FROM routine r JOIN exercise e ON e.name = 'Barbell Squat' WHERE r.name = 'Leg Day'
UNION ALL SELECT r.id, e.id, 2, 3, 8 FROM routine r JOIN exercise e ON e.name = 'Romanian Deadlift' WHERE r.name = 'Leg Day'
UNION ALL SELECT r.id, e.id, 3, 3, 10 FROM routine r JOIN exercise e ON e.name = 'Leg Press' WHERE r.name = 'Leg Day'
UNION ALL SELECT r.id, e.id, 4, 3, 12 FROM routine r JOIN exercise e ON e.name = 'Lying Leg Curls' WHERE r.name = 'Leg Day'
UNION ALL SELECT r.id, e.id, 5, 4, 15 FROM routine r JOIN exercise e ON e.name = 'Standing Calf Raises' WHERE r.name = 'Leg Day';
