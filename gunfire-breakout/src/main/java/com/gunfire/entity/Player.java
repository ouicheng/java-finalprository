package com.gunfire.entity;

import com.gunfire.GameConfig;
import com.gunfire.InputState;
import com.gunfire.Upgrade;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.EnumMap;

/**
 * 玩家角色，负责移动、冲刺、瞄准、生命、三把武器和强化属性。
 */
public final class Player {

    public static final int BASE_MAX_HEALTH = 120;
    private static final double RADIUS = 15;
    private static final double RENDER_SCALE = 1.18;
    private static final double MOVE_SPEED = 218;
    private static final double DASH_SPEED = 650;
    private static final double DASH_DURATION = 0.15;
    private static final double BASE_DASH_COOLDOWN = 1.65;

    private final Weapon[] weapons = {
            new Weapon(WeaponType.PISTOL),
            new Weapon(WeaponType.SHOTGUN),
            new Weapon(WeaponType.RIFLE)
    };

    private double x;
    private double y;
    private double vx;
    private double vy;
    private double aimAngle;
    private double movePhase;
    private double age;

    private int maxHealth = BASE_MAX_HEALTH;
    private int health = BASE_MAX_HEALTH;
    private int weaponIndex;
    private double weaponSwitchTimer;
    private double hitCooldown;
    private double dashTimer;
    private double dashCooldown;
    private double dashDirX;
    private double dashDirY;
    private double muzzleTimer;
    private double recoil;
    private boolean alive = true;

    private double damageMultiplier = 1.0;
    private double fireRateMultiplier = 1.0;
    private double reloadSpeedMultiplier = 1.0;
    private double moveSpeedMultiplier = 1.0;
    private double dashCooldownMultiplier = 1.0;
    private double damageTakenMultiplier = 1.0;
    private int lifesteal;
    private double pickupRadiusBonus;
    private final EnumMap<Upgrade, Integer> upgradeCounts =
            new EnumMap<Upgrade, Integer>(Upgrade.class);

    public Player(double x, double y) {
        this.x = x;
        this.y = y;
        this.aimAngle = -Math.PI / 2;
    }

    public void update(double dt, InputState input) {
        if (!alive) {
            vx = 0;
            vy = 0;
            return;
        }

        age += dt;
        hitCooldown = Math.max(0, hitCooldown - dt);
        dashCooldown = Math.max(0, dashCooldown - dt);
        muzzleTimer = Math.max(0, muzzleTimer - dt);
        recoil = Math.max(0, recoil - dt * 55);
        weaponSwitchTimer = Math.max(0, weaponSwitchTimer - dt);

        double dx = input.getMouseX() - x;
        double dy = input.getMouseY() - y;
        if (dx * dx + dy * dy > 16) {
            aimAngle = Math.atan2(dy, dx);
        }

        handleWeaponInput(input);

        for (Weapon weapon : weapons) {
            weapon.update(dt);
        }

        if (input.wasPressed(KeyEvent.VK_R)) {
            getCurrentWeapon().startReload(reloadSpeedMultiplier);
        }
        if (getCurrentWeapon().getMagazine() == 0 && weaponSwitchTimer <= 0) {
            getCurrentWeapon().startReload(reloadSpeedMultiplier);
        }

        double moveX = 0;
        double moveY = 0;
        if (input.isHeld(KeyEvent.VK_A)) {
            moveX -= 1;
        }
        if (input.isHeld(KeyEvent.VK_D)) {
            moveX += 1;
        }
        if (input.isHeld(KeyEvent.VK_W)) {
            moveY -= 1;
        }
        if (input.isHeld(KeyEvent.VK_S)) {
            moveY += 1;
        }

        double length = Math.hypot(moveX, moveY);
        if (length > 0) {
            moveX /= length;
            moveY /= length;
        }

        if (dashTimer > 0) {
            dashTimer -= dt;
            vx = dashDirX * DASH_SPEED;
            vy = dashDirY * DASH_SPEED;
        } else {
            if (dashCooldown <= 0 && input.wasPressed(KeyEvent.VK_SPACE)) {
                double dashX = moveX;
                double dashY = moveY;
                if (dashX == 0 && dashY == 0) {
                    dashX = Math.cos(aimAngle);
                    dashY = Math.sin(aimAngle);
                }
                dashDirX = dashX;
                dashDirY = dashY;
                dashTimer = DASH_DURATION;
                dashCooldown = BASE_DASH_COOLDOWN * dashCooldownMultiplier;
                hitCooldown = Math.max(hitCooldown, DASH_DURATION);
                vx = dashDirX * DASH_SPEED;
                vy = dashDirY * DASH_SPEED;
            } else {
                vx = moveX * MOVE_SPEED * moveSpeedMultiplier;
                vy = moveY * MOVE_SPEED * moveSpeedMultiplier;
            }
        }

        if (length > 0 && dashTimer <= 0) {
            movePhase += dt * 12;
        }
    }

