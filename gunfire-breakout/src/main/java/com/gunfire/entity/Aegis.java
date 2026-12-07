package com.gunfire.entity;

import com.gunfire.World;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/**
 * 盾卫：正面能量盾会大幅降低受到的伤害，但护盾会周期性过载，
 * 而且转向速度较慢，玩家可以绕到侧面或背后攻击。
 */
public final class Aegis extends Enemy {

    private boolean shieldUp = true;
    private double shieldTimer = 2.4;
    private double shieldFlash;

    public Aegis(double x, double y) {
        super(x, y, 20, 120, 62, 12, 280);
    }

    @Override
    public void update(double dt, World world) {
        tickBase(dt);
        Player player = world.getPlayer();
        double desiredAngle = Math.atan2(player.getY() - y, player.getX() - x);
        double turn = Math.atan2(Math.sin(desiredAngle - angle), Math.cos(desiredAngle - angle));
        double maxTurn = 2.1 * dt;
        angle += Math.max(-maxTurn, Math.min(maxTurn, turn));
        double distance = distanceTo(player);

        shieldTimer -= dt;
        if (shieldTimer <= 0) {
            shieldUp = !shieldUp;
            shieldTimer = shieldUp ? 2.4 : 1.5;
        }
        shieldFlash = Math.max(0, shieldFlash - dt);

        double speedFactor = shieldUp ? 0.72 : 1.0;
        if (distance > 150) {
            steerTowards(player, speedFactor);
        } else if (distance < 85) {
            steerAway(player, speedFactor * 0.6);
        } else {
            double nx = (player.getX() - x) / Math.max(1, distance);
            double ny = (player.getY() - y) / Math.max(1, distance);
            vx = -ny * speed * 0.35 * speedFactor;
            vy = nx * speed * 0.35 * speedFactor;
        }
    }

    @Override
    public boolean damage(double amount, double impactDirection) {
        double delta = Math.atan2(Math.sin(impactDirection - angle),
                Math.cos(impactDirection - angle));
        boolean frontal = Math.abs(delta) > 2.0;
        if (shieldUp && frontal) {
            shieldFlash = 0.18;
            return super.damage(amount * 0.35);
        }
        return super.damage(amount);
    }

    @Override
    protected void drawBody(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawShadow(g2, 52, 32);
        g2.translate(x, y);
        g2.rotate(angle);
        g2.scale(1.1, 1.1);

        Path2D.Double rear = new Path2D.Double();
        rear.moveTo(-16, -19);
        rear.lineTo(-28, -10);
        rear.lineTo(-28, 10);
        rear.lineTo(-16, 19);
        rear.closePath();
        g2.setColor(new Color(27, 37, 47));
        g2.fill(rear);

        Path2D.Double hull = new Path2D.Double();
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3;
            double px = Math.cos(a) * 22;
            double py = Math.sin(a) * 22;
            if (i == 0) {
                hull.moveTo(px, py);
            } else {
                hull.lineTo(px, py);
            }
        }
        hull.closePath();
        g2.setPaint(new GradientPaint(16, -16, new Color(132, 178, 226),
                -18, 18, new Color(38, 62, 93)));
        g2.fill(hull);
        g2.setColor(new Color(169, 209, 245));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(hull);

        g2.setColor(new Color(24, 39, 55));
        g2.fill(new Ellipse2D.Double(-9, -9, 18, 18));
        drawCore(g2, 4.5, shieldUp ? new Color(119, 211, 255) : new Color(88, 118, 137));

        if (shieldUp) {
            float alpha = shieldFlash > 0 ? 0.9f : 0.55f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(new Color(154, 236, 255));
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Arc2D.Double(3, -30, 48, 60, -58, 116, Arc2D.OPEN));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.18f));
            g2.setColor(new Color(114, 202, 255));
            g2.fill(new Arc2D.Double(3, -30, 48, 60, -58, 116, Arc2D.PIE));
        } else {
            g2.setColor(new Color(82, 107, 127, 80));
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    1f, new float[]{4f, 6f}, 0f));
            g2.draw(new Arc2D.Double(3, -30, 48, 60, -58, 116, Arc2D.OPEN));
        }
        g2.dispose();
    }

    @Override
    public Color getUiColor() {
        return new Color(102, 178, 255);
    }

    @Override
    public String getDisplayName() {
        return "盾卫";
    }
}
