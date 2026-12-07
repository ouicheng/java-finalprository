package com.gunfire;

import com.gunfire.entity.Aegis;
import com.gunfire.entity.Bullet;
import com.gunfire.entity.Charger;
import com.gunfire.entity.Commander;
import com.gunfire.entity.Enemy;
import com.gunfire.entity.EnemyKind;
import com.gunfire.entity.Obstacle;
import com.gunfire.entity.Overlord;
import com.gunfire.entity.Particle;
import com.gunfire.entity.Pickup;
import com.gunfire.entity.PickupType;
import com.gunfire.entity.Player;
import com.gunfire.entity.Runner;
import com.gunfire.entity.Shooter;
import com.gunfire.entity.Sniper;
import com.gunfire.entity.Tank;
import com.gunfire.entity.Weapon;
import com.gunfire.entity.WeaponType;

import java.awt.Color;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 游戏世界：负责实体更新、碰撞、六大区域、无尽波次、计分和强化选择。
 */
public final class World {

    public enum WavePhase {
        PREPARING,
        FIGHTING,
        CLEARING,
        REWARD
    }

    private final Random random = new Random();
    private final List<Obstacle> obstacles = new ArrayList<Obstacle>();
    private final List<Enemy> enemies = new ArrayList<Enemy>();
    private final List<Bullet> bullets = new ArrayList<Bullet>();
    private final List<Pickup> pickups = new ArrayList<Pickup>();
    private final List<Particle> particles = new ArrayList<Particle>();
    private final List<Upgrade> upgradeChoices = new ArrayList<Upgrade>();

    private GameMode mode = GameMode.CAMPAIGN;
    private Player player;
    private Enemy boss;
    private LevelDefinition level;

    private int levelNumber;
    private int waveInLevel;
    private int wavesInLevel;
    private int endlessWave;
    private WaveDefinition currentWaveDefinition;
    private WavePhase phase = WavePhase.PREPARING;
    private double phaseTimer;

    private int score;
    private int kills;
    private int shotsFired;
    private int shotsHit;
    private double elapsedTime;
    private boolean playerDead;
    private boolean victory;
    private boolean upgradePending;
    private String upgradeTitle = "";
    private String upgradeSubtitle = "";
    private double enemyDamageMultiplier = 1.0;

    private double damageFlash;
    private double hitMarker;
    private String bannerTitle = "";
    private String bannerSubtitle = "";
    private Color bannerColor = GameConfig.ACCENT;
    private double bannerTimer;
    private double bannerDuration;
    private String toastText = "";
    private double toastTimer;

    public World() {
        startCampaign();
    }

    public void startCampaign() {
        mode = GameMode.CAMPAIGN;
        resetRunState();
        player = new Player(centerX(), centerY());
        levelNumber = 0;
        endlessWave = 0;
        loadCampaignLevel(1, true);
    }

    public void startEndless() {
        mode = GameMode.ENDLESS;
        resetRunState();
        player = new Player(centerX(), centerY());
        levelNumber = 0;
        endlessWave = 1;
        beginEndlessWave(1);
    }

    private void resetRunState() {
        enemies.clear();
        bullets.clear();
        pickups.clear();
        particles.clear();
        upgradeChoices.clear();
        obstacles.clear();
        boss = null;
        level = LevelCatalog.campaignLevel(1);
        score = 0;
        kills = 0;
        shotsFired = 0;
        shotsHit = 0;
        elapsedTime = 0;
        playerDead = false;
        victory = false;
        upgradePending = false;
        upgradeTitle = "";
        upgradeSubtitle = "";
        enemyDamageMultiplier = 1.0;
        phase = WavePhase.PREPARING;
        phaseTimer = 2.2;
        damageFlash = 0;
        hitMarker = 0;
        bannerTitle = "";
        bannerSubtitle = "";
        bannerTimer = 0;
        bannerDuration = 0;
        toastText = "";
        toastTimer = 0;
    }

    private void loadCampaignLevel(int number, boolean initialLevel) {
        level = LevelCatalog.campaignLevel(number);
        levelNumber = number;
        wavesInLevel = level.getWaveCount();
        waveInLevel = 1;
        currentWaveDefinition = null;
        boss = null;
        enemyDamageMultiplier = 1.0;
        obstacles.clear();
        obstacles.addAll(level.getObstacles());
        clearCombatants();

        player.setPosition(centerX(), centerY());
        if (!initialLevel) {
            player.prepareForNewLevel();
        }

        phase = WavePhase.PREPARING;
        phaseTimer = 2.4;
        upgradePending = false;
        upgradeChoices.clear();
        showBanner(level.getCode() + " // " + level.getName(),
                level.getSubtitle(), 2.7, level.getAccent());
    }