    private void handleWeaponInput(InputState input) {
        int requested = weaponIndex;
        if (input.wasPressed(KeyEvent.VK_1)) {
            requested = 0;
        } else if (input.wasPressed(KeyEvent.VK_2)) {
            requested = 1;
        } else if (input.wasPressed(KeyEvent.VK_3)) {
            requested = 2;
        } else if (input.getWheelRotation() > 0) {
            requested = (weaponIndex + 1) % weapons.length;
        } else if (input.getWheelRotation() < 0) {
            requested = (weaponIndex + weapons.length - 1) % weapons.length;
        }
        if (requested != weaponIndex) {
            getCurrentWeapon().cancelReload();
            weaponIndex = requested;
            weaponSwitchTimer = 0.12;
        }
    }

    /**
     * 扣下一发子弹。返回 true 表示枪械完成了一次射击。
     */
    public boolean consumeShot() {
        if (!canShoot()) {
            return false;
        }
        if (!getCurrentWeapon().fire(1.0 / fireRateMultiplier)) {
            return false;
        }
        muzzleTimer = 0.07;
        recoil = 3;
        if (getCurrentWeapon().getMagazine() == 0) {
            getCurrentWeapon().startReload(reloadSpeedMultiplier);
        }
        return true;
    }

    public boolean canShoot() {
        return alive && dashTimer <= 0 && weaponSwitchTimer <= 0
                && getCurrentWeapon().canFire();
    }

    /**
     * 返回 true 表示这次伤害确实生效；冲刺和受击无敌时间内返回 false。
     */
    public boolean takeDamage(int amount) {
        if (!alive || isInvulnerable()) {
            return false;
        }
        int reduced = Math.max(1, (int) Math.round(amount * damageTakenMultiplier));
        health = Math.max(0, health - reduced);
        hitCooldown = 0.72;
        if (health == 0) {
            alive = false;
        }
        return true;
    }

    public void heal(int amount) {
        health = Math.min(maxHealth, health + amount);
    }

    /**
     * 一次性补满弹匣和备弹。
     */
    public void refillAllAmmo() {
        for (Weapon weapon : weapons) {
            weapon.refill();
        }
    }

    /**
     * 战役进入下一个区域时给玩家一次补给。生命只恢复 20%，备弹补满。
     */
    public void prepareForNewLevel() {
        heal((int) Math.round(maxHealth * 0.2));
        refillAllAmmo();
        hitCooldown = 0;
    }

    public void addAmmo() {
        for (Weapon weapon : weapons) {
            if (!weapon.getType().hasInfiniteReserve()) {
                weapon.addReserve(weapon.getType().getAmmoPickupAmount());
            }
        }
    }

    /**
     * 应用三选一强化。属性通过乘法叠加，因此不同强化之间可以互相放大。
     */
    public void applyUpgrade(Upgrade upgrade) {
        if (upgrade == null) {
            return;
        }
        Integer existing = upgradeCounts.get(upgrade);
        upgradeCounts.put(upgrade, existing == null ? 1 : existing + 1);

        switch (upgrade) {
            case DAMAGE:
                damageMultiplier *= 1.15;
                break;
            case VITALITY:
                maxHealth += 20;
                heal(20);
                break;
            case FIRE_RATE:
                fireRateMultiplier *= 1.08;
                break;
            case RELOAD:
                reloadSpeedMultiplier *= 1.15;
                break;
            case MOBILITY:
                moveSpeedMultiplier *= 1.07;
                break;
            case DASH_CAPACITOR:
                dashCooldownMultiplier *= 0.88;
                break;
            case ARMOR:
                damageTakenMultiplier *= 0.92;
                break;
            case LIFESTEAL:
                lifesteal += 2;
                break;
            case MAGNET:
                pickupRadiusBonus += 25;
                break;
            case SUPPLY:
                refillAllAmmo();
                heal(25);
                break;
            default:
                break;
        }
    }

