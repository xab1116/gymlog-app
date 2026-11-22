package com.gymlog.ui;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * GitHub-style calendar: one small square per day of the year.
 * Each column is one week (Monday on top), and days with a completed workout use the accent color.
 */
public class YearCalendar extends JPanel {
    private static final int GAP = 3;                      // space between squares
    private static final int MAX_STEP = 13 + GAP;          // full size: 13-pixel squares plus the gap
    private static final int MIN_STEP = 9 + GAP;           // smallest size, used on a small window
    private static final int LEFT = 40;                    // room for Mon / Wed / Fri
    private static final int TOP = 22;                     // room for the month names

    private int year = LocalDate.now().getYear();
    private Map<LocalDate, Integer> counts = new HashMap<>();

    public YearCalendar() {
        setOpaque(false);
        setFont(Theme.BODY);
        // Asks only for the smallest size; on a wider window the squares grow (see step()).
        setPreferredSize(new Dimension(LEFT + 54 * MIN_STEP, TOP + 7 * MAX_STEP));   // a year touches at most 54 weeks
    }

    /** Square plus gap: as big as the width allows, between MIN_STEP and MAX_STEP. */
    private int step() {
        int fits = (getWidth() - LEFT) / 54;
        return Math.max(MIN_STEP, Math.min(MAX_STEP, fits));
    }

    public void setData(int year, Map<LocalDate, Integer> counts) {
        this.year = year;
        this.counts = counts;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int step = step();
        int cell = step - GAP;
        g2.setColor(Theme.MUTED_TEXT);
        g2.drawString("Mon", 0, TOP + cell - 2);
        g2.drawString("Wed", 0, TOP + 2 * step + cell - 2);
        g2.drawString("Fri", 0, TOP + 4 * step + cell - 2);

        LocalDate firstDay = LocalDate.of(year, 1, 1);
        LocalDate lastDay = LocalDate.of(year, 12, 31);
        // column 0 starts on the Monday of the week that contains January 1
        LocalDate firstMonday = firstDay.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        for (LocalDate day = firstDay; !day.isAfter(lastDay); day = day.plusDays(1)) {
            int column = (int) (ChronoUnit.DAYS.between(firstMonday, day) / 7);
            int row = day.getDayOfWeek().getValue() - 1;   // Monday = 0 ... Sunday = 6
            int x = LEFT + column * step;
            int y = TOP + row * step;

            if (day.getDayOfMonth() == 1) {                // month name above its first day
                g2.setColor(Theme.MUTED_TEXT);
                g2.drawString(day.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH), x, TOP - 8);
            }
            g2.setColor(counts.containsKey(day) ? Theme.ACCENT : Theme.EMPTY_DAY);
            g2.fillRoundRect(x, y, cell, cell, 4, 4);
        }
        g2.dispose();
    }
}