    private void beginEndlessWave(int wave) {
        endlessWave = wave;
        level = LevelCatalog.layout(wave - 1);
        levelNumber = 0;
        wavesInLevel = 0;
        waveInLevel = 0;
        boss = null;
        enemyDamageMultiplier = EndlessDirector.damageScale(wave);
        obstacles.clear();
        obstacles.addAll(level.getObstacles());
        clearCombatants();
        player.setPosition(centerX(), centerY());

        currentWaveDefinition = EndlessDirector.createWave(wave, random);
        phase = WavePhase.PREPARING;
        phaseTimer = wave == 1 ? 2.4 : 1.9;
        upgradePending = false;
        upgradeChoices.clear();
        showBanner("WAVE " + wave,
                wave == 1 ? "无尽封锁开始，每波结束后三选一" : "敌人强度正在提升",
                2.0, level.getAccent());
    }

    private void clearCombatants() {
        enemies.clear();
        bullets.clear();
        pickups.clear();
        particles.clear();
        boss = null;
        damageFlash = 0;
        hitMarker = 0;
    }

    public void update(double dt, InputState input) {
        if (playerDead || victory || upgradePending) {
            return;
        }

        elapsedTime += dt;
        updateTimers(dt);
        player.update(dt, input);
        movePlayer(dt);

        if (input.isMouseDown() && player.canShoot()) {
            firePlayerWeapon();
        }
        if (player.isDashing()) {
            spawnDashTrail();
        }

        updatePreparation(dt);
        updateEnemies(dt);
        applySeparation();
        moveEnemies(dt);
        checkEnemyContacts();
        updateBullets(dt);
        enemies.removeIf(Enemy::isDead);

        updatePickups(dt);
        updateParticles(dt);

        if (!player.isAlive()) {
            handlePlayerDeath();
            return;
        }

        if (phase == WavePhase.FIGHTING && enemies.isEmpty()) {
            completeWave();
        }
        updateClearTimer(dt);
    }

    private void updateTimers(double dt) {
        damageFlash = Math.max(0, damageFlash - dt * 1.7);
        hitMarker = Math.max(0, hitMarker - dt);
        bannerTimer = Math.max(0, bannerTimer - dt);
        toastTimer = Math.max(0, toastTimer - dt);
    }

    private void updatePreparation(double dt) {
        if (phase != WavePhase.PREPARING) {
            return;
        }
        phaseTimer -= dt;
        if (phaseTimer <= 0) {
            startWave();
        }
    }

    private void updateClearTimer(double dt) {
        if (phase != WavePhase.CLEARING) {
            return;
        }
        phaseTimer -= dt;
        if (phaseTimer > 0) {
            return;
        }

        if (mode == GameMode.ENDLESS) {
            beginUpgrade();
            return;
        }

        if (waveInLevel < wavesInLevel) {
            waveInLevel++;
            phase = WavePhase.PREPARING;
            phaseTimer = 1.6;
        } else {
            beginUpgrade();
        }
    }

    private void startWave() {
        if (mode == GameMode.CAMPAIGN) {
            currentWaveDefinition = level.getWaves().get(waveInLevel - 1);
        }
        phase = WavePhase.FIGHTING;
        Enemy spawnedBoss = null;

        for (Map.Entry<EnemyKind, Integer> entry : currentWaveDefinition.getCounts().entrySet()) {
            for (int i = 0; i < entry.getValue(); i++) {
                Enemy enemy = createEnemy(entry.getKey());
                spawnEnemy(enemy);
                if (enemy.isBoss()) {
                    spawnedBoss = enemy;
                }
            }
        }
        boss = spawnedBoss;

        if (boss != null) {
            showBanner("高危目标", boss.getDisplayName() + " 已进入战场", 2.3, GameConfig.RED);
        }
    }

    private Enemy createEnemy(EnemyKind kind) {
        switch (kind) {
            case RUNNER:
                return new Runner(0, 0);
            case SHOOTER:
                return new Shooter(0, 0);
            case TANK:
                return new Tank(0, 0);
            case CHARGER:
                return new Charger(0, 0);
            case AEGIS:
                return new Aegis(0, 0);
            case SNIPER:
                return new Sniper(0, 0);
            case COMMANDER:
                return new Commander(0, 0);
            case OVERLORD:
                return new Overlord(0, 0);
            default:
                throw new IllegalArgumentException("Unknown enemy kind: " + kind);
        }
    }

