package com.gymlog;

import com.gymlog.ui.MainFrame;
import com.gymlog.ui.Theme;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.useThemeFont();                              // before the window is built, so every part gets it
            new MainFrame().setVisible(true);
        });
    }
}
