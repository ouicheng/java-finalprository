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
 * 狙击兵：远距离锁定玩家，经过明显蓄力后发射高速子弹。
 */
public final class Sniper extends Enemy {

    private double aimTimer;
    private double fireCooldown = 1.8;
    private double targetX;
    private double targetY;

    public Sniper(double x, double y) {
        super(x, y, 16, 65, 72, 7, 230);
    }

    @Override
    public void update(double dt, World world) {
        tickBase(dt);
        Player player = world.getPlayer();
        aimAtPlayer(world, player);
        double distance = distanceTo(player);
        targetX = player.getX();
        targetY = player.getY();

        if (aimTimer > 0) {
            aimTimer -= dt;
            vx = 0;
            vy = 0;
            if (aimTimer <= 0) {
                double muzzleX = x + Math.cos(angle) * 30;
                double muzzleY = y + Math.sin(angle) * 30;
                world.spawnEnemyBullet(muzzleX, muzzleY, angle, 1120, 18, 4.0);
                world.spawnEnemyShotEffect(muzzleX, muzzleY, angle, 12);
                fireCooldown = 2.5;
            }
            return;
        }

        fireCooldown -= dt;
        boolean los = world.hasLineOfSight(x, y, player.getX(), player.getY());
        if (distance < 270) {
            steerAway(player, 1);
        } else if (distance > 500) {
            steerTowards(player, 0.9);
        } else {
            double nx = (player.getX() - x) / Math.max(1, distance);
            double ny = (player.getY() - y) / Math.max(1, distance);
            vx = -ny * speed * 0.55;
            vy = nx * speed * 0.55;
        }

        if (fireCooldown <= 0 && distance < 620 && los) {
            aimTimer = 0.9;
            fireCooldown = 0.1;
        }
    }

    @Override
    protected void drawBody(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (aimTimer > 0) {
            Graphics2D laser = (Graphics2D) g.create();
            laser.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            laser.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
            laser.setColor(new Color(255, 95, 95));
            laser.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    1f, new float[]{6f, 5f}, 0f));
            laser.draw(new java.awt.geom.Line2D.Double(
                    x + Math.cos(angle) * 28, y + Math.sin(angle) * 28, targetX, targetY));
            laser.dispose();
        }

        drawShadow(g2, 40, 24);
        g2.translate(x, y);
        g2.rotate(angle);
        g2.scale(1.08, 1.08);

        Path2D.Double topFin = new Path2D.Double();
        topFin.moveTo(-13, -12);
        topFin.lineTo(-28, -16);
        topFin.lineTo(-17, -3);
        topFin.closePath();
        Path2D.Double bottomFin = new Path2D.Double();
        bottomFin.moveTo(-13, 12);
        bottomFin.lineTo(-28, 16);
        bottomFin.lineTo(-17, 3);
        bottomFin.closePath();
        g2.setColor(new Color(25, 29, 36));
        g2.fill(topFin);
        g2.fill(bottomFin);

        Path2D.Double hull = new Path2D.Double();
        hull.moveTo(20, 0);
        hull.lineTo(5, -12);
        hull.lineTo(-12, -13);
        hull.lineTo(-17, 0);
        hull.lineTo(-12, 13);
        hull.lineTo(5, 12);
        hull.closePath();
        g2.setPaint(new GradientPaint(13, -11, new Color(184, 217, 225),
                -13, 12, new Color(54, 91, 108)));
        g2.fill(hull);
        g2.setColor(new Color(190, 233, 238));
        g2.setStroke(new BasicStroke(1.3f));
        g2.draw(hull);

        g2.setColor(new Color(22, 30, 38));
        g2.fill(new java.awt.geom.RoundRectangle2D.Double(8, -3, 37, 6, 3, 3));
        g2.setColor(new Color(115, 229, 255));
        g2.fill(new java.awt.geom.RoundRectangle2D.Double(42, -2, 6, 4, 2, 2));
        drawCore(g2, 3.8, new Color(151, 238, 255));
        g2.dispose();
    }

    @Override
    public Color getUiColor() {
        return new Color(143, 226, 255);
    }

    @Override
    public String getDisplayName() {
        return "狙击兵";
    }
}
