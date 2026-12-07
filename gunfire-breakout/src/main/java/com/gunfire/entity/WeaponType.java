package com.gunfire.entity;

import java.awt.Color;

/**
 * 三把武器的固定参数。无限备弹用 -1 表示。
 */
public enum WeaponType {

    PISTOL("手枪", "PISTOL", 12, -1, -1, 0.18, 20, 1.15, 1, 0.035, 980,
            new Color(255, 208, 120)),
    SHOTGUN("霰弹枪", "SHOTGUN", 6, 18, 36, 0.80, 12, 1.60, 7, 0.30, 820,
            new Color(255, 146, 74)),
    RIFLE("战术步枪", "RIFLE", 30, 90, 180, 0.09, 10, 1.70, 1, 0.055, 1100,
            new Color(94, 230, 209));

    private final String displayName;
    private final String englishName;
    private final int magazineSize;
    private final int startReserve;
    private final int maxReserve;
    private final double fireInterval;
    private final int damage;
    private final double reloadTime;
    private final int pellets;
    private final double spread;
    private final double bulletSpeed;
    private final Color bulletColor;

    WeaponType(String displayName, String englishName, int magazineSize, int startReserve,
               int maxReserve, double fireInterval, int damage, double reloadTime,
               int pellets, double spread, double bulletSpeed, Color bulletColor) {
        this.displayName = displayName;
        this.englishName = englishName;
        this.magazineSize = magazineSize;
        this.startReserve = startReserve;
        this.maxReserve = maxReserve;
        this.fireInterval = fireInterval;
        this.damage = damage;
        this.reloadTime = reloadTime;
        this.pellets = pellets;
        this.spread = spread;
        this.bulletSpeed = bulletSpeed;
        this.bulletColor = bulletColor;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getEnglishName() {
        return englishName;
    }

    public int getMagazineSize() {
        return magazineSize;
    }

    public int getStartReserve() {
        return startReserve;
    }

    public int getMaxReserve() {
        return maxReserve;
    }

    public double getFireInterval() {
        return fireInterval;
    }

    public int getDamage() {
        return damage;
    }

    public double getReloadTime() {
        return reloadTime;
    }

    public int getPellets() {
        return pellets;
    }

    public double getSpread() {
        return spread;
    }

    public double getBulletSpeed() {
        return bulletSpeed;
    }

    public Color getBulletColor() {
        return bulletColor;
    }

    public boolean hasInfiniteReserve() {
        return startReserve < 0;
    }

    public int getAmmoPickupAmount() {
        switch (this) {
            case SHOTGUN:
                return 8;
            case RIFLE:
                return 35;
            default:
                return 0;
        }
    }
}
