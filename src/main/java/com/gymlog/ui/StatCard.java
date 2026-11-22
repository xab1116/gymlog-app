package com.gymlog.ui;

import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.GridLayout;

/** One dashboard card: a small title on top and a big number below, on a rounded colored box. */
public class StatCard extends RoundedPanel {
    private final JLabel valueLabel = new JLabel("-", SwingConstants.CENTER);

    public StatCard(String title, Color background, Color textColor) {
        super(background);
        setLayout(new GridLayout(2, 1));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(Theme.BODY);
        titleLabel.setForeground(textColor);
        titleLabel.setVerticalAlignment(SwingConstants.BOTTOM);

        valueLabel.setFont(Theme.BIG_NUMBER);
        valueLabel.setForeground(textColor);
        valueLabel.setVerticalAlignment(SwingConstants.TOP);

        add(titleLabel);
        add(valueLabel);
    }

    /** @param exactValue shown as a tooltip, for when value is shortened (e.g. "29.0M") */
    public void setValue(String value, String exactValue) {
        valueLabel.setText(value);
        setToolTipText(exactValue);
    }
}
