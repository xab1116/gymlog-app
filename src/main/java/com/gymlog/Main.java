package com.gymlog;

import com.gymlog.ui.MainFrame;
import com.gymlog.ui.Theme;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();                                   // the look and font, before any window is built
            new MainFrame().setVisible(true);
        });
    }
}
