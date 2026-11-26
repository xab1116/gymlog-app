package com.gymlog.ui;

import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.GridLayout;

/** One dashboard card: a small gray title on top and a big dark number below, on a white rounded box. */
public class StatCard extends RoundedPanel {
    private final JLabel valueLabel = new JLabel("-", SwingConstants.CENTER);
    private final JLabel titleLabel;

    public StatCard(String title) {
        super(Theme.CARD);
        setLayout(new GridLayout(2, 1));

        titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(Theme.BODY);
        titleLabel.setForeground(Theme.MUTED_TEXT);
        titleLabel.setVerticalAlignment(SwingConstants.BOTTOM);

        valueLabel.setFont(Theme.BIG_NUMBER);
        valueLabel.setForeground(Theme.TEXT);
        valueLabel.setVerticalAlignment(SwingConstants.TOP);

        add(titleLabel);
        add(valueLabel);
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
    }

    /** @param exactValue shown as a tooltip, for when value is shortened (e.g. "29.0M") */
    public void setValue(String value, String exactValue) {
        valueLabel.setText(value);
        setToolTipText(exactValue);
    }
}