    public int getUpgradeCount(Upgrade upgrade) {
        Integer count = upgradeCounts.get(upgrade);
        return count == null ? 0 : count;
    }

    public int getTotalUpgradeCount() {
        int total = 0;
        for (int count : upgradeCounts.values()) {
            total += count;
        }
        return total;
    }

    public boolean canAcceptAmmo() {
        for (Weapon weapon : weapons) {
            if (!weapon.getType().hasInfiniteReserve() && !weapon.isReserveFull()) {
                return true;
            }
        }
        return false;
    }

    public boolean canHeal() {
        return health < maxHealth;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void render(Graphics2D g) {
        if (!alive) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.10f));
        g2.setColor(GameConfig.TEAL);
        g2.fill(new Ellipse2D.Double(x - 31, y - 31, 62, 62));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.22f));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(new Ellipse2D.Double(x - 22, y - 22, 44, 44));
        g2.setComposite(AlphaComposite.SrcOver);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.38f));
        g2.setColor(Color.BLACK);
        g2.fill(new Ellipse2D.Double(x - 19, y + 10, 38, 14));
        g2.setComposite(AlphaComposite.SrcOver);

        boolean blink = isInvulnerable() && ((int) (age * 24) % 2 == 0);
        if (blink) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
        }

        g2.translate(x, y);
        g2.rotate(aimAngle);
        g2.scale(RENDER_SCALE, RENDER_SCALE);

        g2.setColor(new Color(10, 18, 23));
        g2.fill(new RoundRectangle2D.Double(-20, -13, 17, 9, 6, 6));
        g2.fill(new RoundRectangle2D.Double(-20, 4, 17, 9, 6, 6));
        g2.setColor(new Color(39, 78, 78));
        g2.fill(new RoundRectangle2D.Double(-16 - Math.sin(movePhase) * 2, -12, 9, 7, 5, 5));
        g2.fill(new RoundRectangle2D.Double(-16 + Math.sin(movePhase) * 2, 5, 9, 7, 5, 5));

        g2.setColor(new Color(16, 45, 44));
        g2.fill(new Ellipse2D.Double(-16, -16, 32, 32));
        g2.setPaint(new GradientPaint(-10, -10, new Color(70, 228, 204),
                13, 14, new Color(21, 110, 108)));
        g2.fill(new Ellipse2D.Double(-14, -14, 28, 28));
        g2.setColor(new Color(9, 37, 40));
        g2.setStroke(new BasicStroke(2.2f));
        g2.draw(new Ellipse2D.Double(-14, -14, 28, 28));

        g2.setColor(new Color(26, 55, 59));
        g2.fill(new RoundRectangle2D.Double(-9, -12, 15, 7, 5, 5));
        g2.fill(new RoundRectangle2D.Double(-9, 5, 15, 7, 5, 5));

        drawWeapon(g2);

        g2.setPaint(new GradientPaint(0, -9, new Color(146, 255, 233),
                4, 10, new Color(34, 132, 129)));
        g2.fill(new Ellipse2D.Double(-4, -9, 18, 18));
        g2.setColor(new Color(9, 31, 34));
        g2.draw(new Ellipse2D.Double(-4, -9, 18, 18));
        g2.setColor(new Color(19, 46, 50));
        g2.fill(new RoundRectangle2D.Double(2, -4, 12, 8, 4, 4));
        g2.setColor(GameConfig.ACCENT);
        g2.fill(new RoundRectangle2D.Double(-13, -3, 4, 6, 2, 2));

        if (muzzleTimer > 0) {
            drawMuzzleFlash(g2);
        }

        g2.dispose();
    }

    private void drawWeapon(Graphics2D g2) {
        WeaponType type = getCurrentWeapon().getType();
        double recoilOffset = recoil;
        g2.setStroke(new BasicStroke(1.2f));
        g2.setColor(new Color(8, 13, 16));
        if (type == WeaponType.SHOTGUN) {
            g2.fill(new RoundRectangle2D.Double(8 - recoilOffset, -4, 25, 8, 3, 3));
            g2.setColor(new Color(99, 72, 45));
            g2.fill(new RoundRectangle2D.Double(11 - recoilOffset, -3, 13, 6, 2, 2));
            g2.setColor(GameConfig.ACCENT);
            g2.fill(new RoundRectangle2D.Double(29 - recoilOffset, -3, 6, 6, 2, 2));
        } else if (type == WeaponType.RIFLE) {
            g2.fill(new RoundRectangle2D.Double(6 - recoilOffset, -3, 31, 6, 3, 3));
            g2.setColor(new Color(45, 72, 78));
            g2.fill(new RoundRectangle2D.Double(9 - recoilOffset, -6, 12, 12, 2, 2));
            g2.setColor(GameConfig.TEAL);
            g2.fill(new RoundRectangle2D.Double(30 - recoilOffset, -2, 7, 4, 2, 2));
        } else {
            g2.fill(new RoundRectangle2D.Double(8 - recoilOffset, -3, 20, 6, 3, 3));
            g2.setColor(new Color(62, 88, 94));
            g2.fill(new RoundRectangle2D.Double(11 - recoilOffset, -4, 8, 8, 2, 2));
            g2.setColor(GameConfig.ACCENT);
            g2.fill(new RoundRectangle2D.Double(24 - recoilOffset, -2, 5, 4, 2, 2));
        }
    }

    private void drawMuzzleFlash(Graphics2D g2) {
        double tip = getLocalGunLength() + 2;
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(new Color(255, 225, 142, 210));
        for (int i = 0; i < 5; i++) {
            double spread = Math.sin((age * 90) + i * 2.1) * 0.5;
            g2.drawLine((int) tip, 0,
                    (int) (tip + 9 + Math.cos(spread) * 7), (int) (Math.sin(spread) * 7));
        }
        g2.setColor(new Color(255, 245, 195, 235));
        g2.fill(new Ellipse2D.Double(tip - 1, -4, 8, 8));
    }

    private double getLocalGunLength() {
        switch (getCurrentWeapon().getType()) {
            case SHOTGUN:
                return 37;
            case RIFLE:
                return 39;
            default:
                return 30;
        }
    }

    public double getGunLength() {
        return getLocalGunLength() * RENDER_SCALE;
    }

    public double getGunTipX() {
        return x + Math.cos(aimAngle) * getGunLength();
    }

    public double getGunTipY() {
        return y + Math.sin(aimAngle) * getGunLength();
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getVx() {
        return vx;
    }

    public double getVy() {
        return vy;
    }

    public double getRadius() {
        return RADIUS;
    }

    public double getAimAngle() {
        return aimAngle;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public boolean isAlive() {
        return alive;
    }

    public boolean isInvulnerable() {
        return hitCooldown > 0 || dashTimer > 0;
    }

    public boolean isDashing() {
        return dashTimer > 0;
    }

    public double getDashCharge() {
        double max = BASE_DASH_COOLDOWN * dashCooldownMultiplier;
        return Math.max(0, Math.min(1, 1 - (dashCooldown / max)));
    }

    public double getDamageMultiplier() {
        return damageMultiplier;
    }

    public double getFireRateMultiplier() {
        return fireRateMultiplier;
    }

    public double getReloadSpeedMultiplier() {
        return reloadSpeedMultiplier;
    }

    public double getMoveSpeedMultiplier() {
        return moveSpeedMultiplier;
    }

    public double getDashCooldownMultiplier() {
        return dashCooldownMultiplier;
    }

    public double getDamageReduction() {
        return 1.0 - damageTakenMultiplier;
    }

    public int getLifesteal() {
        return lifesteal;
    }

    public double getPickupRadiusBonus() {
        return pickupRadiusBonus;
    }

    public double getMuzzleTimer() {
        return muzzleTimer;
    }

    public Weapon getCurrentWeapon() {
        return weapons[weaponIndex];
    }

    public Weapon getWeapon(int index) {
        return weapons[index];
    }

    public int getWeaponCount() {
        return weapons.length;
    }

    public int getWeaponIndex() {
        return weaponIndex;
    }
}
