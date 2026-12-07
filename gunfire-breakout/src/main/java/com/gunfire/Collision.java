package com.gunfire;

import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;

/**
 * 碰撞检测工具。游戏中的实体都按圆形处理，掩体按矩形处理。
 */
public final class Collision {

    private Collision() {
    }

    public static boolean circleRect(double cx, double cy, double radius, Rectangle2D rect) {
        double closestX = Math.max(rect.getX(), Math.min(cx, rect.getX() + rect.getWidth()));
        double closestY = Math.max(rect.getY(), Math.min(cy, rect.getY() + rect.getHeight()));
        double dx = cx - closestX;
        double dy = cy - closestY;
        return dx * dx + dy * dy <= radius * radius;
    }

    public static boolean segmentRect(double x1, double y1, double x2, double y2, Rectangle2D rect) {
        return rect.intersectsLine(x1, y1, x2, y2)
                || rect.contains(x1, y1)
                || rect.contains(x2, y2);
    }

    public static boolean segmentCircle(double x1, double y1, double x2, double y2,
                                        double cx, double cy, double radius) {
        return Line2D.ptSegDistSq(x1, y1, x2, y2, cx, cy) <= radius * radius;
    }

    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public static double length(double x, double y) {
        return Math.sqrt(x * x + y * y);
    }
}
