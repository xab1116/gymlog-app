package com.gymlog.ui;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * A JPanel with rounded corners and a soft shadow under it (no solid border).
 * Used for the stat cards, the chart box, and the calendar box.
 */
public class RoundedPanel extends JPanel {
    private static final int CORNER = 20;
    private static final int SHADOW_SIZE = 4;              // pixels of shadow below the card

    public RoundedPanel(Color background) {
        setBackground(background);
        setOpaque(false);                                   // we paint our own background below
        // space between the edge and the content; the bottom also leaves room for the shadow
        setBorder(new EmptyBorder(16, 20, 16 + SHADOW_SIZE, 20));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();            // a copy, so our settings do not leak out
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth() - 1;
        int height = getHeight() - 1 - SHADOW_SIZE;

        // shadow: the same rounded shape, very transparent, drawn a few times moving down 1 pixel each time.
        // The layers overlap, so the shadow is darkest right under the card and fades out below it.
        g2.setColor(Theme.SHADOW);
        for (int i = 1; i <= SHADOW_SIZE; i++) {
            g2.fillRoundRect(0, i, width, height, CORNER, CORNER);
        }

        g2.setColor(getBackground());                       // the card itself, on top of the shadow
        g2.fillRoundRect(0, 0, width, height, CORNER, CORNER);
        g2.dispose();
    }
}
