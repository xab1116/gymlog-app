"""One consistent spelling for exercise names. Used by generate_seed.py and to build migrate_v4.sql.

  Pullups, Pull Ups, Pull-ups  -> Pull-Up        (also Push-Up, Chin-Up, Sit-Up, Step-Up)
  Hammer Curls, Dumbbell Flyes -> Hammer Curl, Dumbbell Fly   (exercise nouns are singular)
  One Arm, Reverse Grip, EZ Bar -> One-Arm, Reverse-Grip, EZ-Bar
  Push-Ups With Feet On An ... -> Push-Up with Feet on an ...  (small joining words in lower case)
"""
import re

COMPOUNDS = ["Pull", "Push", "Chin", "Sit", "Step"]
SINGULAR = {
    "curls": "Curl", "flyes": "Fly", "flys": "Fly", "squats": "Squat", "raises": "Raise", "rows": "Row",
    "dips": "Dip", "crunches": "Crunch", "presses": "Press", "extensions": "Extension", "swings": "Swing",
    "deadlifts": "Deadlift", "shrugs": "Shrug", "lunges": "Lunge", "pulldowns": "Pulldown",
    "pushdowns": "Pushdown", "kickbacks": "Kickback", "thrusts": "Thrust", "chins": "Chin-Up",
}
SMALL = {"with", "on", "to", "of", "and", "for", "in", "at", "the", "a", "an", "from", "over"}


def normalize(name):
    n = " ".join(name.split())
    for word in COMPOUNDS:                                   # Pullups / Pull Ups / pull-up -> Pull-Up
        n = re.sub(r"\b%s[\s-]?ups?\b" % word, word + "-Up", n, flags=re.I)
    n = re.sub(r"\b(One|Two|Single)[\s-](Arm|Leg)(ed|ged)?\b",
               lambda m: m.group(1).capitalize() + "-" + m.group(2).capitalize(), n, flags=re.I)
    n = re.sub(r"\b(Close|Wide|Narrow|Reverse|Neutral|Medium)[\s-]Grip\b",
               lambda m: m.group(1).capitalize() + "-Grip", n, flags=re.I)
    n = re.sub(r"\bE-?Z[\s-]Bar\b", "EZ-Bar", n, flags=re.I)
    n = re.sub(r"\bBent[\s-]Over\b", "Bent-Over", n, flags=re.I)
    n = re.sub(r"\b(" + "|".join(SINGULAR) + r")\b", lambda m: SINGULAR[m.group(1).lower()], n, flags=re.I)
    words = n.split(" ")
    for i in range(1, len(words) - 1):                       # small joining words in lower case, but not the first or
        if (words[i].lower() in SMALL and words[i - 1] != "-"  # last word, after " - ", or before " - " (Cross Over - ...)
                and not words[i - 1].endswith("(") and words[i + 1] != "-"):
            words[i] = words[i].lower()
    return " ".join(words)
