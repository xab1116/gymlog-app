package com.gymlog.ui;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** A JPanel with rounded corners. Used for the stat cards, the chart box, and the calendar box. */
public class RoundedPanel extends JPanel {
    private static final int CORNER = 24;

    public RoundedPanel(Color background) {
        setBackground(background);
        setOpaque(false);                                   // we paint our own background below
        setBorder(new EmptyBorder(16, 20, 16, 20));         // space between the edge and the content
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();            // a copy, so our settings do not leak out
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CORNER, CORNER);
        g2.dispose();
    }
}
