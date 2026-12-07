package com.gunfire;

/**
 * 两种游戏模式：六个区域的战役，以及不断变强的无尽模式。
 */
public enum GameMode {
    CAMPAIGN("战役模式", "CAMPAIGN", "六个封锁区域，逐步强化"),
    ENDLESS("无尽模式", "ENDLESS", "无限波次，每波三选一");

    private final String displayName;
    private final String englishName;
    private final String description;

    GameMode(String displayName, String englishName, String description) {
        this.displayName = displayName;
        this.englishName = englishName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getEnglishName() {
        return englishName;
    }

    public String getDescription() {
        return description;
    }
}
