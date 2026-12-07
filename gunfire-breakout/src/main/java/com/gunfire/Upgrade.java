package com.gunfire;

import java.awt.Color;

/**
 * 区域/波次完成后出现的三选一强化。所有强化都可以叠加，
 * 其中 SUPPLY 是即时生效的补给道具，其余为永久属性。
 */
public enum Upgrade {

    DAMAGE("穿甲弹头", "DMG", "所有武器伤害 +15%", "能力强化", new Color(255, 118, 92)),
    VITALITY("强化装甲", "VIT", "生命上限 +20，并回复 20 点生命", "能力强化", new Color(103, 219, 137)),
    FIRE_RATE("高速扳机", "RPM", "射击速度 +8%", "能力强化", new Color(255, 192, 76)),
    RELOAD("快速换弹", "RLD", "换弹速度 +15%", "能力强化", new Color(98, 199, 224)),
    MOBILITY("轻型外骨骼", "MOV", "移动速度 +7%", "能力强化", new Color(77, 223, 195)),
    DASH_CAPACITOR("冲刺电容", "DSH", "冲刺冷却 -12%", "能力强化", new Color(94, 153, 255)),
    ARMOR("复合护甲", "ARM", "受到的伤害 -8%（乘法叠加）", "能力强化", new Color(166, 170, 210)),
    LIFESTEAL("吸血弹头", "LCH", "击败敌人后回复 2 点生命", "能力强化", new Color(240, 112, 156)),
    MAGNET("磁力回收", "MAG", "补给拾取范围 +25", "能力强化", new Color(185, 136, 255)),
    SUPPLY("战地补给", "SUP", "补满全部弹药，并回复 25 点生命", "战地道具", new Color(255, 210, 108));

    private final String displayName;
    private final String tag;
    private final String description;
    private final String category;
    private final Color color;

    Upgrade(String displayName, String tag, String description, String category, Color color) {
        this.displayName = displayName;
        this.tag = tag;
        this.description = description;
        this.category = category;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getTag() {
        return tag;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public Color getColor() {
        return color;
    }
}
