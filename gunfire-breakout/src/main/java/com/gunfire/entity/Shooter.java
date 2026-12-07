package com.gunfire.entity;

import com.gunfire.World;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * 远程敌人：尝试与玩家保持距离，有视线时蓄力并发射子弹。
 */
public final class Shooter extends Enemy {

    private final int strafeDirection;
    private double fireTimer;
    private double chargeTimer;

    public Shooter(double x, double y) {
        super(x, y, 15, 55, 84, 6, 150);
        strafeDirection = Math.random() < 0.5 ? -1 : 1;
        fireTimer = 1.0 + Math.random() * 0.9;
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
                double spread = (Math.random() - 0.5) * 0.08;
                double muzzleX = x + Math.cos(angle) * 22;
                double muzzleY = y + Math.sin(angle) * 22;
                world.spawnEnemyBullet(muzzleX, muzzleY, angle + spread, 330, 9, 4.6);
                world.spawnEnemyShotEffect(muzzleX, muzzleY, angle, 10);
                fireTimer = 1.55 + Math.random() * 1.0;
            }
            return;
        }

        fireTimer -= dt;
        boolean hasLineOfSight = world.hasLineOfSight(x, y, player.getX(), player.getY());

        if (!hasLineOfSight) {
            // 看不到玩家时主动绕出掩体，而不是在掩体后面来回平移。
            steerTowards(player, 0.9);
        } else if (distance > 300) {
            steerTowards(player, 1);
        } else if (distance < 190) {
            steerAway(player, 0.9);
        } else {
            double nx = (player.getX() - x) / Math.max(1, distance);
            double ny = (player.getY() - y) / Math.max(1, distance);
            vx = -ny * speed * 0.55 * strafeDirection;
            vy = nx * speed * 0.55 * strafeDirection;
        }

        if (fireTimer <= 0 && distance < 560 && hasLineOfSight) {
            chargeTimer = 0.42;
        }
    }

    @Override
    public Color getUiColor() {
        return new Color(203, 139, 255);
    }

    @Override
    protected void drawBody(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawShadow(g2, 38, 23);
        g2.translate(x, y);
        g2.rotate(angle);
        g2.scale(1.12, 1.12);

        if (chargeTimer > 0) {
            drawAimGlow(g2, 80, new Color(255, 105, 190));
        }

        g2.setColor(new Color(33, 22, 45));
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(-8, -10, -18, -16);
        g2.drawLine(-8, 10, -18, 16);

        Path2D.Double shell = new Path2D.Double();
        shell.moveTo(16, 0);
        shell.lineTo(6, -13);
        shell.lineTo(-11, -10);
        shell.lineTo(-14, 0);
        shell.lineTo(-11, 10);
        shell.lineTo(6, 13);
        shell.closePath();
        g2.setPaint(new GradientPaint(12, -8, new Color(196, 141, 255),
                -10, 10, new Color(83, 45, 119)));
        g2.fill(shell);
        g2.setColor(new Color(227, 186, 255));
        g2.setStroke(new BasicStroke(1.3f));
        g2.draw(shell);

        g2.setColor(new Color(13, 17, 25));
        g2.fill(new RoundRectangle2D.Double(7, -3, 24, 6, 3, 3));
        g2.setColor(new Color(255, 127, 193));
        g2.fill(new RoundRectangle2D.Double(26, -2, 7, 4, 2, 2));

        g2.setColor(new Color(40, 21, 58));
        g2.fill(new Ellipse2D.Double(-8, -8, 16, 16));
        drawCore(g2, 4.2, chargeTimer > 0 ? new Color(255, 120, 202) : new Color(191, 135, 255));
        g2.dispose();
    }
}
