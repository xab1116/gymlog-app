package com.gymlog.ui;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;

/** Bar chart of completed workouts per day this week (Mon to Sun), drawn with Graphics2D. */
public class WeekBarChart extends JPanel {
    private static final String[] DAYS = {"M", "T", "W", "T", "F", "S", "S"};

    private int[] counts = new int[7];                     // index 0 = Monday

    public WeekBarChart() {
        setOpaque(false);
        setFont(Theme.BODY);
        // A small starting size; the layout stretches the chart to fill its box.
        // (360 made the dashboard too wide for a 1024-pixel window.)
        setPreferredSize(new Dimension(260, 200));
    }

    public void setCounts(int[] counts) {
        this.counts = counts;
        repaint();                                         // Swing will call paintComponent again
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        FontMetrics fm = g2.getFontMetrics();

        // the drawing area inside the panel, leaving room for the labels
        int left = 30;
        int right = getWidth() - 10;
        int top = 10;
        int bottom = getHeight() - 25;
        int chartHeight = bottom - top;

        int max = 1;                                       // at least 1, so we never divide by 0
        int total = 0;
        for (int c : counts) {
            max = Math.max(max, c);
            total += c;
        }
        if (total == 0) {                                  // empty state: say so instead of an empty chart
            String message = "No completed workouts this week yet.";
            g2.setColor(Theme.MUTED_TEXT);
            g2.drawString(message, left + (right - left - fm.stringWidth(message)) / 2, top + chartHeight / 2);
        }

        // axes and the 0 / max labels
        g2.setColor(Theme.LINE);
        g2.drawLine(left, top, left, bottom);
        g2.drawLine(left, bottom, right, bottom);
        g2.setColor(Theme.MUTED_TEXT);
        g2.drawString("0", left - 8 - fm.stringWidth("0"), bottom + 4);
        String maxText = String.valueOf(max);
        g2.drawString(maxText, left - 8 - fm.stringWidth(maxText), top + 4);

        int slot = (right - left) / 7;                     // width given to each day
        int barWidth = slot * 6 / 10;
        int today = LocalDate.now().getDayOfWeek().getValue() - 1;   // Monday = 0
        for (int i = 0; i < 7; i++) {
            int barHeight = counts[i] * chartHeight / max;
            int x = left + i * slot + (slot - barWidth) / 2;
            g2.setColor(Theme.ACCENT);
            g2.fillRect(x, bottom - barHeight, barWidth, barHeight);   // y grows downward, so subtract

            g2.setColor(i == today ? Theme.ACCENT : Theme.MUTED_TEXT);
            int labelX = left + i * slot + (slot - fm.stringWidth(DAYS[i])) / 2;
            g2.drawString(DAYS[i], labelX, bottom + 18);
        }
        g2.dispose();
    }
}
