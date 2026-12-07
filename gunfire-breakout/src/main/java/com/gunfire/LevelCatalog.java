package com.gunfire;

import com.gunfire.entity.EnemyKind;
import com.gunfire.entity.Obstacle;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 六个战役区域的数据表。无尽模式每波循环借用这里的一张场景。
 */
public final class LevelCatalog {

    public static final int LEVEL_COUNT = 6;

    private static final List<LevelDefinition> LEVELS = createLevels();

    private LevelCatalog() {
    }

    public static LevelDefinition campaignLevel(int number) {
        if (number < 1 || number > LEVELS.size()) {
            throw new IllegalArgumentException("Invalid level number: " + number);
        }
        return LEVELS.get(number - 1);
    }

    public static LevelDefinition layout(int index) {
        int wrapped = Math.floorMod(index, LEVELS.size());
        return LEVELS.get(wrapped);
    }

    private static List<LevelDefinition> createLevels() {
        List<LevelDefinition> levels = new ArrayList<LevelDefinition>();

        levels.add(new LevelDefinition(1, "A-01", "外围通道",
                "封锁线的最外层，先夺回落脚点。", new Color(61, 214, 190),
                Arrays.asList(
                        new Obstacle(154, 178, 150, 34),
                        new Obstacle(742, 166, 36, 148),
                        new Obstacle(185, 428, 170, 34),
                        new Obstacle(676, 418, 150, 38)),
                Arrays.asList(
                        WaveDefinition.builder()
                                .add(EnemyKind.RUNNER, 4)
                                .build(),
                        WaveDefinition.builder()
                                .add(EnemyKind.RUNNER, 5)
                                .add(EnemyKind.SHOOTER, 3)
                                .build())));

        levels.add(new LevelDefinition(2, "B-02", "废弃仓储",
                "货箱之间埋着快速接近的冲锋兵。", new Color(255, 177, 74),
                Arrays.asList(
                        new Obstacle(150, 210, 210, 32),
                        new Obstacle(430, 150, 32, 140),
                        new Obstacle(580, 390, 220, 32),
                        new Obstacle(810, 220, 32, 150),
                        new Obstacle(250, 440, 150, 32)),
                Arrays.asList(
                        WaveDefinition.builder()
                                .add(EnemyKind.RUNNER, 4)
                                .add(EnemyKind.SHOOTER, 2)
                                .add(EnemyKind.CHARGER, 2)
                                .build(),
                        WaveDefinition.builder()
                                .add(EnemyKind.RUNNER, 4)
                                .add(EnemyKind.SHOOTER, 2)
                                .add(EnemyKind.CHARGER, 4)
                                .build())));

        levels.add(new LevelDefinition(3, "C-03", "反应堆下层",
                "辐射警报响起，盾卫会挡住正面火力。", new Color(111, 224, 130),
                Arrays.asList(
                        new Obstacle(390, 235, 80, 30),
                        new Obstacle(554, 235, 80, 30),
                        new Obstacle(390, 410, 80, 30),
                        new Obstacle(554, 410, 80, 30),
                        new Obstacle(480, 150, 32, 80),
                        new Obstacle(480, 440, 32, 80)),
                Arrays.asList(
                        WaveDefinition.builder()
                                .add(EnemyKind.RUNNER, 2)
                                .add(EnemyKind.SHOOTER, 3)
                                .add(EnemyKind.AEGIS, 2)
                                .build(),
                        WaveDefinition.builder()
                                .add(EnemyKind.SHOOTER, 2)
                                .add(EnemyKind.CHARGER, 3)
                                .add(EnemyKind.AEGIS, 2)
                                .add(EnemyKind.TANK, 1)
                                .build())));

        levels.add(new LevelDefinition(4, "D-04", "维修隧道",
                "直线视野很长，狙击兵已经架好枪。", new Color(90, 183, 255),
                Arrays.asList(
                        new Obstacle(240, 120, 32, 210),
                        new Obstacle(240, 390, 32, 160),
                        new Obstacle(752, 120, 32, 150),
                        new Obstacle(752, 330, 32, 220),
                        new Obstacle(430, 230, 160, 28),
                        new Obstacle(430, 410, 160, 28)),
                Arrays.asList(
                        WaveDefinition.builder()
                                .add(EnemyKind.RUNNER, 3)
                                .add(EnemyKind.CHARGER, 2)
                                .add(EnemyKind.SNIPER, 2)
                                .build(),
                        WaveDefinition.builder()
                                .add(EnemyKind.CHARGER, 3)
                                .add(EnemyKind.AEGIS, 1)
                                .add(EnemyKind.SNIPER, 2)
                                .add(EnemyKind.TANK, 2)
                                .build())));

        levels.add(new LevelDefinition(5, "E-05", "指挥中枢",
                "突破指挥官的防线，区域核心就在前方。", new Color(196, 139, 255),
                Arrays.asList(
                        new Obstacle(380, 250, 70, 26),
                        new Obstacle(574, 250, 70, 26),
                        new Obstacle(380, 400, 70, 26),
                        new Obstacle(574, 400, 70, 26),
                        new Obstacle(476, 140, 72, 26),
                        new Obstacle(476, 480, 72, 26)),
                Arrays.asList(
                        WaveDefinition.builder()
                                .add(EnemyKind.SHOOTER, 3)
                                .add(EnemyKind.CHARGER, 2)
                                .add(EnemyKind.AEGIS, 2)
                                .add(EnemyKind.TANK, 1)
                                .build(),
                        WaveDefinition.builder()
                                .add(EnemyKind.CHARGER, 2)
                                .add(EnemyKind.AEGIS, 2)
                                .add(EnemyKind.SNIPER, 2)
                                .add(EnemyKind.COMMANDER, 1)
                                .build())));

        levels.add(new LevelDefinition(6, "F-06", "封锁核心",
                "最后的区域，终焉核心正在启动。", new Color(247, 92, 104),
                Arrays.asList(
                        new Obstacle(300, 250, 100, 28),
                        new Obstacle(624, 250, 100, 28),
                        new Obstacle(300, 400, 100, 28),
                        new Obstacle(624, 400, 100, 28),
                        new Obstacle(480, 150, 64, 80),
                        new Obstacle(480, 430, 64, 80)),
                Arrays.asList(
                        WaveDefinition.builder()
                                .add(EnemyKind.CHARGER, 3)
                                .add(EnemyKind.AEGIS, 3)
                                .add(EnemyKind.SNIPER, 3)
                                .add(EnemyKind.TANK, 2)
                                .build(),
                        WaveDefinition.builder()
                                .add(EnemyKind.SHOOTER, 4)
                                .add(EnemyKind.CHARGER, 3)
                                .add(EnemyKind.AEGIS, 2)
                                .add(EnemyKind.OVERLORD, 1)
                                .build())));

        return levels;
    }
}
