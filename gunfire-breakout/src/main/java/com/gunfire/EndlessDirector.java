package com.gunfire;

import com.gunfire.entity.EnemyKind;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 无尽模式的波次生成器。随着波次增加逐步解锁新的敌人类型，
 * 并在第 5、10、15……波加入 Boss。
 */
public final class EndlessDirector {

    private EndlessDirector() {
    }

    public static WaveDefinition createWave(int wave, Random random) {
        WaveDefinition.Builder builder = WaveDefinition.builder();
        List<EnemyKind> pool = unlockedKinds(wave);
        int budget = Math.min(28, 5 + wave * 2);
        int units = 0;

        while (budget > 0 && units < 20) {
            EnemyKind kind = pool.get(random.nextInt(pool.size()));
            int cost = cost(kind);
            if (cost > budget) {
                kind = EnemyKind.RUNNER;
                cost = 1;
            }
            builder.add(kind, 1);
            budget -= cost;
            units++;
        }

        if (wave % 10 == 0) {
            builder.add(EnemyKind.OVERLORD, 1);
        } else if (wave % 5 == 0) {
            builder.add(EnemyKind.COMMANDER, 1);
        }
        return builder.build();
    }

    private static List<EnemyKind> unlockedKinds(int wave) {
        List<EnemyKind> pool = new ArrayList<EnemyKind>();
        pool.add(EnemyKind.RUNNER);
        if (wave >= 2) {
            pool.add(EnemyKind.SHOOTER);
        }
        if (wave >= 3) {
            pool.add(EnemyKind.CHARGER);
        }
        if (wave >= 4) {
            pool.add(EnemyKind.AEGIS);
        }
        if (wave >= 5) {
            pool.add(EnemyKind.SNIPER);
        }
        if (wave >= 6) {
            pool.add(EnemyKind.TANK);
        }
        return pool;
    }

    private static int cost(EnemyKind kind) {
        switch (kind) {
            case SHOOTER:
            case CHARGER:
                return 2;
            case AEGIS:
            case SNIPER:
                return 3;
            case TANK:
                return 4;
            default:
                return 1;
        }
    }

    public static double healthScale(int wave) {
        return Math.min(7.0, 1.0 + (wave - 1) * 0.085);
    }

    public static double speedScale(int wave) {
        return Math.min(1.35, 1.0 + (wave - 1) * 0.009);
    }

    public static double damageScale(int wave) {
        return Math.min(3.4, 1.0 + (wave - 1) * 0.04);
    }
}
