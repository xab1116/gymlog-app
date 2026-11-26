package com.gymlog.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Small building blocks so every screen looks like the Dashboard:
 * a page with a big title, white rounded cards, and the same three kinds of buttons.
 */
public final class Ui {
    private Ui() {
    }

    /** A screen: light gray background and the same outer spacing as the Dashboard. */
    public static void page(JPanel panel) {
        panel.setLayout(new BorderLayout(0, 20));
        panel.setBackground(Theme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
    }

    /** Big title, a gray line under it (may be null), and buttons on the right. */
    public static JPanel header(String title, JLabel subtitle, JComponent... actions) {
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.TITLE);
        titleLabel.setForeground(Theme.TEXT);

        JPanel text = new JPanel(new BorderLayout(0, 4));
        text.setOpaque(false);
        text.add(titleLabel, BorderLayout.NORTH);
        if (subtitle != null) {
            subtitle.setFont(Theme.BODY);
            subtitle.setForeground(Theme.MUTED_TEXT);
            text.add(subtitle, BorderLayout.SOUTH);
        }

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(text, BorderLayout.WEST);
        header.add(row(FlowLayout.RIGHT, actions), BorderLayout.EAST);
        return header;
    }

    /** A white rounded card with a heading. right (may be null) sits at the right of the heading. */
    public static RoundedPanel card(String title, JComponent right, JComponent content) {
        RoundedPanel card = new RoundedPanel(Theme.CARD);
        card.setLayout(new BorderLayout(0, 12));
        if (title != null) {
            JLabel heading = new JLabel(title);
            heading.setFont(Theme.HEADING);
            heading.setForeground(Theme.TEXT);
            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            top.add(heading, BorderLayout.WEST);
            if (right != null) {
                top.add(right, BorderLayout.EAST);
            }
            card.add(top, BorderLayout.NORTH);
        }
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /** Components side by side with even gaps, on a see-through background (so the card shows behind it). */
    public static JPanel row(int align, JComponent... items) {
        JPanel row = new JPanel(new FlowLayout(align, 0, 0));
        row.setOpaque(false);
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                row.add(Box.createHorizontalStrut(8));
            }
            row.add(items[i]);
        }
        return row;
    }

    public static JPanel row(JComponent... items) {
        return row(FlowLayout.LEFT, items);
    }

    /** A table or list inside a card: no frame of its own, white background. */
    public static JScrollPane scroll(JComponent content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    /** The main action of a screen: filled with the accent color. */
    public static JButton primary(String text) {
        JButton button = new JButton(text);
        button.setBackground(Theme.ACCENT);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        return button;
    }

    /** Normal actions: white with a thin border (the FlatLaf default). */
    public static JButton secondary(String text) {
        return new JButton(text);
    }

    /** Actions that delete or throw away data: red text, so they are never clicked by mistake. */
    public static JButton danger(String text) {
        JButton button = new JButton(text);
        button.setForeground(Theme.DANGER);
        return button;
    }

    /** A small gray label, for hints and field names. */
    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Theme.MUTED_TEXT);
        return label;
    }
}
