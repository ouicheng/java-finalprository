package com.gunfire.entity;

import com.gunfire.Collision;
import com.gunfire.GameConfig;
import com.gunfire.World;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * 敌人抽象基类，集中处理生命、受伤、接触冷却、血条和绕障状态。
 */
public abstract class Enemy {

    protected double x;
    protected double y;
    protected double vx;
    protected double vy;
    protected double angle;
    protected final double radius;
    protected double health;
    protected double maxHealth;
    protected double speed;
    protected int contactDamage;
    protected final int scoreValue;

    protected double age;
    protected double hitFlash;
    protected double contactCooldown;
    protected boolean dead;
    private int avoidDirection = Math.random() < 0.5 ? -1 : 1;
    private double avoidTimer;
    private double avoidDirX;
    private double avoidDirY;

    protected Enemy(double x, double y, double radius, double health, double speed,
                    int contactDamage, int scoreValue) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.health = health;
        this.maxHealth = health;
        this.speed = speed;
        this.contactDamage = contactDamage;
        this.scoreValue = scoreValue;
    }

    public abstract void update(double dt, World world);

    protected abstract void drawBody(Graphics2D g);

    protected void tickBase(double dt) {
        age += dt;
        hitFlash = Math.max(0, hitFlash - dt);
        contactCooldown = Math.max(0, contactCooldown - dt);
    }

    public final void render(Graphics2D g) {
        drawGlow(g);
        drawBody(g);
        if (hitFlash > 0) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                    (float) Math.min(0.55, hitFlash * 5)));
            g2.setColor(Color.WHITE);
            double glowRadius = radius * 1.2 + 2;
            g2.fill(new Ellipse2D.Double(x - glowRadius, y - glowRadius,
                    glowRadius * 2, glowRadius * 2));
            g2.dispose();
        }
        if (showsHealthBar()) {
            drawHealthBar(g);
        }
    }

    private void drawGlow(Graphics2D g) {
        Color color = getUiColor();
        double scale = isBoss() ? 1.35 : 1.18;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.09f));
        g2.setColor(color);
        double glowSize = radius * 4.2 * scale;
        g2.fill(new Ellipse2D.Double(x - glowSize / 2, y - glowSize / 2, glowSize, glowSize));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.22f));
        g2.setStroke(new BasicStroke(1f));
        double ring = radius * 1.5 * scale;
        g2.draw(new Ellipse2D.Double(x - ring, y - ring, ring * 2, ring * 2));
        g2.dispose();
    }

    protected boolean showsHealthBar() {
        return health < maxHealth;
    }

    protected void drawHealthBar(Graphics2D g) {
        double width = Math.max(30, radius * 2.2);
        double left = x - width / 2;
        double top = y - radius * 1.2 - 12;
        g.setColor(new Color(5, 8, 11, 190));
        g.fill(new RoundRectangle2D.Double(left - 1, top - 1, width + 2, 5, 3, 3));
        g.setColor(new Color(238, 84, 96));
        g.fill(new RoundRectangle2D.Double(left, top, width * getHealthRatio(), 3, 2, 2));
    }

    protected void drawShadow(Graphics2D g, double width, double height) {
        g.setColor(new Color(0, 0, 0, 80));
        g.fill(new Ellipse2D.Double(x - width / 2, y - height / 2 + 5, width, height));
    }

    protected double aimAtPlayer(World world, Player player) {
        angle = Math.atan2(player.getY() - y, player.getX() - x);
        return angle;
    }

    protected void steerTowards(Player player, double speedMultiplier) {
        double dx = player.getX() - x;
        double dy = player.getY() - y;
        double distance = Math.hypot(dx, dy);
        if (distance < 0.001) {
            vx = 0;
            vy = 0;
            return;
        }
        vx = dx / distance * speed * speedMultiplier;
        vy = dy / distance * speed * speedMultiplier;
    }

    protected void steerAway(Player player, double speedMultiplier) {
        double dx = x - player.getX();
        double dy = y - player.getY();
        double distance = Math.hypot(dx, dy);
        if (distance < 0.001) {
            vx = speed;
            vy = 0;
            return;
        }
        vx = dx / distance * speed * speedMultiplier;
        vy = dy / distance * speed * speedMultiplier;
    }

    public boolean damage(double amount) {
        if (dead) {
            return false;
        }
        health -= amount;
        hitFlash = 0.13;
        if (health <= 0) {
            health = 0;
            dead = true;
            return true;
        }
        return false;
    }

    /**
     * 带攻击方向信息的受伤接口。盾卫会覆盖它，从正面来的火力只造成部分伤害。
     */
    public boolean damage(double amount, double impactDirection) {
        return damage(amount);
    }

    /**
     * 无尽模式生成敌人时进行强度缩放。只应在敌人刚创建时调用。
     */
    public void scaleStats(double healthMultiplier, double speedMultiplier, double damageMultiplier) {
        maxHealth *= healthMultiplier;
        health = maxHealth;
        speed *= speedMultiplier;
        contactDamage = Math.max(1, (int) Math.round(contactDamage * damageMultiplier));
    }

    public boolean canDealContactDamage() {
        return contactCooldown <= 0;
    }

    public void resetContactCooldown() {
        contactCooldown = 0.85;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void nudgeVelocity(double dx, double dy) {
        vx += dx;
        vy += dy;
    }

    public int getAvoidDirection() {
        return avoidDirection;
    }

    public void flipAvoidDirection() {
        avoidDirection = -avoidDirection;
    }

    public boolean isAvoiding() {
        return avoidTimer > 0;
    }

    public void startAvoiding(double dirX, double dirY, double seconds) {
        double length = Math.hypot(dirX, dirY);
        if (length < 0.001) {
            avoidTimer = 0;
            return;
        }
        avoidDirX = dirX / length;
        avoidDirY = dirY / length;
        avoidTimer = seconds;
    }

    public void stopAvoiding() {
        avoidTimer = 0;
    }

    public void tickAvoiding(double dt) {
        avoidTimer = Math.max(0, avoidTimer - dt);
    }

    public double getAvoidDirX() {
        return avoidDirX;
    }

    public double getAvoidDirY() {
        return avoidDirY;
    }

    protected void drawAimGlow(Graphics2D g2, double length, Color color) {
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                1f, new float[]{4f, 5f}, 0f));
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 95));
        g2.drawLine((int) (radius - 2), 0, (int) (radius + length), 0);
    }

    protected void drawCore(Graphics2D g2, double coreRadius, Color color) {
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 55));
        g2.fill(new Ellipse2D.Double(-coreRadius * 2, -coreRadius * 2,
                coreRadius * 4, coreRadius * 4));
        g2.setColor(color);
        g2.fill(new Ellipse2D.Double(-coreRadius, -coreRadius, coreRadius * 2, coreRadius * 2));
        g2.setColor(new Color(255, 244, 220, 220));
        g2.fill(new Ellipse2D.Double(-coreRadius * 0.4, -coreRadius * 0.4,
                coreRadius * 0.8, coreRadius * 0.8));
    }

    public double distanceTo(Player player) {
        return Collision.length(player.getX() - x, player.getY() - y);
    }

    public String getDisplayName() {
        return "敌人";
    }

    public String getEnglishName() {
        return "HOSTILE";
    }

    public boolean isBoss() {
        return false;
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
        return radius;
    }

    public double getHealth() {
        return health;
    }

    public double getMaxHealth() {
        return maxHealth;
    }

    public double getHealthRatio() {
        return Math.max(0, Math.min(1, health / maxHealth));
    }

    public int getContactDamage() {
        return contactDamage;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public boolean isDead() {
        return dead;
    }

    public Color getUiColor() {
        return GameConfig.RED;
    }
}
