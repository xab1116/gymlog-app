package com.gymlog.ui;

import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** A flat button for the dark sidebar. The active screen gets a lighter background and an accent-colored bar. */
public class NavButton extends JButton {
    private boolean active;

    public NavButton(String text) {
        super(text);
        setFont(Theme.NAV);
        setForeground(Theme.SIDEBAR_TEXT);                 // gray until it is the active screen
        setHorizontalAlignment(SwingConstants.LEFT);
        setBorder(new EmptyBorder(14, 28, 14, 16));
        setContentAreaFilled(false);                       // turn off the normal button look...
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setAlignmentX(LEFT_ALIGNMENT);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));   // stretch across the sidebar
    }

    public void setActive(boolean active) {
        this.active = active;
        setForeground(active ? Color.WHITE : Theme.SIDEBAR_TEXT);   // the active screen stands out
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        if (active) {                                      // ...and paint our own background instead
            g2.setColor(Theme.SIDEBAR_ACTIVE);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Theme.ACCENT);
            g2.fillRect(0, 0, 3, getHeight());             // thin accent bar on the left edge
        } else if (getModel().isRollover()) {              // mouse is over the button
            g2.setColor(Theme.SIDEBAR_HOVER);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        g2.dispose();
        super.paintComponent(g);                           // draws the text on top
    }
}
