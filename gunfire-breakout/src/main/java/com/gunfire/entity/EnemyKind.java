package com.gunfire.entity;

/**
 * 敌人的逻辑类型。波次数据只记录类型和数量，具体对象由 World 创建。
 */
public enum EnemyKind {
    RUNNER("突击兵"),
    SHOOTER("枪手"),
    TANK("重装兵"),
    CHARGER("冲锋兵"),
    AEGIS("盾卫"),
    SNIPER("狙击兵"),
    COMMANDER("重装指挥官"),
    OVERLORD("终焉核心");

    private final String displayName;

    EnemyKind(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isBoss() {
        return this == COMMANDER || this == OVERLORD;
    }
}