    private void spawnEnemy(Enemy enemy) {
        if (mode == GameMode.ENDLESS) {
            enemy.scaleStats(EndlessDirector.healthScale(endlessWave),
                    EndlessDirector.speedScale(endlessWave),
                    EndlessDirector.damageScale(endlessWave));
        }
        Point2D.Double spawn = findSpawnPoint(enemy.getRadius());
        enemy.setPosition(spawn.x, spawn.y);
        enemies.add(enemy);
        for (int i = 0; i < 12; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            double speed = 15 + random.nextDouble() * 65;
            particles.add(new Particle(spawn.x, spawn.y,
                    Math.cos(a) * speed, Math.sin(a) * speed,
                    0.25 + random.nextDouble() * 0.35,
                    1.5 + random.nextDouble() * 2.5,
                    enemy.isBoss() ? GameConfig.ACCENT : enemy.getUiColor(), true));
        }
    }

    private Point2D.Double findSpawnPoint(double radius) {
        double inset = 52;
        for (int attempt = 0; attempt < 70; attempt++) {
            double x;
            double y;
            int side = random.nextInt(4);
            if (side == 0) {
                x = GameConfig.ARENA_X + inset + random.nextDouble() * (GameConfig.ARENA_WIDTH - inset * 2);
                y = GameConfig.ARENA_Y + inset;
            } else if (side == 1) {
                x = GameConfig.ARENA_RIGHT - inset;
                y = GameConfig.ARENA_Y + inset + random.nextDouble() * (GameConfig.ARENA_HEIGHT - inset * 2);
            } else if (side == 2) {
                x = GameConfig.ARENA_X + inset + random.nextDouble() * (GameConfig.ARENA_WIDTH - inset * 2);
                y = GameConfig.ARENA_BOTTOM - inset;
            } else {
                x = GameConfig.ARENA_X + inset;
                y = GameConfig.ARENA_Y + inset + random.nextDouble() * (GameConfig.ARENA_HEIGHT - inset * 2);
            }
            if (!isBlocked(x, y, radius + 3)
                    && distance(x, y, player.getX(), player.getY()) > 260) {
                return new Point2D.Double(x, y);
            }
        }
        return new Point2D.Double(GameConfig.ARENA_RIGHT - 80, GameConfig.ARENA_BOTTOM - 80);
    }

    private void movePlayer(double dt) {
        double nextX = player.getX() + player.getVx() * dt;
        if (!isBlocked(nextX, player.getY(), player.getRadius())) {
            player.setPosition(nextX, player.getY());
        }
        double nextY = player.getY() + player.getVy() * dt;
        if (!isBlocked(player.getX(), nextY, player.getRadius())) {
            player.setPosition(player.getX(), nextY);
        }
    }

    private void updateEnemies(double dt) {
        for (Enemy enemy : enemies) {
            if (!enemy.isDead()) {
                enemy.update(dt, this);
            }
        }
    }

    private void applySeparation() {
        for (int i = 0; i < enemies.size(); i++) {
            Enemy a = enemies.get(i);
            if (a.isDead()) {
                continue;
            }
            for (int j = i + 1; j < enemies.size(); j++) {
                Enemy b = enemies.get(j);
                if (b.isDead()) {
                    continue;
                }
                double dx = b.getX() - a.getX();
                double dy = b.getY() - a.getY();
                double distance = Math.hypot(dx, dy);
                double minimum = a.getRadius() + b.getRadius() + 3;
                if (distance > 0.01 && distance < minimum) {
                    double push = (minimum - distance) * 8.5;
                    double nx = dx / distance;
                    double ny = dy / distance;
                    a.nudgeVelocity(-nx * push, -ny * push);
                    b.nudgeVelocity(nx * push, ny * push);
                }
            }
        }
    }

    private void moveEnemies(double dt) {
        for (Enemy enemy : enemies) {
            if (!enemy.isDead()) {
                moveEnemyWithAvoidance(enemy, dt);
            }
        }
    }

