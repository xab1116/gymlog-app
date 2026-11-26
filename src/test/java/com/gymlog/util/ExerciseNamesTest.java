package com.gymlog.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The app's name rules give the same result as db/names.py, which wrote the exercise library. */
class ExerciseNamesTest {
    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(delimiter = ',', value = {
            "Pullups, Pull-Up",
            "Weighted Pull Ups, Weighted Pull-Up",
            "V-Bar Pullup, V-Bar Pull-Up",
            "Pushups, Push-Up",
            "Plyo Push-up, Plyo Push-Up",
            "Push Up to Side Plank, Push-Up to Side Plank",
            "Hammer Curls, Hammer Curl",
            "Incline Dumbbell Flyes, Incline Dumbbell Fly",
            "Dips - Triceps Version, Dip - Triceps Version",
            "One Arm Lat Pulldown, One-Arm Lat Pulldown",
            "Seated One-arm Cable Pulley Rows, Seated One-Arm Cable Pulley Row",
            "Reverse Grip Triceps Pushdown, Reverse-Grip Triceps Pushdown",
            "Close-Grip EZ Bar Curl, Close-Grip EZ-Bar Curl",
            "Bent Over Barbell Row, Bent-Over Barbell Row",
            "Push-Ups With Feet On An Exercise Ball, Push-Up with Feet on an Exercise Ball",
            "Cross Over - With Bands, Cross Over - With Bands",
            "Bent Over Two-Dumbbell Row With Palms In, Bent-Over Two-Dumbbell Row with Palms In",
            "Side To Side Chins, Side to Side Chin-Up",
            "Barbell Bench Press - Medium Grip, Barbell Bench Press - Medium-Grip",
            "Single Leg Glute Bridge, Single-Leg Glute Bridge",
    })
    void sameSpellingAsTheLibrary(String typed, String expected) {
        assertEquals(expected, ExerciseNames.normalize(typed));
    }

    @Test
    void whatPeopleTypeGetsTheSameSpelling() {
        assertEquals("Push-Up", ExerciseNames.normalize("push up"));
        assertEquals("Pull-Up", ExerciseNames.normalize("  pull   ups "));
        assertEquals("Hammer Curl", ExerciseNames.normalize("hammer curls"));
        assertEquals("Close-Grip EZ-Bar Curl", ExerciseNames.normalize("close grip ez bar curl"));
        assertEquals("Curl with Band", ExerciseNames.normalize("curl With band"));
    }

    @Test
    void normalizingTwiceChangesNothing() {
        String once = ExerciseNames.normalize("bent over one arm dumbbell rows with palms in");
        assertEquals(once, ExerciseNames.normalize(once));
    }
}
