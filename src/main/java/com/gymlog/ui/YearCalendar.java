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
    private static final int CELL = 13;                    // square size in pixels
    private static final int STEP = CELL + 3;              // square plus the gap after it
    private static final int LEFT = 40;                    // room for Mon / Wed / Fri
    private static final int TOP = 22;                     // room for the month names

    private int year = LocalDate.now().getYear();
    private Map<LocalDate, Integer> counts = new HashMap<>();

    public YearCalendar() {
        setOpaque(false);
        setFont(Theme.BODY);
        setPreferredSize(new Dimension(LEFT + 54 * STEP, TOP + 7 * STEP));   // a year touches at most 54 weeks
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

        g2.setColor(Theme.MUTED_TEXT);
        g2.drawString("Mon", 0, TOP + CELL - 2);
        g2.drawString("Wed", 0, TOP + 2 * STEP + CELL - 2);
        g2.drawString("Fri", 0, TOP + 4 * STEP + CELL - 2);

        LocalDate firstDay = LocalDate.of(year, 1, 1);
        LocalDate lastDay = LocalDate.of(year, 12, 31);
        // column 0 starts on the Monday of the week that contains January 1
        LocalDate firstMonday = firstDay.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        for (LocalDate day = firstDay; !day.isAfter(lastDay); day = day.plusDays(1)) {
            int column = (int) (ChronoUnit.DAYS.between(firstMonday, day) / 7);
            int row = day.getDayOfWeek().getValue() - 1;   // Monday = 0 ... Sunday = 6
            int x = LEFT + column * STEP;
            int y = TOP + row * STEP;

            if (day.getDayOfMonth() == 1) {                // month name above its first day
                g2.setColor(Theme.MUTED_TEXT);
                g2.drawString(day.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH), x, TOP - 8);
            }
            g2.setColor(counts.containsKey(day) ? Theme.ACCENT : Theme.EMPTY_DAY);
            g2.fillRoundRect(x, y, CELL, CELL, 4, 4);
        }
        g2.dispose();
    }
}
