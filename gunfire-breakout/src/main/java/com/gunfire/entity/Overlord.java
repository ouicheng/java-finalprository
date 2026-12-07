package com.gunfire.entity;

import com.gunfire.World;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/**
 * 最终 Boss 终焉核心。近距离时使用扇形弹幕，中距离使用环形弹幕，
 * 并会周期性地进行旋转螺旋射击。生命低于一半后攻击频率加快。
 */
public final class Overlord extends Enemy {

    private double attackTimer = 2.0;
    private double chargeTimer;
    private int pattern;
    private int spiralBursts;
    private double spiralTimer;
    private double spiralAngle;

    public Overlord(double x, double y) {
        super(x, y, 44, 1700, 42, 30, 4000);
    }

    @Override
    public void update(double dt, World world) {
        tickBase(dt);
        Player player = world.getPlayer();
        aimAtPlayer(world, player);
        double distance = distanceTo(player);

        if (spiralBursts > 0) {
            vx = 0;
            vy = 0;
            spiralTimer -= dt;
            if (spiralTimer <= 0) {
                for (int i = 0; i < 10; i++) {
                    double a = spiralAngle + i * Math.PI * 2 / 10;
                    world.spawnEnemyBullet(x, y, a, 275, 8, 5.2);
                }
                world.spawnEnemyShotEffect(x, y, spiralAngle, 8);
                spiralAngle += 0.25;
                spiralBursts--;
                spiralTimer = 0.16;
            }
            if (spiralBursts == 0) {
                attackTimer = enraged() ? 1.3 : 2.0;
            }
            return;
        }

        if (chargeTimer > 0) {
            chargeTimer -= dt;
            vx = 0;
            vy = 0;
            if (chargeTimer <= 0) {
                firePattern(world);
            }
            return;
        }

        if (distance > 330) {
            steerTowards(player, 0.85);
        } else if (distance < 220) {
            steerAway(player, 0.75);
        } else {
            double nx = (player.getX() - x) / Math.max(1, distance);
            double ny = (player.getY() - y) / Math.max(1, distance);
            vx = -ny * speed * 0.4;
            vy = nx * speed * 0.4;
        }

        attackTimer -= dt;
        if (attackTimer <= 0 && world.hasLineOfSight(x, y, player.getX(), player.getY())) {
            chargeTimer = 0.65;
        }
    }

    private void firePattern(World world) {
        if (pattern % 3 == 2) {
            spiralBursts = 5;
            spiralTimer = 0;
            spiralAngle = Math.random() * Math.PI * 2;
        } else if (pattern % 3 == 1) {
            int count = 18;
            double offset = Math.random() * Math.PI * 2;
            for (int i = 0; i < count; i++) {
                double a = offset + i * Math.PI * 2 / count;
                world.spawnEnemyBullet(x, y, a, 285, 9, 5.2);
            }
            world.spawnEnemyShotEffect(x, y, angle, 18);
            attackTimer = enraged() ? 1.3 : 2.0;
        } else {
            int count = 9;
            double muzzleX = x + Math.cos(angle) * 40;
            double muzzleY = y + Math.sin(angle) * 40;
            for (int i = 0; i < count; i++) {
                double a = angle + (i - (count - 1) / 2.0) * 0.13;
                world.spawnEnemyBullet(muzzleX, muzzleY, a, 325, 10, 5.0);
            }
            world.spawnEnemyShotEffect(muzzleX, muzzleY, angle, 16);
            attackTimer = enraged() ? 1.35 : 2.05;
        }
        pattern++;
    }

    private boolean enraged() {
        return getHealthRatio() < 0.5;
    }

    @Override
    protected void drawBody(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawShadow(g2, 106, 68);
        g2.translate(x, y);
        g2.rotate(angle);
        g2.scale(1.08, 1.08);

        Color hot = enraged() ? new Color(255, 122, 68) : new Color(255, 200, 92);
        g2.setColor(new Color(255, 91, 82, 75));
        for (int i = 0; i < 10; i++) {
            double a = age * 0.23 + i * Math.PI / 5;
            g2.drawLine((int) (Math.cos(a) * 55), (int) (Math.sin(a) * 55),
                    (int) (Math.cos(a) * 69), (int) (Math.sin(a) * 69));
        }

        if (chargeTimer > 0) {
            drawAimGlow(g2, 110, new Color(255, 112, 90));
        }

        Path2D.Double ring = new Path2D.Double();
        for (int i = 0; i < 12; i++) {
            double a = Math.PI / 12 + i * Math.PI / 6;
            double px = Math.cos(a) * 45;
            double py = Math.sin(a) * 45;
            if (i == 0) {
                ring.moveTo(px, py);
            } else {
                ring.lineTo(px, py);
            }
        }
        ring.closePath();
        g2.setPaint(new GradientPaint(30, -30, new Color(210, 102, 83),
                -32, 32, new Color(67, 30, 39)));
        g2.fill(ring);
        g2.setColor(new Color(255, 160, 102));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(ring);

        g2.setColor(new Color(34, 22, 26));
        g2.fill(new Ellipse2D.Double(-25, -25, 50, 50));
        g2.setColor(new Color(95, 47, 44));
        g2.fill(new Ellipse2D.Double(-19, -19, 38, 38));

        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3;
            double px = Math.cos(a) * 34;
            double py = Math.sin(a) * 34;
            g2.setColor(new Color(255, 196, 92));
            g2.fill(new Ellipse2D.Double(px - 3.5, py - 3.5, 7, 7));
        }

        g2.setColor(new Color(19, 16, 21));
        g2.fill(new java.awt.geom.RoundRectangle2D.Double(16, -11, 44, 22, 7, 7));
        g2.setColor(new Color(255, 133, 83));
        g2.fill(new java.awt.geom.RoundRectangle2D.Double(55, -6, 10, 12, 3, 3));

        drawCore(g2, 11, hot);
        if (enraged()) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));
            g2.setColor(new Color(255, 73, 68));
            g2.fill(new Ellipse2D.Double(-68, -68, 136, 136));
        }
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
        return "终焉核心";
    }

    @Override
    public String getEnglishName() {
        return "OVERLORD";
    }

    @Override
    public Color getUiColor() {
        return new Color(255, 112, 92);
    }
}
