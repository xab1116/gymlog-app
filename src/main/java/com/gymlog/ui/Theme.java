package com.gymlog.ui;

import java.awt.Color;
import java.awt.Font;

/** All colors and fonts of the new look in one place, so they are easy to change. */
public final class Theme {
    private Theme() {
    }

    // sidebar
    public static final Color SIDEBAR = new Color(0x1E1E1E);
    public static final Color SIDEBAR_HOVER = new Color(0x2C2C2C);
    public static final Color SIDEBAR_ACTIVE = new Color(0x3D3936);
    public static final Color ORANGE = new Color(0xEE9B52);       // the accent color

    // content area
    public static final Color BACKGROUND = new Color(0xF4F4F6);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(0x1E1E1E);
    public static final Color MUTED_TEXT = new Color(0x777777);
    public static final Color LINE = new Color(0xE2E2E2);
    public static final Color EMPTY_DAY = new Color(0xDADADA);

    // the four stat cards
    public static final Color CREAM = new Color(0xFDEFD9);
    public static final Color LAVENDER = new Color(0xECE8FB);
    public static final Color SLATE = new Color(0x2B2F3A);
    public static final Color TEAL = new Color(0x2E6B73);

    public static final Font LOGO = new Font(Font.SANS_SERIF, Font.BOLD, 24);
    public static final Font NAV = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
    public static final Font HEADING = new Font(Font.SANS_SERIF, Font.BOLD, 16);
    public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font BIG_NUMBER = new Font(Font.SANS_SERIF, Font.BOLD, 36);
}