    /**
     * 先沿 x / y 轴做普通滑动，若被掩体挡住，则改为沿掩体切线绕行。
     */
    private void moveEnemyWithAvoidance(Enemy enemy, double dt) {
        if (enemy.isAvoiding()) {
            enemy.tickAvoiding(dt);
            double speed = Math.hypot(enemy.getVx(), enemy.getVy());
            if (speed > 1) {
                double step = speed * dt;
                if (tryMoveEnemy(enemy, enemy.getAvoidDirX() * step, enemy.getAvoidDirY() * step)) {
                    return;
                }
            }
            enemy.stopAvoiding();
        }

        double startX = enemy.getX();
        double startY = enemy.getY();
        double stepX = enemy.getVx() * dt;
        double stepY = enemy.getVy() * dt;

        double nextX = startX + stepX;
        if (!isBlocked(nextX, startY, enemy.getRadius())) {
            enemy.setPosition(nextX, startY);
        }
        double nextY = startY + stepY;
        if (!isBlocked(enemy.getX(), nextY, enemy.getRadius())) {
            enemy.setPosition(enemy.getX(), nextY);
        }

        double desired = Math.hypot(stepX, stepY);
        double moved = Math.hypot(enemy.getX() - startX, enemy.getY() - startY);
        if (desired < 0.001 || moved > desired * 0.36) {
            return;
        }

        double speed = Math.max(enemy.getRadius() * 3.2, Math.hypot(enemy.getVx(), enemy.getVy()));
        double step = speed * dt;
        int verticalSign = player.getY() >= enemy.getY() ? 1 : -1;
        int horizontalSign = player.getX() >= enemy.getX() ? 1 : -1;
        if (Math.abs(enemy.getVx()) >= Math.abs(enemy.getVy())) {
            if (startAvoidance(enemy, 0, verticalSign, step)) {
                return;
            }
            if (startAvoidance(enemy, 0, -verticalSign, step)) {
                return;
            }
        } else {
            if (startAvoidance(enemy, horizontalSign, 0, step)) {
                return;
            }
            if (startAvoidance(enemy, -horizontalSign, 0, step)) {
                return;
            }
        }

        if (startAvoidance(enemy, -enemy.getVy(), enemy.getVx(), step)) {
            return;
        }
        enemy.flipAvoidDirection();
        startAvoidance(enemy, enemy.getVy(), -enemy.getVx(), step);
    }

    private boolean startAvoidance(Enemy enemy, double dirX, double dirY, double step) {
        if (dirX == 0 && dirY == 0) {
            return false;
        }
        double length = Math.hypot(dirX, dirY);
        double probeX = enemy.getX() + dirX / length * step * 2.2;
        double probeY = enemy.getY() + dirY / length * step * 2.2;
        if (isBlocked(probeX, probeY, enemy.getRadius())) {
            return false;
        }
        enemy.startAvoiding(dirX, dirY, 0.9);
        tryMoveEnemy(enemy, dirX / length * step, dirY / length * step);
        return true;
    }

    private boolean tryMoveEnemy(Enemy enemy, double dx, double dy) {
        boolean moved = false;
        double nextX = enemy.getX() + dx;
        if (!isBlocked(nextX, enemy.getY(), enemy.getRadius())) {
            enemy.setPosition(nextX, enemy.getY());
            moved = true;
        }
        double nextY = enemy.getY() + dy;
        if (!isBlocked(enemy.getX(), nextY, enemy.getRadius())) {
            enemy.setPosition(enemy.getX(), nextY);
            moved = true;
        }
        return moved;
    }

    private void checkEnemyContacts() {
        if (!player.isAlive()) {
            return;
        }
        for (Enemy enemy : enemies) {
            if (enemy.isDead() || !enemy.canDealContactDamage()) {
                continue;
            }
            double dx = player.getX() - enemy.getX();
            double dy = player.getY() - enemy.getY();
            double touchDistance = player.getRadius() + enemy.getRadius() + 1;
            if (dx * dx + dy * dy < touchDistance * touchDistance) {
                enemy.resetContactCooldown();
                damagePlayer(enemy.getContactDamage());
            }
        }
    }

    private void firePlayerWeapon() {
        Weapon weapon = player.getCurrentWeapon();
        WeaponType type = weapon.getType();
        if (!player.consumeShot()) {
            return;
        }

        double baseAngle = player.getAimAngle();
        double muzzleX = player.getGunTipX();
        double muzzleY = player.getGunTipY();
        int pelletCount = type.getPellets();
        int bulletDamage = Math.max(1, (int) Math.round(type.getDamage() * player.getDamageMultiplier()));
        for (int i = 0; i < pelletCount; i++) {
            double angle;
            if (pelletCount > 1) {
                angle = baseAngle + (i - (pelletCount - 1) / 2.0)
                        * (type.getSpread() / (pelletCount - 1));
                angle += (random.nextDouble() - 0.5) * 0.035;
            } else {
                angle = baseAngle + (random.nextDouble() - 0.5) * type.getSpread();
            }
            double spawnX = player.getX() + Math.cos(angle) * 7;
            double spawnY = player.getY() + Math.sin(angle) * 7;
            bullets.add(new Bullet(spawnX, spawnY,
                    Math.cos(angle) * type.getBulletSpeed(),
                    Math.sin(angle) * type.getBulletSpeed(),
                    3, bulletDamage, true, type.getBulletColor()));
        }
        shotsFired += pelletCount;
        spawnMuzzleEffects(muzzleX, muzzleY, baseAngle, type);
    }

