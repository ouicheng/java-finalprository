package com.gunfire.entity;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

/**
 * 场地中的补给，分为生命和弹药两种。
 */
public final class Pickup {

    private static final double LIFETIME = 18;
    private final PickupType type;
    private final double x;
    private final double y;
    private double life = LIFETIME;
    private double age;
    private boolean collected;

    public Pickup(PickupType type, double x, double y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }

    public void update(double dt) {
        age += dt;
        life -= dt;
    }

    public void render(Graphics2D g) {
        if (life < 3.5 && ((int) (life * 7)) % 2 == 0) {
            return;
        }

        double bob = Math.sin(age * 3.2) * 3;
        double centerY = y + bob;
        Color color = type == PickupType.HEALTH ? new Color(90, 221, 135) : new Color(255, 173, 76);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.16f));
        g2.setColor(color);
        g2.fill(new Ellipse2D.Double(x - 24, centerY - 24, 48, 48));
        g2.setComposite(AlphaComposite.SrcOver);

        g2.setColor(new Color(8, 15, 19, 220));
        g2.fill(new RoundRectangle2D.Double(x - 16, centerY - 16, 32, 32, 9, 9));
        g2.setStroke(new BasicStroke(1.6f));
        g2.setColor(color);
        g2.draw(new RoundRectangle2D.Double(x - 16, centerY - 16, 32, 32, 9, 9));

        if (type == PickupType.HEALTH) {
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Double(x - 7, centerY, x + 7, centerY));
            g2.draw(new Line2D.Double(x, centerY - 7, x, centerY + 7));
        } else {
            g2.setColor(new Color(255, 210, 137));
            for (int i = -1; i <= 1; i++) {
                double bx = x + i * 6;
                g2.fill(new RoundRectangle2D.Double(bx - 2, centerY - 7, 4, 10, 2, 2));
                g2.fill(new Ellipse2D.Double(bx - 2, centerY + 3, 4, 4));
            }
        }
        g2.dispose();
    }

    public boolean canBeCollectedBy(Player player) {
        double dx = player.getX() - x;
        double dy = player.getY() - y;
        double radius = player.getRadius() + 20 + player.getPickupRadiusBonus();
        return !collected && dx * dx + dy * dy < radius * radius
                && (type == PickupType.HEALTH ? player.canHeal() : player.canAcceptAmmo());
    }

    public void collect() {
        collected = true;
    }

    public boolean isCollected() {
        return collected;
    }

    public boolean isExpired() {
        return life <= 0;
    }

    public PickupType getType() {
        return type;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}
