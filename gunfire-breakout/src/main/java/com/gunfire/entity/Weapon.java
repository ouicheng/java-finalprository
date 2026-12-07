package com.gunfire.entity;

/**
 * 单把武器的运行时数据：弹匣、备弹、射击冷却和换弹进度。
 */
public final class Weapon {

    private final WeaponType type;
    private int magazine;
    private int reserve;
    private double cooldown;
    private double reloadTimer;
    private double reloadTotal;

    public Weapon(WeaponType type) {
        this.type = type;
        this.magazine = type.getMagazineSize();
        this.reserve = type.getStartReserve();
    }

    public void update(double dt) {
        cooldown = Math.max(0, cooldown - dt);
        if (reloadTimer > 0) {
            reloadTimer -= dt;
            if (reloadTimer <= 0) {
                reloadTimer = 0;
                finishReload();
            }
        }
    }

    public boolean canFire() {
        return cooldown <= 0 && !isReloading() && magazine > 0;
    }

    public boolean fire() {
        return fire(1.0);
    }

    /**
     * cooldownScale 小于 1 时射速变快，由玩家的射速强化传入。
     */
    public boolean fire(double cooldownScale) {
        if (!canFire()) {
            return false;
        }
        magazine--;
        cooldown = type.getFireInterval() * Math.max(0.25, cooldownScale);
        return true;
    }

    public boolean startReload() {
        return startReload(1.0);
    }

    /**
     * speedMultiplier 大于 1 时换弹更快。
     */
    public boolean startReload(double speedMultiplier) {
        if (isReloading() || magazine >= type.getMagazineSize()) {
            return false;
        }
        if (!type.hasInfiniteReserve() && reserve <= 0) {
            return false;
        }
        reloadTotal = type.getReloadTime() / Math.max(0.4, speedMultiplier);
        reloadTimer = reloadTotal;
        return true;
    }

    /**
     * 补满弹匣和备弹，用于战地补给和区域切换。
     */
    public void refill() {
        cancelReload();
        magazine = type.getMagazineSize();
        if (!type.hasInfiniteReserve()) {
            reserve = type.getMaxReserve();
        }
    }

    public void cancelReload() {
        reloadTimer = 0;
        reloadTotal = 0;
    }

    public void addReserve(int amount) {
        if (type.hasInfiniteReserve()) {
            return;
        }
        reserve = Math.min(type.getMaxReserve(), reserve + amount);
    }

    private void finishReload() {
        int needed = type.getMagazineSize() - magazine;
        if (type.hasInfiniteReserve()) {
            magazine += needed;
        } else {
            int loaded = Math.min(needed, reserve);
            magazine += loaded;
            reserve -= loaded;
        }
        reloadTotal = 0;
    }

    public boolean isReloading() {
        return reloadTimer > 0;
    }

    /**
     * 已完成的装弹进度，0 到 1。
     */
    public double getReloadProgress() {
        if (!isReloading() || reloadTotal <= 0) {
            return 0;
        }
        return 1 - (reloadTimer / reloadTotal);
    }

    public WeaponType getType() {
        return type;
    }

    public int getMagazine() {
        return magazine;
    }

    public int getReserve() {
        return reserve;
    }

    public int getReserveDisplay() {
        return type.hasInfiniteReserve() ? -1 : reserve;
    }

    public boolean isReserveFull() {
        return type.hasInfiniteReserve() || reserve >= type.getMaxReserve();
    }

    public boolean isMagazineFull() {
        return magazine >= type.getMagazineSize();
    }
}
