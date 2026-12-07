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
 * 近战敌人：速度快、生命低，会不断向玩家靠近。
 */
public final class Runner extends Enemy {

    public Runner(double x, double y) {
        super(x, y, 13, 35, 132, 9, 100);
    }

    @Override
    public void update(double dt, World world) {
        tickBase(dt);
        Player player = world.getPlayer();
        aimAtPlayer(world, player);
        steerTowards(player, 1);

        double weave = Math.sin(age * 7.5 + x * 0.05) * 0.22;
        double length = Math.hypot(vx, vy);
        if (length > 0.01) {
            double nx = vx / length;
            double ny = vy / length;
            vx += -ny * speed * weave;
            vy += nx * speed * weave;
        }
    }

    @Override
    protected void drawBody(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawShadow(g2, 34, 20);
        g2.translate(x, y);
        g2.rotate(angle);
        g2.scale(1.12, 1.12);

        g2.setColor(new Color(30, 16, 21));
        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double claw = Math.sin(age * 13) * 2;
        g2.drawLine(-8, -9, -19, -15 - (int) claw);
        g2.drawLine(-8, 9, -19, 15 + (int) claw);

        Path2D.Double body = new Path2D.Double();
        body.moveTo(15, 0);
        body.lineTo(4, -11);
        body.lineTo(-11, -8);
        body.lineTo(-6, 0);
        body.lineTo(-11, 8);
        body.lineTo(4, 11);
        body.closePath();
        g2.setPaint(new GradientPaint(14, -8, new Color(255, 126, 105),
                -8, 8, new Color(133, 34, 49)));
        g2.fill(body);
        g2.setColor(new Color(255, 173, 126));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(body);

        g2.setColor(new Color(52, 17, 24));
        g2.fill(new Ellipse2D.Double(-5, -5, 10, 10));
        drawCore(g2, 3.6, new Color(255, 105, 91));
        g2.dispose();
    }
}
