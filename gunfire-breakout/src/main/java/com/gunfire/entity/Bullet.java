package com.gunfire.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

/**
 * 玩家或敌人发射的子弹，保存上一帧位置用于线段碰撞和拖尾。
 */
public final class Bullet {

    private final double radius;
    private final int damage;
    private final boolean fromPlayer;
    private final Color color;
    private double lifeLeft;

    private double x;
    private double y;
    private double previousX;
    private double previousY;
    private double vx;
    private double vy;
    private boolean active = true;

    public Bullet(double x, double y, double vx, double vy, double radius,
                  int damage, boolean fromPlayer, Color color) {
        this.x = x;
        this.y = y;
        this.previousX = x;
        this.previousY = y;
        this.vx = vx;
        this.vy = vy;
        this.radius = radius;
        this.damage = damage;
        this.fromPlayer = fromPlayer;
        this.color = color;
        this.lifeLeft = fromPlayer ? 1.6 : 3.0;
    }

    public void update(double dt) {
        previousX = x;
        previousY = y;
        x += vx * dt;
        y += vy * dt;
        lifeLeft -= dt;
        if (lifeLeft <= 0) {
            active = false;
        }
    }

    public void render(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double visualRadius = radius * (fromPlayer ? 1.3 : 1.18);
        double trailFactor = fromPlayer ? 0.032 : 0.040;
        double tailX = x - vx * trailFactor;
        double tailY = y - vy * trailFactor;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fromPlayer ? 0.48f : 0.34f));
        g2.setColor(color);
        g2.setStroke(new java.awt.BasicStroke((float) (visualRadius * 2.3),
                java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(tailX, tailY, x, y));
        g2.setComposite(AlphaComposite.SrcOver);

        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 68));
        g2.fill(new Ellipse2D.Double(x - visualRadius * 2.8, y - visualRadius * 2.8,
                visualRadius * 5.6, visualRadius * 5.6));
        g2.setColor(color);
        g2.fill(new Ellipse2D.Double(x - visualRadius, y - visualRadius,
                visualRadius * 2, visualRadius * 2));
        g2.setColor(new Color(255, 255, 255, fromPlayer ? 235 : 195));
        g2.fill(new Ellipse2D.Double(x - visualRadius * 0.5, y - visualRadius * 0.5,
                visualRadius, visualRadius));

        if (fromPlayer) {
            g2.setStroke(new java.awt.BasicStroke(1f, java.awt.BasicStroke.CAP_ROUND,
                    java.awt.BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 150));
            g2.draw(new Line2D.Double(x - visualRadius * 3.5, y, x - visualRadius * 1.4, y));
            g2.draw(new Line2D.Double(x + visualRadius * 1.4, y, x + visualRadius * 3.5, y));
        }
        g2.dispose();
    }

    public void deactivate() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isFromPlayer() {
        return fromPlayer;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getPreviousX() {
        return previousX;
    }

    public double getPreviousY() {
        return previousY;
    }

    public double getRadius() {
        return radius;
    }

    public int getDamage() {
        return damage;
    }

    public Color getColor() {
        return color;
    }
}