    private void spawnMuzzleEffects(double x, double y, double angle, WeaponType type) {
        for (int i = 0; i < 5; i++) {
            double a = angle + (random.nextDouble() - 0.5) * 0.75;
            double speed = 70 + random.nextDouble() * 190;
            particles.add(new Particle(x, y, Math.cos(a) * speed, Math.sin(a) * speed,
                    0.12 + random.nextDouble() * 0.18,
                    1.5 + random.nextDouble() * 2.2, type.getBulletColor(), false));
        }
        double sideAngle = angle + Math.PI / 2;
        particles.add(new Particle(x, y, Math.cos(sideAngle) * 85 + Math.cos(angle) * 25,
                Math.sin(sideAngle) * 85 + Math.sin(angle) * 25,
                0.38, 2.6, new Color(208, 166, 96), true));
    }

    public void spawnEnemyBullet(double x, double y, double angle, double speed,
                                 int damage, double radius) {
        int scaledDamage = Math.max(1, (int) Math.round(damage * enemyDamageMultiplier));
        bullets.add(new Bullet(x, y, Math.cos(angle) * speed, Math.sin(angle) * speed,
                radius, scaledDamage, false, new Color(255, 105, 120)));
    }

    public void spawnEnemyShotEffect(double x, double y, double angle, int amount) {
        for (int i = 0; i < amount; i++) {
            double a = angle + (random.nextDouble() - 0.5) * 1.8;
            double speed = 40 + random.nextDouble() * 150;
            particles.add(new Particle(x, y, Math.cos(a) * speed, Math.sin(a) * speed,
                    0.16 + random.nextDouble() * 0.25,
                    1.4 + random.nextDouble() * 2.2,
                    new Color(255, 112, 150), false));
        }
    }

    private void updateBullets(double dt) {
        Iterator<Bullet> iterator = bullets.iterator();
        while (iterator.hasNext()) {
            Bullet bullet = iterator.next();
            if (!bullet.isActive()) {
                iterator.remove();
                continue;
            }
            bullet.update(dt);
            if (!bullet.isActive()) {
                iterator.remove();
                continue;
            }

            if (bullet.getX() < GameConfig.ARENA_X || bullet.getX() > GameConfig.ARENA_RIGHT
                    || bullet.getY() < GameConfig.ARENA_Y || bullet.getY() > GameConfig.ARENA_BOTTOM) {
                bullet.deactivate();
                iterator.remove();
                continue;
            }

            if (hitObstacle(bullet)) {
                bullet.deactivate();
                spawnImpactSparks(bullet.getX(), bullet.getY(), bullet.getColor(), 4);
                iterator.remove();
                continue;
            }

            if (bullet.isFromPlayer()) {
                Enemy target = findHitEnemy(bullet);
                if (target != null) {
                    bullet.deactivate();
                    shotsHit++;
                    hitMarker = 0.11;
                    double impactDirection = Math.atan2(
                            bullet.getY() - bullet.getPreviousY(),
                            bullet.getX() - bullet.getPreviousX());
                    boolean killed = target.damage(bullet.getDamage(), impactDirection);
                    spawnImpactSparks(bullet.getX(), bullet.getY(), bullet.getColor(), 6);
                    if (killed) {
                        onEnemyKilled(target);
                    }
                    iterator.remove();
                }
            } else if (player.isAlive() && Collision.segmentCircle(
                    bullet.getPreviousX(), bullet.getPreviousY(), bullet.getX(), bullet.getY(),
                    player.getX(), player.getY(), player.getRadius() + bullet.getRadius())) {
                bullet.deactivate();
                iterator.remove();
                if (!player.isInvulnerable()) {
                    damagePlayer(bullet.getDamage());
                }
            }
        }
    }

    private boolean hitObstacle(Bullet bullet) {
        for (Obstacle obstacle : obstacles) {
            if (Collision.segmentRect(bullet.getPreviousX(), bullet.getPreviousY(),
                    bullet.getX(), bullet.getY(), obstacle.getBounds())) {
                return true;
            }
        }
        return false;
    }

