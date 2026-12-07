package com.gunfire;

import com.gunfire.entity.Obstacle;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 一个大区域的固定数据：名称、色调、掩体布局和波次序列。
 */
public final class LevelDefinition {

    private final int number;
    private final String code;
    private final String name;
    private final String subtitle;
    private final Color accent;
    private final List<Obstacle> obstacles;
    private final List<WaveDefinition> waves;

    public LevelDefinition(int number, String code, String name, String subtitle,
                           Color accent, List<Obstacle> obstacles, List<WaveDefinition> waves) {
        this.number = number;
        this.code = code;
        this.name = name;
        this.subtitle = subtitle;
        this.accent = accent;
        this.obstacles = Collections.unmodifiableList(new ArrayList<Obstacle>(obstacles));
        this.waves = Collections.unmodifiableList(new ArrayList<WaveDefinition>(waves));
    }

    public int getNumber() {
        return number;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public Color getAccent() {
        return accent;
    }

    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    public List<WaveDefinition> getWaves() {
        return waves;
    }

    public int getWaveCount() {
        return waves.size();
    }
}
