# gymlog manual test checklist

one person types, the other writes down what the app shows. fill "result" with what you actually saw (pass / fail + the message or number). take a screenshot of each result.

before you start: mysql running, config/config.properties filled in, no workout in progress, run `java -jar target/gymlog.jar` from the project folder. write down how many exercises and workouts you have (before: ___ exercises, ___ workouts). write down the id of every row you create so you can delete it at the end.

| id | where | steps | expect | result |
|---|---|---|---|---|
| T01 | exercises > add | name `TEST Cable Fly`, chest, active, save | saved, in the list | |
| T02 | exercises > add | name `test cable fly` | "An exercise with this name already exists." | |
| T03 | exercises > add | name = 3 spaces | "Exercise name is required." | |
| T04 | exercises > add | 51 characters | "Exercise name must be 50 characters or fewer." | |
| T05 | exercises > add | `TEST O'Brien's "Row"` | saved, shown exactly as typed | |
| T06 | exercises > add | `TEST x'); DROP TABLE exercise; --` | saved as plain text, all other exercises still listed | |
| T07 | workout | start a workout, then try start again | start button disabled (service message: "Finish or discard the current workout first.") | |
| T08 | workout | finish with 0 sets | refused: "Add at least one set before finishing, or discard the workout." | |
| T09 | workout | reps list: check it starts at 1 and ends at 50 | no 0 or 51 in the list | |
| T10 | workout | weight `abc`, `-1`, `500.01`, then `0`, then `500` | first three refused, 0 and 500 saved | |
| T11 | exercises, workout | add `TEST Inactive Move` with active unticked | not in the workout exercise list | |
| T12 | workout | add sets until the table shows 40 | 40 sets saved | |
| T13 | workout | add a 41st set | "A workout can have at most 40 sets." | |
| T14 | workout | select set 1, edit set, 12 reps, 62.5 kg | row shows 12 x 62.50 | |
| T15 | workout | edit the same set again with 12, 62.5 | no error | |
| T16 | workout | edit set, weight `abc` | refused. (a missing set id can't be made from the screen, write "not reachable from the screen") | |
| T17 | workout | remove a set | 40 -> 39 sets. (a second remove of the same set can't be made from the screen) | |
| T18 | workout | finish, answer yes | completed, all workout buttons disabled | |
| T19 | history | open that workout | status completed, set 1 still 12 x 62.50 | |
| T20 | exercises | delete `TEST Cable Fly` | asks first, then "This exercise has logged sets. Untick Active instead of deleting it." | |
| T21 | workout | pick an exercise with history, then one without | "Last time: ..." line, then "No history..." | |
| T22 | history | from/to today; 2020 range; from after to; `22/11/2026`; only from; `2026-02-30` | today's rows; 0 rows; four refused messages | |
| T23 | report | today..today; then from `abc` | report shown; format message | |
| T24 | workout | start a new workout, add 3 sets, close the app, open it again | the workout is back with its 3 sets | |
| T25 | config | set the port in config.properties to `3999`, start the app | clear error message, no data changed. put the real port back | |
| T26 | config | set the host to `10.255.255.1`, start the app, time it with a stopwatch | error after about 5 s, no hang. put the real host back | |
| T27 | mysql client | `START TRANSACTION; INSERT INTO exercise (name, muscle_group, active) VALUES ('TEST Neck', 'Neck', 1); ROLLBACK;` | "Check constraint 'chk_muscle_group' is violated." | |
| T28 | workout | select set 2, click edit set | dialog pre-filled | |
| T29 | dashboard | resize the window to the smallest size | cards, chart, calendar all visible, no scroll bars | |
| T30 | workout | discard workout > yes | workout and sets gone | |

after: delete every id you wrote down (workouts first, then exercises). counts must be the same as the before numbers: ___ exercises, ___ workouts.
