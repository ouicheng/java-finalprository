package com.gunfire;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 固定尺寸、颜色和字体等全局参数。
 * 游戏内部统一使用 1024 x 680 的虚拟画布，窗口不做缩放。
 */
public final class GameConfig {

    public static final int WIDTH = 1024;
    public static final int HEIGHT = 680;

    public static final double ARENA_X = 24;
    public static final double ARENA_Y = 92;
    public static final double ARENA_WIDTH = 976;
    public static final double ARENA_HEIGHT = 496;
    public static final double ARENA_RIGHT = ARENA_X + ARENA_WIDTH;
    public static final double ARENA_BOTTOM = ARENA_Y + ARENA_HEIGHT;

    public static final Color BG_DARK = new Color(7, 11, 16);
    public static final Color BG_LIGHT = new Color(15, 23, 32);
    public static final Color PANEL = new Color(18, 27, 38);
    public static final Color PANEL_LIGHT = new Color(28, 41, 55);
    public static final Color BORDER = new Color(55, 75, 92);
    public static final Color TEXT = new Color(225, 234, 242);
    public static final Color MUTED = new Color(126, 145, 160);
    public static final Color ACCENT = new Color(255, 171, 64);
    public static final Color ACCENT_DARK = new Color(160, 91, 24);
    public static final Color TEAL = new Color(58, 214, 188);
    public static final Color RED = new Color(238, 84, 96);
    public static final Color RED_DARK = new Color(106, 33, 43);
    public static final Color GREEN = new Color(104, 207, 132);
    public static final Color GRID = new Color(107, 148, 170, 20);

    private static final Set<String> INSTALLED_FONTS = new HashSet<String>(Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
    public static final String UI_FONT = pickFont(
            "Microsoft YaHei UI", "Microsoft YaHei", "PingFang SC", "Noto Sans CJK SC", "SimHei", "Dialog");
    public static final String MONO_FONT = pickFont(
            "Cascadia Mono", "Consolas", "JetBrains Mono", "Monospaced");

    private GameConfig() {
    }

    public static Font font(int style, float size) {
        return new Font(UI_FONT, style, 12).deriveFont(size);
    }

    public static Font mono(float size) {
        return new Font(MONO_FONT, Font.PLAIN, 12).deriveFont(size);
    }

    private static String pickFont(String... candidates) {
        for (String candidate : candidates) {
            if (INSTALLED_FONTS.contains(candidate)) {
                return candidate;
            }
        }
        return Font.DIALOG;
    }
}
