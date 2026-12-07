package com.gunfire.entity;

import com.gunfire.World;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/**
 * 最终 Boss，交替使用扇形弹幕和环形弹幕。
 */
public final class Commander extends Enemy {

    private double fireTimer = 1.8;
    private double chargeTimer;
    private int pattern;

    public Commander(double x, double y) {
        super(x, y, 36, 640, 47, 22, 1500);
    }

    @Override
    public void update(double dt, World world) {
        tickBase(dt);
        Player player = world.getPlayer();
        aimAtPlayer(world, player);
        double distance = distanceTo(player);

        if (chargeTimer > 0) {
            chargeTimer -= dt;
            vx = 0;
            vy = 0;
            if (chargeTimer <= 0) {
                firePattern(world);
            }
            return;
        }

        boolean hasLineOfSight = world.hasLineOfSight(x, y, player.getX(), player.getY());
        if (!hasLineOfSight) {
            steerTowards(player, 0.8);
        } else if (distance > 300) {
            steerTowards(player, 0.9);
        } else if (distance < 220) {
            steerAway(player, 0.8);
        } else {
            double nx = (player.getX() - x) / Math.max(1, distance);
            double ny = (player.getY() - y) / Math.max(1, distance);
            vx = -ny * speed * 0.45;
            vy = nx * speed * 0.45;
        }

        fireTimer -= dt;
        if (fireTimer <= 0 && hasLineOfSight) {
            chargeTimer = 0.55;
        }
    }

    private void firePattern(World world) {
        double centerAngle = angle;
        double spawnX = x + Math.cos(angle) * 35;
        double spawnY = y + Math.sin(angle) * 35;
        if (pattern % 3 == 2) {
            int bullets = 16;
            double offset = Math.random() * Math.PI * 2;
            for (int i = 0; i < bullets; i++) {
                double a = offset + i * Math.PI * 2 / bullets;
                world.spawnEnemyBullet(x, y, a, 255, 7, 5.3);
            }
            world.spawnEnemyShotEffect(x, y, angle, 24);
        } else {
            int bullets = 7;
            for (int i = 0; i < bullets; i++) {
                double a = centerAngle + (i - (bullets - 1) / 2.0) * 0.14;
                world.spawnEnemyBullet(spawnX, spawnY, a, 300, 9, 5.0);
            }
            world.spawnEnemyShotEffect(spawnX, spawnY, angle, 18);
        }
        pattern++;
        fireTimer = 2.15;
    }

    @Override
    public Color getUiColor() {
        return new Color(255, 102, 93);
    }

    @Override
    protected void drawBody(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawShadow(g2, 86, 54);
        g2.translate(x, y);
        g2.rotate(angle);
        g2.scale(1.1, 1.1);

        g2.setColor(new Color(75, 20, 27, 110));
        for (int i = 0; i < 8; i++) {
            double a = age * 0.35 + i * Math.PI / 4;
            g2.drawLine((int) (Math.cos(a) * 46), (int) (Math.sin(a) * 46),
                    (int) (Math.cos(a) * 58), (int) (Math.sin(a) * 58));
        }

        if (chargeTimer > 0) {
            drawAimGlow(g2, 95, new Color(255, 98, 99));
        }

        Path2D.Double outer = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double a = Math.PI / 10 + i * Math.PI / 5;
            double px = Math.cos(a) * 37;
            double py = Math.sin(a) * 37;
            if (i == 0) {
                outer.moveTo(px, py);
            } else {
                outer.lineTo(px, py);
            }
        }
        outer.closePath();
        g2.setPaint(new GradientPaint(25, -25, new Color(214, 88, 86),
                -28, 25, new Color(74, 25, 31)));
        g2.fill(outer);
        g2.setColor(new Color(255, 137, 103));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(outer);

        g2.setColor(new Color(44, 20, 25));
        g2.fill(new Ellipse2D.Double(-20, -20, 40, 40));
        g2.setColor(new Color(113, 40, 44));
        g2.fill(new Ellipse2D.Double(-15, -15, 30, 30));

        for (int i = 0; i < 4; i++) {
            double a = i * Math.PI / 2;
            double px = Math.cos(a) * 28;
            double py = Math.sin(a) * 28;
            g2.setColor(new Color(255, 180, 90));
            g2.fill(new Ellipse2D.Double(px - 3, py - 3, 6, 6));
        }

        g2.setColor(new Color(19, 16, 20));
        g2.fill(new java.awt.geom.RoundRectangle2D.Double(14, -9, 36, 18, 6, 6));
        g2.setColor(new Color(255, 130, 82));
        g2.fill(new java.awt.geom.RoundRectangle2D.Double(46, -5, 8, 10, 3, 3));

        drawCore(g2, 9, chargeTimer > 0 ? new Color(255, 222, 137) : new Color(255, 87, 82));
        g2.dispose();
    }

    @Override
    protected boolean showsHealthBar() {
        return false;
    }

    @Override
    public boolean isBoss() {
        return true;
    }

    @Override
    public String getDisplayName() {
        return "重装指挥官";
    }

    @Override
    public String getEnglishName() {
        return "COMMANDER";
    }
}
