package com.gymlog.ui;

import java.awt.Color;
import java.awt.Font;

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
    public static final Color ACCENT = new Color(0x68cc8b);          // emerald green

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

    public static final Font LOGO = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    public static final Font NAV = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
    public static final Font HEADING = new Font(Font.SANS_SERIF, Font.BOLD, 15);
    public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font BIG_NUMBER = new Font(Font.SANS_SERIF, Font.BOLD, 36);
}