    private Enemy findHitEnemy(Bullet bullet) {
        Enemy best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Enemy enemy : enemies) {
            if (enemy.isDead()) {
                continue;
            }
            if (Collision.segmentCircle(bullet.getPreviousX(), bullet.getPreviousY(),
                    bullet.getX(), bullet.getY(), enemy.getX(), enemy.getY(),
                    enemy.getRadius() + bullet.getRadius())) {
                double distance = distance(bullet.getPreviousX(), bullet.getPreviousY(),
                        enemy.getX(), enemy.getY());
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = enemy;
                }
            }
        }
        return best;
    }

    private void onEnemyKilled(Enemy enemy) {
        score += enemy.getScoreValue();
        kills++;
        spawnDeathBurst(enemy);
        dropLoot(enemy);
        if (player.getLifesteal() > 0) {
            player.heal(player.getLifesteal());
            for (int i = 0; i < 3; i++) {
                particles.add(new Particle(player.getX() + (random.nextDouble() - 0.5) * 24,
                        player.getY() + (random.nextDouble() - 0.5) * 24,
                        (random.nextDouble() - 0.5) * 30,
                        (random.nextDouble() - 0.5) * 30,
                        0.4, 2.4, new Color(102, 226, 142), false));
            }
        }
        if (enemy.isBoss()) {
            if (boss == enemy) {
                boss = null;
            }
            spawnDeathBurst(enemy);
            pickups.add(new Pickup(PickupType.HEALTH, enemy.getX() - 24, enemy.getY()));
            pickups.add(new Pickup(PickupType.AMMO, enemy.getX() + 24, enemy.getY()));
            showBanner(enemy.getDisplayName() + " 已击毁", "清除剩余目标", 2.3, GameConfig.ACCENT);
        }
        hitMarker = 0.14;
    }

    private void dropLoot(Enemy enemy) {
        double roll = random.nextDouble();
        if (roll < 0.11) {
            pickups.add(new Pickup(PickupType.HEALTH, enemy.getX(), enemy.getY()));
        } else if (roll < 0.33) {
            pickups.add(new Pickup(PickupType.AMMO, enemy.getX(), enemy.getY()));
        }
    }

    private void damagePlayer(int amount) {
        if (!player.takeDamage(amount)) {
            return;
        }
        damageFlash = Math.min(1, damageFlash + 0.8);
        for (int i = 0; i < 9; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            double speed = 35 + random.nextDouble() * 130;
            particles.add(new Particle(player.getX(), player.getY(),
                    Math.cos(a) * speed, Math.sin(a) * speed,
                    0.26 + random.nextDouble() * 0.4,
                    1.8 + random.nextDouble() * 3,
                    i % 3 == 0 ? GameConfig.ACCENT : new Color(236, 91, 102), true));
        }
    }

    private void handlePlayerDeath() {
        if (playerDead) {
            return;
        }
        playerDead = true;
        for (int i = 0; i < 34; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            double speed = 30 + random.nextDouble() * 220;
            particles.add(new Particle(player.getX(), player.getY(),
                    Math.cos(a) * speed, Math.sin(a) * speed,
                    0.4 + random.nextDouble() * 0.7,
                    2 + random.nextDouble() * 4,
                    i % 4 == 0 ? GameConfig.ACCENT : GameConfig.TEAL, i % 2 == 0));
        }
    }

    private void updatePickups(double dt) {
        Iterator<Pickup> iterator = pickups.iterator();
        while (iterator.hasNext()) {
            Pickup pickup = iterator.next();
            pickup.update(dt);
            if (pickup.isExpired()) {
                iterator.remove();
                continue;
            }
            if (pickup.canBeCollectedBy(player)) {
                pickup.collect();
                if (pickup.getType() == PickupType.HEALTH) {
                    player.heal(30);
                    showToast("生命值 +30");
                } else {
                    player.addAmmo();
                    showToast("弹药补给");
                }
                for (int i = 0; i < 12; i++) {
                    double a = random.nextDouble() * Math.PI * 2;
                    double speed = 25 + random.nextDouble() * 100;
                    particles.add(new Particle(pickup.getX(), pickup.getY(),
                            Math.cos(a) * speed, Math.sin(a) * speed,
                            0.3 + random.nextDouble() * 0.35,
                            1.5 + random.nextDouble() * 2.2,
                            pickup.getType() == PickupType.HEALTH ? GameConfig.GREEN : GameConfig.ACCENT,
                            false));
                }
                iterator.remove();
            }
        }
    }

    private void updateParticles(double dt) {
        for (Particle particle : particles) {
            particle.update(dt);
        }
        particles.removeIf(particle -> !particle.isAlive());
    }

    private void completeWave() {
        int bonus;
        if (mode == GameMode.ENDLESS) {
            bonus = 250 + endlessWave * 70;
        } else {
            bonus = 200 + levelNumber * 80 + waveInLevel * 40;
            if (waveInLevel >= wavesInLevel) {
                bonus += levelNumber * 250;
            }
        }
        score += bonus;
        phase = WavePhase.CLEARING;
        phaseTimer = 2.0;
        showBanner("区域清空", "+" + bonus + " 分", 1.7, level.getAccent());

        Iterator<Bullet> iterator = bullets.iterator();
        while (iterator.hasNext()) {
            Bullet bullet = iterator.next();
            if (!bullet.isFromPlayer()) {
                iterator.remove();
            }
        }

        PickupType supplyType;
        if (player.getHealth() < player.getMaxHealth() * 0.55 && player.canHeal()) {
            supplyType = PickupType.HEALTH;
        } else if (player.canAcceptAmmo()) {
            supplyType = PickupType.AMMO;
        } else {
            supplyType = PickupType.HEALTH;
        }
        Point2D.Double supplyPoint = findOpenPoint(26);
        pickups.add(new Pickup(supplyType, supplyPoint.x, supplyPoint.y));
    }

    private void beginUpgrade() {
        upgradePending = true;
        phase = WavePhase.REWARD;
        upgradeChoices.clear();

        List<Upgrade> pool = new ArrayList<Upgrade>(Arrays.asList(Upgrade.values()));
        Collections.shuffle(pool, random);
        for (int i = 0; i < 3 && i < pool.size(); i++) {
            upgradeChoices.add(pool.get(i));
        }

        if (mode == GameMode.ENDLESS) {
            upgradeTitle = "波次清空";
            upgradeSubtitle = "无尽封锁 · 第 " + endlessWave + " 波";
        } else {
            upgradeTitle = "区域完成";
            upgradeSubtitle = level.getCode() + " " + level.getName()
                    + " · " + levelNumber + " / " + LevelCatalog.LEVEL_COUNT;
        }
    }

    /**
     * 应用玩家选择的强化，并推进到下一个区域或下一波无尽敌人。
     */
    public void chooseUpgrade(int index) {
        if (!upgradePending || index < 0 || index >= upgradeChoices.size()) {
            return;
        }
        Upgrade selected = upgradeChoices.get(index);
        player.applyUpgrade(selected);
        upgradePending = false;
        upgradeChoices.clear();

        if (mode == GameMode.ENDLESS) {
            beginEndlessWave(endlessWave + 1);
            showToast("获得强化：" + selected.getDisplayName());
            return;
        }

        if (levelNumber >= LevelCatalog.LEVEL_COUNT) {
            victory = true;
            phase = WavePhase.REWARD;
            return;
        }

        loadCampaignLevel(levelNumber + 1, false);
        showToast("获得强化：" + selected.getDisplayName());
    }

    private Point2D.Double findOpenPoint(double radius) {
        for (int attempt = 0; attempt < 50; attempt++) {
            double x = GameConfig.ARENA_X + 70 + random.nextDouble() * (GameConfig.ARENA_WIDTH - 140);
            double y = GameConfig.ARENA_Y + 60 + random.nextDouble() * (GameConfig.ARENA_HEIGHT - 120);
            if (!isBlocked(x, y, radius)
                    && distance(x, y, player.getX(), player.getY()) > 65) {
                return new Point2D.Double(x, y);
            }
        }
        return new Point2D.Double(centerX(), centerY());
    }

    private void spawnDashTrail() {
        particles.add(new Particle(player.getX() + (random.nextDouble() - 0.5) * 18,
                player.getY() + (random.nextDouble() - 0.5) * 18,
                -player.getVx() * 0.07, -player.getVy() * 0.07,
                0.2 + random.nextDouble() * 0.18, 2 + random.nextDouble() * 4,
                new Color(62, 222, 197), true));
    }

    private void spawnImpactSparks(double x, double y, Color color, int amount) {
        for (int i = 0; i < amount; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            double speed = 30 + random.nextDouble() * 160;
            particles.add(new Particle(x, y, Math.cos(a) * speed, Math.sin(a) * speed,
                    0.12 + random.nextDouble() * 0.22,
                    1 + random.nextDouble() * 2.2, color, i % 2 == 0));
        }
    }

    private void spawnDeathBurst(Enemy enemy) {
        int count = enemy.isBoss() ? 56 : (int) (14 + enemy.getRadius());
        Color color = enemy.isBoss() ? new Color(255, 157, 83) : enemy.getUiColor();
        for (int i = 0; i < count; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            double speed = 25 + random.nextDouble() * (enemy.isBoss() ? 260 : 170);
            particles.add(new Particle(enemy.getX(), enemy.getY(),
                    Math.cos(a) * speed, Math.sin(a) * speed,
                    0.28 + random.nextDouble() * (enemy.isBoss() ? 0.8 : 0.45),
                    1.5 + random.nextDouble() * (enemy.isBoss() ? 4 : 2.5),
                    i % 4 == 0 ? Color.WHITE : color, i % 2 == 0));
        }
    }

    public boolean hasLineOfSight(double x1, double y1, double x2, double y2) {
        for (Obstacle obstacle : obstacles) {
            if (Collision.segmentRect(x1, y1, x2, y2, obstacle.getBounds())) {
                return false;
            }
        }
        return true;
    }

    public boolean isBlocked(double x, double y, double radius) {
        if (x - radius < GameConfig.ARENA_X || x + radius > GameConfig.ARENA_RIGHT
                || y - radius < GameConfig.ARENA_Y || y + radius > GameConfig.ARENA_BOTTOM) {
            return true;
        }
        for (Obstacle obstacle : obstacles) {
            if (Collision.circleRect(x, y, radius, obstacle.getBounds())) {
                return true;
            }
        }
        return false;
    }

    private double centerX() {
        return GameConfig.ARENA_X + GameConfig.ARENA_WIDTH / 2;
    }

    private double centerY() {
        return GameConfig.ARENA_Y + GameConfig.ARENA_HEIGHT / 2;
    }

    private double distance(double x1, double y1, double x2, double y2) {
        return Math.hypot(x1 - x2, y1 - y2);
    }

    private void showBanner(String title, String subtitle, double duration, Color color) {
        bannerTitle = title;
        bannerSubtitle = subtitle;
        bannerDuration = duration;
        bannerTimer = duration;
        bannerColor = color;
    }

    private void showToast(String text) {
        toastText = text;
        toastTimer = 1.4;
    }

    public GameMode getMode() {
        return mode;
    }

    public boolean isEndless() {
        return mode == GameMode.ENDLESS;
    }

    public LevelDefinition getLevel() {
        return level;
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public String getLevelCode() {
        return level.getCode();
    }

    public String getLevelName() {
        return level.getName();
    }

    public Color getLevelAccent() {
        return level.getAccent();
    }

    public int getWaveInLevel() {
        return waveInLevel;
    }

    public int getWavesInLevel() {
        return wavesInLevel;
    }

    public int getEndlessWave() {
        return endlessWave;
    }

    public Player getPlayer() {
        return player;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public List<Bullet> getBullets() {
        return bullets;
    }

    public List<Pickup> getPickups() {
        return pickups;
    }

    public List<Particle> getParticles() {
        return particles;
    }

    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    public Enemy getBoss() {
        return boss;
    }

    public WavePhase getPhase() {
        return phase;
    }

    public double getPhaseTimer() {
        return phaseTimer;
    }

    public int getScore() {
        return score;
    }

    public int getKills() {
        return kills;
    }

    public int getShotsFired() {
        return shotsFired;
    }

    public int getShotsHit() {
        return shotsHit;
    }

    public double getAccuracy() {
        return shotsFired == 0 ? 0 : Math.min(100, shotsHit * 100.0 / shotsFired);
    }

    public double getElapsedTime() {
        return elapsedTime;
    }

    public boolean isPlayerDead() {
        return playerDead;
    }

    public boolean isVictory() {
        return victory;
    }

    public boolean isUpgradePending() {
        return upgradePending;
    }

    public List<Upgrade> getUpgradeChoices() {
        return Collections.unmodifiableList(upgradeChoices);
    }

    public String getUpgradeTitle() {
        return upgradeTitle;
    }

    public String getUpgradeSubtitle() {
        return upgradeSubtitle;
    }

    public int getRemainingEnemies() {
        int count = 0;
        for (Enemy enemy : enemies) {
            if (!enemy.isDead()) {
                count++;
            }
        }
        return count;
    }

    public double getDamageFlash() {
        return damageFlash;
    }

    public double getHitMarker() {
        return hitMarker;
    }

    public String getBannerTitle() {
        return bannerTitle;
    }

    public String getBannerSubtitle() {
        return bannerSubtitle;
    }

    public Color getBannerColor() {
        return bannerColor;
    }

    public double getBannerTimer() {
        return bannerTimer;
    }

    public double getBannerDuration() {
        return bannerDuration;
    }

    public String getToastText() {
        return toastText;
    }

    public double getToastTimer() {
        return toastTimer;
    }
}
