package com.gunfire;

import com.gunfire.entity.EnemyKind;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * 一个波次的敌人组成。通过 Builder 添加类型和数量，避免在 World 中写大段 switch。
 */
public final class WaveDefinition {

    private final EnumMap<EnemyKind, Integer> counts;

    private WaveDefinition(EnumMap<EnemyKind, Integer> counts) {
        this.counts = counts;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Map<EnemyKind, Integer> getCounts() {
        return Collections.unmodifiableMap(counts);
    }

    public int getTotalEnemies() {
        int total = 0;
        for (int count : counts.values()) {
            total += count;
        }
        return total;
    }

    public boolean hasBoss() {
        for (EnemyKind kind : counts.keySet()) {
            if (kind.isBoss()) {
                return true;
            }
        }
        return false;
    }

    public static final class Builder {
        private final EnumMap<EnemyKind, Integer> counts = new EnumMap<EnemyKind, Integer>(EnemyKind.class);

        public Builder add(EnemyKind kind, int count) {
            if (count <= 0) {
                return this;
            }
            Integer existing = counts.get(kind);
            counts.put(kind, (existing == null ? 0 : existing) + count);
            return this;
        }

        public WaveDefinition build() {
            if (counts.isEmpty()) {
                throw new IllegalStateException("A wave must contain at least one enemy");
            }
            return new WaveDefinition(new EnumMap<EnemyKind, Integer>(counts));
        }
    }
}
