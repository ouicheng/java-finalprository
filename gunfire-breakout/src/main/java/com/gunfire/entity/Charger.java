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
 * 冲锋兵：短暂蓄力后朝玩家方向高速冲刺，速度快但生命值不高。
 */
public final class Charger extends Enemy {

    private double chargeWindup;
    private double dashTimer;
    private double dashCooldown;
    private double dashAngle;

    public Charger(double x, double y) {
        super(x, y, 16, 70, 94, 14, 220);
        dashCooldown = 1.2;
    }

    @Override
    public void update(double dt, World world) {
        tickBase(dt);
        Player player = world.getPlayer();
        aimAtPlayer(world, player);
        double distance = distanceTo(player);

        if (dashTimer > 0) {
            dashTimer -= dt;
            vx = Math.cos(dashAngle) * 470;
            vy = Math.sin(dashAngle) * 470;
            return;
        }

        if (chargeWindup > 0) {
            chargeWindup -= dt;
            vx = 0;
            vy = 0;
            if (chargeWindup <= 0) {
                dashAngle = angle;
                dashTimer = 0.28;
                dashCooldown = 2.4;
            }
            return;
        }

        dashCooldown = Math.max(0, dashCooldown - dt);
        if (distance > 56) {
            steerTowards(player, 1);
        } else {
            vx = 0;
            vy = 0;
        }

        if (dashCooldown <= 0 && distance < 360 && distance > 70
                && world.hasLineOfSight(x, y, player.getX(), player.getY())) {
            chargeWindup = 0.55;
        }
    }

    @Override
    protected void drawBody(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawShadow(g2, 44, 24);
        g2.translate(x, y);
        g2.rotate(angle);
        g2.scale(1.14, 1.14);

        if (chargeWindup > 0) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.65f));
            drawAimGlow(g2, 100, new Color(255, 195, 74));
            g2.setComposite(AlphaComposite.SrcOver);
            g2.setColor(new Color(255, 196, 82, 90));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new Ellipse2D.Double(-24, -24, 48, 48));
        }

        if (dashTimer > 0) {
            g2.setColor(new Color(255, 173, 72, 110));
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(-28, -8, -48, -13);
            g2.drawLine(-28, 0, -54, 0);
            g2.drawLine(-28, 8, -48, 13);
        }

        Path2D.Double topFin = new Path2D.Double();
        topFin.moveTo(-15, -13);
        topFin.lineTo(-28, -22);
        topFin.lineTo(-21, -7);
        topFin.closePath();
        Path2D.Double bottomFin = new Path2D.Double();
        bottomFin.moveTo(-15, 13);
        bottomFin.lineTo(-28, 22);
        bottomFin.lineTo(-21, 7);
        bottomFin.closePath();
        g2.setColor(new Color(53, 34, 20));
        g2.fill(topFin);
        g2.fill(bottomFin);

        Path2D.Double body = new Path2D.Double();
        body.moveTo(19, 0);
        body.lineTo(7, -13);
        body.lineTo(-12, -11);
        body.lineTo(-18, 0);
        body.lineTo(-12, 11);
        body.lineTo(7, 13);
        body.closePath();
        g2.setPaint(new GradientPaint(13, -10, new Color(255, 208, 94),
                -11, 12, new Color(166, 83, 31)));
        g2.fill(body);
        g2.setColor(new Color(255, 230, 165));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(body);

        g2.setColor(new Color(60, 37, 20));
        g2.fill(new Ellipse2D.Double(-4, -6, 13, 12));
        drawCore(g2, 3.6, new Color(255, 204, 82));
        g2.dispose();
    }

    @Override
    public Color getUiColor() {
        return new Color(255, 186, 76);
    }
}
