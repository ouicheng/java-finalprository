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
 * 重装敌人：移动慢、生命高，通过接触伤害逼迫玩家换位。
 */
public final class Tank extends Enemy {

    public Tank(double x, double y) {
        super(x, y, 24, 190, 56, 18, 300);
    }

    @Override
    public void update(double dt, World world) {
        tickBase(dt);
        Player player = world.getPlayer();
        aimAtPlayer(world, player);
        steerTowards(player, 1);
    }

    @Override
    public Color getUiColor() {
        return new Color(255, 148, 86);
    }

    @Override
    protected void drawBody(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawShadow(g2, 62, 39);
        g2.translate(x, y);
        g2.rotate(angle);
        g2.scale(1.1, 1.1);

        g2.setColor(new Color(45, 23, 19));
        g2.fill(new RoundRectangle2D.Double(-22, -26, 38, 12, 7, 7));
        g2.fill(new RoundRectangle2D.Double(-22, 14, 38, 12, 7, 7));
        g2.setColor(new Color(150, 70, 40));
        for (int i = 0; i < 4; i++) {
            g2.fill(new RoundRectangle2D.Double(-18 + i * 8, -24, 4, 8, 2, 2));
            g2.fill(new RoundRectangle2D.Double(-18 + i * 8, 16, 4, 8, 2, 2));
        }

        Path2D.Double hull = new Path2D.Double();
        for (int i = 0; i < 8; i++) {
            double a = Math.PI / 8 + i * Math.PI / 4;
            double px = Math.cos(a) * 25;
            double py = Math.sin(a) * 25;
            if (i == 0) {
                hull.moveTo(px, py);
            } else {
                hull.lineTo(px, py);
            }
        }
        hull.closePath();
        g2.setPaint(new GradientPaint(18, -18, new Color(220, 128, 77),
                -15, 20, new Color(91, 38, 35)));
        g2.fill(hull);
        g2.setColor(new Color(251, 181, 112));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(hull);

        g2.setColor(new Color(59, 26, 24));
        g2.fill(new RoundRectangle2D.Double(-15, -16, 25, 32, 8, 8));
        g2.setColor(new Color(120, 56, 43));
        g2.fill(new RoundRectangle2D.Double(-9, -12, 17, 24, 5, 5));

        g2.setColor(new Color(22, 15, 15));
        g2.fill(new RoundRectangle2D.Double(10, -6, 27, 12, 4, 4));
        g2.setColor(new Color(255, 171, 80));
        g2.fill(new RoundRectangle2D.Double(33, -4, 7, 8, 2, 2));

        g2.setColor(new Color(47, 22, 22));
        g2.fill(new Ellipse2D.Double(-3, -5, 10, 10));
        g2.setColor(new Color(255, 107, 74));
        g2.fill(new Ellipse2D.Double(0, -2, 4, 4));
        g2.dispose();
    }

    @Override
    protected boolean showsHealthBar() {
        return true;
    }
}
