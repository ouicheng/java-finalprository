package com.gunfire.entity;

import java.awt.geom.Rectangle2D;

/**
 * 矩形掩体，同时阻挡玩家移动、子弹和敌方视线。
 */
public final class Obstacle {

    private final Rectangle2D.Double bounds;

    public Obstacle(double x, double y, double width, double height) {
        this.bounds = new Rectangle2D.Double(x, y, width, height);
    }

    public Rectangle2D.Double getBounds() {
        return bounds;
    }
}
