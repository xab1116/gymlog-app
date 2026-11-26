package com.gymlog.ui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * A line chart drawn with Graphics2D (no chart library), like the dashboard: one point per day,
 * a line through them, four value lines on the left, and dates along the bottom.
 */
public class ProgressChart extends JPanel {
    private static final int LEFT = 64;
    private static final int RIGHT = 24;
    private static final int TOP = 16;
    private static final int BOTTOM = 30;
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMM");

    private List<LocalDate> dates = new ArrayList<>();
    private List<BigDecimal> values = new ArrayList<>();
    private String emptyMessage = "Select an exercise above to see its progress.";

    public ProgressChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(400, 220));
    }

    /** values are already in the unit to show (kg or lb). Both lists have the same length. */
    public void setData(List<LocalDate> dates, List<BigDecimal> values, String emptyMessage) {
        this.dates = dates;
        this.values = values;
        this.emptyMessage = emptyMessage;
        repaint();                                             // Swing will call paintComponent again
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(Theme.BODY);
        FontMetrics fm = g2.getFontMetrics();
        int width = getWidth() - LEFT - RIGHT;
        int height = getHeight() - TOP - BOTTOM;

        if (values.isEmpty()) {                                // empty state
            g2.setColor(Theme.MUTED_TEXT);
            g2.drawString(emptyMessage, (getWidth() - fm.stringWidth(emptyMessage)) / 2, getHeight() / 2);
            g2.dispose();
            return;
        }

        // the value range, with a little room above and below so the line never touches the edges
        double min = values.stream().mapToDouble(BigDecimal::doubleValue).min().orElse(0);
        double max = values.stream().mapToDouble(BigDecimal::doubleValue).max().orElse(0);
        double pad = max == min ? Math.max(1, max * 0.1) : (max - min) * 0.15;
        min = Math.max(0, min - pad);
        max = max + pad;

        // four horizontal value lines with their numbers
        for (int i = 0; i <= 3; i++) {
            double v = min + (max - min) * i / 3;
            int y = TOP + height - (int) Math.round(height * i / 3.0);
            g2.setColor(Theme.LINE);
            g2.drawLine(LEFT, y, LEFT + width, y);
            String text = String.format("%,.0f", v);
            g2.setColor(Theme.MUTED_TEXT);
            g2.drawString(text, LEFT - 10 - fm.stringWidth(text), y + fm.getAscent() / 2 - 1);
        }

        // the points: spread evenly from left to right (one per training day)
        int n = values.size();
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            xs[i] = n == 1 ? LEFT + width / 2 : LEFT + (int) Math.round((double) width * i / (n - 1));
            ys[i] = TOP + height - (int) Math.round(height * (values.get(i).doubleValue() - min) / (max - min));
        }

        Path2D line = new Path2D.Double();
        line.moveTo(xs[0], ys[0]);
        for (int i = 1; i < n; i++) {
            line.lineTo(xs[i], ys[i]);
        }
        g2.setColor(Theme.ACCENT);
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(line);

        for (int i = 0; i < n; i++) {
            Ellipse2D dot = new Ellipse2D.Double(xs[i] - 4, ys[i] - 4, 8, 8);
            g2.setColor(Theme.CARD);
            g2.fill(dot);
            g2.setColor(Theme.ACCENT);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(dot);
        }

        // the newest value next to the last point, and dates under the first, middle, and last point
        g2.setColor(Theme.TEXT);
        String last = String.format("%,.1f", values.get(n - 1).doubleValue());
        int lx = Math.min(xs[n - 1] - fm.stringWidth(last) / 2, getWidth() - fm.stringWidth(last) - 2);
        g2.drawString(last, lx, Math.max(fm.getAscent(), ys[n - 1] - 10));
        g2.setColor(Theme.MUTED_TEXT);
        int[] labelled = n == 1 ? new int[]{0} : n == 2 ? new int[]{0, 1} : new int[]{0, n / 2, n - 1};
        for (int i : labelled) {
            String day = dates.get(i).format(DAY);
            int x = Math.max(LEFT - 10, Math.min(xs[i] - fm.stringWidth(day) / 2, getWidth() - fm.stringWidth(day) - 2));
            g2.drawString(day, x, TOP + height + 20);
        }
        g2.dispose();
    }
}
