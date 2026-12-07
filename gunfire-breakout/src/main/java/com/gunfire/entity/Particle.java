package com.gunfire.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;

/**
 * 通用粒子，用于枪口火花、弹壳、命中碎屑和击毁效果。
 */
public final class Particle {

    private double x;
    private double y;
    private double vx;
    private double vy;
    private final double maxLife;
    private double life;
    private final double baseSize;
    private final Color color;
    private final boolean square;
    private final double drag;

    public Particle(double x, double y, double vx, double vy, double life,
                    double size, Color color, boolean square) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = life;
        this.baseSize = size;
        this.color = color;
        this.square = square;
        this.drag = 2.8;
    }

    public void update(double dt) {
        x += vx * dt;
        y += vy * dt;
        vx *= Math.max(0, 1 - drag * dt);
        vy *= Math.max(0, 1 - drag * dt);
        life -= dt;
    }

    public void render(Graphics2D g) {
        double progress = Math.max(0, life / maxLife);
        float alpha = (float) Math.min(1, progress * 1.6);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.9f));
        g2.setColor(color);
        double size = baseSize * (0.5 + progress * 0.8);
        if (square) {
            g2.fill(new Rectangle2D.Double(x - size / 2, y - size / 2, size, size));
        } else {
            g2.fill(new Ellipse2D.Double(x - size / 2, y - size / 2, size, size));
        }
        g2.dispose();
    }

    public boolean isAlive() {
        return life > 0;
    }
}
