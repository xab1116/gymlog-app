package com.gymlog.util;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * One spelling for exercise names, the same rules as db/names.py (used for the exercise database):
 * "pull ups" and "Pullups" become "Pull-Up", "hammer curls" becomes "Hammer Curl", "one arm" becomes "One-Arm",
 * and joining words like "with" and "on" are lower case. So "push up" can never sit next to "Push-Up".
 */
public final class ExerciseNames {
    private static final String[] COMPOUNDS = {"Pull", "Push", "Chin", "Sit", "Step"};
    private static final Map<String, String> SINGULAR = Map.ofEntries(
            Map.entry("curls", "Curl"), Map.entry("flyes", "Fly"), Map.entry("flys", "Fly"),
            Map.entry("squats", "Squat"), Map.entry("raises", "Raise"), Map.entry("rows", "Row"),
            Map.entry("dips", "Dip"), Map.entry("crunches", "Crunch"), Map.entry("presses", "Press"),
            Map.entry("extensions", "Extension"), Map.entry("swings", "Swing"), Map.entry("deadlifts", "Deadlift"),
            Map.entry("shrugs", "Shrug"), Map.entry("lunges", "Lunge"), Map.entry("pulldowns", "Pulldown"),
            Map.entry("pushdowns", "Pushdown"), Map.entry("kickbacks", "Kickback"), Map.entry("thrusts", "Thrust"),
            Map.entry("chins", "Chin-Up"));
    private static final Set<String> SMALL = Set.of("with", "on", "to", "of", "and", "for", "in", "at", "the", "a",
            "an", "from", "over");
    private static final Pattern PLURAL = Pattern.compile("\\b(" + String.join("|", SINGULAR.keySet()) + ")\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern ARM_LEG = Pattern.compile("\\b(One|Two|Single)[\\s-](Arm|Leg)(ed|ged)?\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern GRIP = Pattern.compile("\\b(Close|Wide|Narrow|Reverse|Neutral|Medium)[\\s-]Grip\\b",
            Pattern.CASE_INSENSITIVE);

    private ExerciseNames() {
    }

    public static String normalize(String name) {
        String n = capitalizeWords(String.join(" ", name.trim().split("\\s+")));
        for (String word : COMPOUNDS) {                       // Pullups / Pull Ups / pull-up -> Pull-Up
            n = Pattern.compile("\\b" + word + "[\\s-]?ups?\\b", Pattern.CASE_INSENSITIVE).matcher(n)
                    .replaceAll(word + "-Up");
        }
        n = ARM_LEG.matcher(n).replaceAll(m -> cap(m.group(1)) + "-" + cap(m.group(2)));
        n = GRIP.matcher(n).replaceAll(m -> cap(m.group(1)) + "-Grip");
        n = Pattern.compile("\\bE-?Z[\\s-]Bar\\b", Pattern.CASE_INSENSITIVE).matcher(n).replaceAll("EZ-Bar");
        n = Pattern.compile("\\bBent[\\s-]Over\\b", Pattern.CASE_INSENSITIVE).matcher(n).replaceAll("Bent-Over");
        n = PLURAL.matcher(n).replaceAll(m -> SINGULAR.get(m.group(1).toLowerCase(Locale.ROOT)));

        String[] words = n.split(" ");
        for (int i = 1; i < words.length - 1; i++) {          // small joining words in lower case, but not the first
            boolean joining = SMALL.contains(words[i].toLowerCase(Locale.ROOT));   // or last word, and not around " - "
            if (joining && !words[i - 1].equals("-") && !words[i - 1].endsWith("(") && !words[i + 1].equals("-")) {
                words[i] = words[i].toLowerCase(Locale.ROOT);
            }
        }
        return String.join(" ", words);
    }

    /** "barbell close-grip curl" -> "Barbell Close-Grip Curl"; letters already in capitals (EZ, RDL) stay. */
    private static String capitalizeWords(String text) {
        StringBuilder out = new StringBuilder(text.length());
        boolean start = true;
        for (char c : text.toCharArray()) {
            out.append(start ? Character.toUpperCase(c) : c);
            start = c == ' ' || c == '-' || c == '(' || c == '/';
        }
        return out.toString();
    }

    private static String cap(String word) {
        return word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1).toLowerCase(Locale.ROOT);
    }
}
