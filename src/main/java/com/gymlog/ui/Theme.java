package com.gymlog.ui;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * All colors and fonts in one place, so they are easy to change.
 * Minimal neutral look: near-black and white with a gray scale, white cards with a soft shadow
 * (instead of a solid border), and ONE accent color used only for data and the active screen.
 */
public final class Theme {
    private Theme() {
    }

    // neutral gray scale, darkest to lightest
    public static final Color GRAY_950 = new Color(0x0A0A0A);
    public static final Color GRAY_900 = new Color(0x171717);
    public static final Color GRAY_800 = new Color(0x262626);
    public static final Color GRAY_500 = new Color(0x737373);
    public static final Color GRAY_200 = new Color(0xE5E5E5);
    public static final Color GRAY_100 = new Color(0xF0F0F0);
    public static final Color GRAY_50 = new Color(0xFAFAFA);

    // the one accent color (bars, calendar days, today, active screen). Change it here only.
    public static final Color ACCENT = new Color(0x2E9E66);          // darker emerald green (readable on white)

    // sidebar
    public static final Color SIDEBAR = GRAY_950;
    public static final Color SIDEBAR_HOVER = GRAY_900;
    public static final Color SIDEBAR_ACTIVE = GRAY_800;
    public static final Color SIDEBAR_TEXT = new Color(0xA3A3A3);   // inactive items are dimmer than the active one

    // content area
    public static final Color BACKGROUND = GRAY_50;
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = GRAY_900;
    public static final Color MUTED_TEXT = GRAY_500;
    public static final Color LINE = GRAY_200;
    public static final Color EMPTY_DAY = GRAY_100;
    public static final Color SHADOW = new Color(0, 0, 0, 10);       // black at about 4% opacity
    public static final Color SELECTION = new Color(0xE3F2EA);       // a light tint of the accent for selected rows
    public static final Color DANGER = new Color(0xC0392B);          // destructive actions (discard, delete)

    // the one font for the whole app: the first of these that the computer has
    // (Segoe UI on Windows, Helvetica Neue on macOS), so the app looks native everywhere.
    public static final String FONT_NAME = pickFont("Inter", "Segoe UI", "Helvetica Neue", "Helvetica", "Arial");

    public static final Font TITLE = new Font(FONT_NAME, Font.BOLD, 24);
    public static final Font LOGO = new Font(FONT_NAME, Font.BOLD, 22);
    public static final Font NAV = new Font(FONT_NAME, Font.PLAIN, 15);
    public static final Font HEADING = new Font(FONT_NAME, Font.BOLD, 15);
    public static final Font BODY = new Font(FONT_NAME, Font.PLAIN, 13);
    public static final Font BIG_NUMBER = new Font(FONT_NAME, Font.BOLD, 36);
    // the report stays monospaced: every letter has the same width, so its columns line up
    public static final Font REPORT = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    /**
     * Installs the look of the whole app. Call it once in main(), before any window is built.
     * FlatLaf gives every standard Swing part (buttons, fields, drop-downs, tables, dialogs, scroll bars) a modern
     * flat look; the lines below only tune it to our colors and spacing.
     */
    public static void install() {
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", hex(ACCENT)));
        FlatLightLaf.setup();
        UIManager.put("defaultFont", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
        UIManager.put("Table.gridColor", GRAY_100);
        UIManager.put("Table.selectionBackground", SELECTION);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.selectionInactiveBackground", SELECTION);
        UIManager.put("Table.selectionInactiveForeground", TEXT);
        UIManager.put("TableHeader.height", 32);
        UIManager.put("TableHeader.background", Color.WHITE);
        UIManager.put("TableHeader.foreground", MUTED_TEXT);
        UIManager.put("TableHeader.separatorColor", Color.WHITE);
        UIManager.put("TableHeader.bottomSeparatorColor", LINE);
    }

    private static String pickFont(String... wanted) {
        List<String> installed = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String name : wanted) {
            if (installed.contains(name)) {
                return name;
            }
        }
        return Font.SANS_SERIF;                                  // Java's own fallback
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }
}
