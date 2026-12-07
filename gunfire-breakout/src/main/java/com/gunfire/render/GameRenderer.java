package com.gunfire.render;

import com.gunfire.GameConfig;
import com.gunfire.GameMode;
import com.gunfire.InputState;
import com.gunfire.LevelCatalog;
import com.gunfire.SaveData;
import com.gunfire.Upgrade;
import com.gunfire.World;
import com.gunfire.entity.Bullet;
import com.gunfire.entity.Enemy;
import com.gunfire.entity.Obstacle;
import com.gunfire.entity.Particle;
import com.gunfire.entity.Pickup;
import com.gunfire.entity.Player;
import com.gunfire.entity.Weapon;
import com.gunfire.entity.WeaponType;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * 绘制游戏场景、HUD、菜单、帮助、暂停和结算界面。
 */
public final class GameRenderer {

    private static final Rectangle2D.Double ARENA = new Rectangle2D.Double(
            GameConfig.ARENA_X, GameConfig.ARENA_Y, GameConfig.ARENA_WIDTH, GameConfig.ARENA_HEIGHT);
    private static final NumberFormat NUMBER = NumberFormat.getIntegerInstance(Locale.CHINA);
    private static final Rectangle2D.Double CAMPAIGN_CARD =
            new Rectangle2D.Double(212, 371, 288, 112);
    private static final Rectangle2D.Double ENDLESS_CARD =
            new Rectangle2D.Double(524, 371, 288, 112);
    private static final Rectangle2D.Double[] UPGRADE_CARDS = {
            new Rectangle2D.Double(62, 212, 280, 306),
            new Rectangle2D.Double(372, 212, 280, 306),
            new Rectangle2D.Double(682, 212, 280, 306)
    };

    public void renderMenu(Graphics2D g, double time, SaveData saveData, boolean showHelp) {
        prepare(g);
        drawBackground(g, time);
        drawMenuTarget(g, time);
        drawMenuContent(g, time, saveData);
        if (showHelp) {
            drawHelpOverlay(g);
        }
    }

    /**
     * 主菜单的两张模式卡片。返回 null 表示点击位置不在卡片上。
     */
    public GameMode getMenuModeAt(int mouseX, int mouseY) {
        if (CAMPAIGN_CARD.contains(mouseX, mouseY)) {
            return GameMode.CAMPAIGN;
        }
        if (ENDLESS_CARD.contains(mouseX, mouseY)) {
            return GameMode.ENDLESS;
        }
        return null;
    }

    /**
     * 强化卡片的点击检测，返回 0 到 2，未点中返回 -1。
     */
    public int getUpgradeChoiceAt(int mouseX, int mouseY) {
        for (int i = 0; i < UPGRADE_CARDS.length; i++) {
            if (UPGRADE_CARDS[i].contains(mouseX, mouseY)) {
                return i;
            }
        }
        return -1;
    }

    public void renderGame(Graphics2D g, World world, InputState input, boolean drawAimUi) {
        prepare(g);
        drawBackground(g, world.getElapsedTime());
        drawArenaFloor(g, world);
        drawObstacles(g, world.getObstacles(), world.getLevelAccent());

        if (drawAimUi) {
            drawAimLine(g, world, input);
        }

        for (Pickup pickup : world.getPickups()) {
            pickup.render(g);
        }
        for (Enemy enemy : world.getEnemies()) {
            if (!enemy.isDead()) {
                enemy.render(g);
            }
        }
        world.getPlayer().render(g);
        for (Bullet bullet : world.getBullets()) {
            if (bullet.isActive()) {
                bullet.render(g);
            }
        }
        for (Particle particle : world.getParticles()) {
            particle.render(g);
        }

        drawArenaLighting(g, world);
        drawTopHud(g, world);
        drawBottomHud(g, world);
        drawBossBar(g, world);
        drawBanner(g, world);
        drawToast(g, world);

        if (drawAimUi) {
            drawCrosshair(g, world, input);
        }
    }

    public void renderPause(Graphics2D g, World world) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(new Color(3, 6, 9, 176));
        g2.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double x = 292;
        double y = 216;
        double w = 440;
        double h = 248;
        g2.setColor(new Color(11, 18, 25, 245));
        g2.fill(new RoundRectangle2D.Double(x, y, w, h, 16, 16));
        g2.setColor(new Color(255, 171, 64, 190));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(new RoundRectangle2D.Double(x, y, w, h, 16, 16));
        g2.setColor(GameConfig.ACCENT);
        g2.fill(new RoundRectangle2D.Double(x + 30, y, 58, 3, 3, 3));

        drawCentered(g2, "已暂停", GameConfig.font(Font.BOLD, 34), GameConfig.TEXT, x + w / 2, y + 78);
        drawTrackedCentered(g2, "PAUSED", GameConfig.mono(11), GameConfig.MUTED, x + w / 2, y + 100, 3);

        g2.setColor(new Color(87, 110, 124, 130));
        g2.draw(new Line2D.Double(x + 40, y + 130, x + w - 40, y + 130));

        drawKeycap(g2, "ESC", x + 55, y + 154, 46, 26, true);
        drawText(g2, "继续游戏", GameConfig.font(Font.PLAIN, 14), GameConfig.TEXT, x + 112, y + 172);
        drawKeycap(g2, "Q", x + 236, y + 154, 28, 26, false);
        drawText(g2, "返回主菜单", GameConfig.font(Font.PLAIN, 14), GameConfig.MUTED, x + 274, y + 172);

        drawCentered(g2, "按 ESC / P 继续，或按 Q 放弃本次行动",
                GameConfig.font(Font.PLAIN, 11), new Color(126, 145, 160, 190), x + w / 2, y + 210);
        g2.dispose();
    }

    public void renderEnd(Graphics2D g, World world, boolean victory, boolean newRecord,
                          SaveData saveData) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(3, 6, 9, 207));
        g2.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);

        boolean endless = world.getMode() == GameMode.ENDLESS;
        Color accent = victory ? GameConfig.TEAL : endless ? new Color(255, 157, 102) : GameConfig.RED;
        double x = 192;
        double y = 88;
        double w = 640;
        double h = 506;

        g2.setPaint(new RadialGradientPaint(new Point2D.Double(x + w / 2, y + 4),
                360f, new float[]{0f, 1f},
                new Color[]{new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30),
                        new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0)}));
        g2.fill(new Ellipse2D.Double(x - 40, y - 200, w + 80, 380));

        g2.setColor(new Color(11, 18, 25, 247));
        g2.fill(new RoundRectangle2D.Double(x, y, w, h, 18, 18));
        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 180));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(new RoundRectangle2D.Double(x, y, w, h, 18, 18));

        g2.setColor(accent);
        g2.fill(new RoundRectangle2D.Double(x + 32, y, 70, 3, 3, 3));

        String kicker = endless ? "ENDLESS RUN ENDED"
                : victory ? "FINAL SECTOR SECURED" : "MISSION FAILED";
        String title = endless ? "无尽终止" : victory ? "封锁解除" : "行动失败";
        String subtitle;
        if (endless) {
            subtitle = "你坚持到了第 " + world.getEndlessWave() + " 波，下一轮可以走得更远。";
        } else if (victory) {
            subtitle = "六个封锁区域全部清除，终焉核心已经停机。";
        } else {
            subtitle = "在 " + world.getLevelCode() + " " + world.getLevelName()
                    + " 的第 " + world.getWaveInLevel() + " 波倒下。";
        }
        drawTrackedCentered(g2, kicker, GameConfig.mono(10), accent, x + w / 2, y + 45, 3);
        drawCentered(g2, title, GameConfig.font(Font.BOLD, 43), GameConfig.TEXT,
                x + w / 2, y + 104);
        drawCentered(g2, subtitle, GameConfig.font(Font.PLAIN, 12), GameConfig.MUTED,
                x + w / 2, y + 132);

        g2.setColor(new Color(86, 107, 120, 100));
        g2.draw(new Line2D.Double(x + 54, y + 158, x + w - 54, y + 158));

        drawCentered(g2, "本次得分", GameConfig.font(Font.PLAIN, 11), GameConfig.MUTED,
                x + w / 2, y + 188);
        drawCentered(g2, formatNumber(world.getScore()), GameConfig.mono(47), accent,
                x + w / 2, y + 242);

        if (newRecord) {
            drawRecordPill(g2, x + w / 2, y + 260, accent);
        }

        double cellY1 = y + 310;
        double cellY2 = y + 374;
        if (endless) {
            drawStatCell(g2, x + w * 0.24, cellY1, "到达波次",
                    "第 " + world.getEndlessWave() + " 波");
        } else {
            drawStatCell(g2, x + w * 0.24, cellY1, "到达区域",
                    world.getLevelNumber() + " / " + LevelCatalog.LEVEL_COUNT);
        }
        drawStatCell(g2, x + w * 0.5, cellY1, "击杀目标", String.valueOf(world.getKills()));
        drawStatCell(g2, x + w * 0.76, cellY1, "射击命中率",
                String.format(Locale.CHINA, "%.0f%%", world.getAccuracy()));
        drawStatCell(g2, x + w * 0.24, cellY2, "存活时间", formatTime(world.getElapsedTime()));
        int best = endless ? saveData.getEndlessBestScore() : saveData.getCampaignBestScore();
        drawStatCell(g2, x + w * 0.5, cellY2, "最高得分", formatNumber(best));
        drawStatCell(g2, x + w * 0.76, cellY2, "剩余生命",
                world.getPlayer().getHealth() + " / " + world.getPlayer().getMaxHealth());

        g2.setColor(new Color(86, 107, 120, 100));
        g2.draw(new Line2D.Double(x + 54, y + 426, x + w - 54, y + 426));

        drawKeycap(g2, "R", x + 184, y + 448, 28, 26, true);
        drawText(g2, "重新开始", GameConfig.font(Font.PLAIN, 13), GameConfig.TEXT, x + 220, y + 466);
        drawKeycap(g2, "ESC", x + 340, y + 448, 44, 26, false);
        drawText(g2, "返回主菜单", GameConfig.font(Font.PLAIN, 13), GameConfig.MUTED, x + 392, y + 466);
        g2.dispose();

    }

    public void renderUpgrade(Graphics2D g, World world, InputState input) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(new Color(3, 7, 10, 218));
        g2.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);

        Color accent = world.getLevelAccent();
        drawTrackedCentered(g2, world.isEndless() ? "ENDLESS RUN / WAVE CLEARED" : "CAMPAIGN / SECTOR CLEARED",
                GameConfig.mono(10), accent, GameConfig.WIDTH / 2.0, 91, 3);
        drawCentered(g2, "选择一项强化", GameConfig.font(Font.BOLD, 37), GameConfig.TEXT,
                GameConfig.WIDTH / 2.0, 145);
        drawCentered(g2, world.getUpgradeTitle() + " · " + world.getUpgradeSubtitle(),
                GameConfig.font(Font.PLAIN, 12), GameConfig.MUTED, GameConfig.WIDTH / 2.0, 173);

        List<Upgrade> choices = world.getUpgradeChoices();
        int hovered = getUpgradeChoiceAt(input.getMouseX(), input.getMouseY());
        for (int i = 0; i < choices.size() && i < UPGRADE_CARDS.length; i++) {
            drawUpgradeCard(g2, choices.get(i), i, UPGRADE_CARDS[i], hovered == i, world);
        }

        Player player = world.getPlayer();
        String stats = String.format(Locale.CHINA,
                "伤害 x%.2f   ·   生命 %d / %d   ·   射速 x%.2f   ·   换弹 x%.2f   ·   移速 x%.2f   ·   减伤 %.0f%%",
                player.getDamageMultiplier(), player.getHealth(), player.getMaxHealth(),
                player.getFireRateMultiplier(), player.getReloadSpeedMultiplier(),
                player.getMoveSpeedMultiplier(), player.getDamageReduction() * 100);
        drawCentered(g2, stats, GameConfig.font(Font.PLAIN, 10),
                new Color(150, 171, 185), GameConfig.WIDTH / 2.0, 551);

        drawKeycap(g2, "1", 382, 568, 22, 20, true);
        drawKeycap(g2, "2", 412, 568, 22, 20, true);
        drawKeycap(g2, "3", 442, 568, 22, 20, true);
        drawText(g2, "或直接点击卡片选择，强化效果会保留至本局结束",
                GameConfig.font(Font.PLAIN, 11), new Color(126, 145, 160),
                477, 583);
        g2.dispose();
    }

    private void drawUpgradeCard(Graphics2D g, Upgrade upgrade, int index, Rectangle2D bounds,
                                 boolean hovered, World world) {
        double x = bounds.getX();
        double y = bounds.getY();
        double w = bounds.getWidth();
        double h = bounds.getHeight();
        Color color = upgrade.getColor();

        g.setColor(hovered ? new Color(28, 41, 51, 252) : new Color(13, 22, 29, 246));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 12, 12));
        g.setStroke(new BasicStroke(hovered ? 2f : 1.2f));
        g.setColor(hovered ? new Color(color.getRed(), color.getGreen(), color.getBlue(), 235)
                : new Color(67, 93, 107, 180));
        g.draw(new RoundRectangle2D.Double(x + 1, y + 1, w - 2, h - 2, 12, 12));
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), hovered ? 180 : 95));
        g.fill(new RoundRectangle2D.Double(x + 16, y + 12, 36, 2, 2, 2));

        drawKeycap(g, String.valueOf(index + 1), x + 14, y + 12, 23, 23, hovered);
        drawText(g, upgrade.getCategory(), GameConfig.font(Font.PLAIN, 10),
                new Color(151, 171, 183), x + 47, y + 28);
        int count = world.getPlayer().getUpgradeCount(upgrade);
        String countText = count == 0 ? "NEW" : "已获得 " + count + " 次";
        drawRight(g, countText, GameConfig.font(Font.PLAIN, 10),
                count == 0 ? color : new Color(132, 152, 164), x + w - 14, y + 28);

        double centerX = x + w / 2.0;
        double orbY = y + 96;
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 22));
        g.fill(new Ellipse2D.Double(centerX - 47, orbY - 47, 94, 94));
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 38));
        g.fill(new Ellipse2D.Double(centerX - 36, orbY - 36, 72, 72));
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 170));
        g.setStroke(new BasicStroke(1.3f));
        g.draw(new Ellipse2D.Double(centerX - 34, orbY - 34, 68, 68));
        drawCentered(g, upgrade.getTag(), GameConfig.mono(22), color, centerX, orbY + 8);

        drawCentered(g, upgrade.getDisplayName(), GameConfig.font(Font.BOLD, 20),
                GameConfig.TEXT, centerX, y + 167);
        drawWrappedCentered(g, upgrade.getDescription(), GameConfig.font(Font.PLAIN, 12),
                new Color(173, 191, 203), centerX, y + 195, w - 46, 19);

        g.setColor(new Color(67, 93, 107, 110));
        g.draw(new Line2D.Double(x + 22, y + h - 48, x + w - 22, y + h - 48));
        drawText(g, hovered ? "点击装备" : "按 " + (index + 1) + " 选择",
                GameConfig.font(Font.PLAIN, 10),
                hovered ? color : new Color(125, 145, 159), x + 24, y + h - 24);
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), hovered ? 200 : 80));
        g.fill(new RoundRectangle2D.Double(x + w - 43, y + h - 31, 22, 2, 2, 2));
    }

    private void drawWrappedCentered(Graphics2D g, String text, Font font, Color color,
                                     double centerX, double baselineY, double maxWidth,
                                     double lineHeight) {
        g.setFont(font);
        g.setColor(color);
        FontMetrics metrics = g.getFontMetrics();
        StringBuilder line = new StringBuilder();
        double y = baselineY;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (metrics.stringWidth(line.toString() + c) > maxWidth && line.length() > 0) {
                drawCentered(g, line.toString(), font, color, centerX, y);
                line.setLength(0);
                y += lineHeight;
            }
            line.append(c);
        }
        if (line.length() > 0) {
            drawCentered(g, line.toString(), font, color, centerX, y);
        }
    }

    private void prepare(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    private void drawBackground(Graphics2D g, double time) {
        g.setPaint(new GradientPaint(0, 0, new Color(8, 13, 19), 0, GameConfig.HEIGHT,
                new Color(12, 20, 27)));
        g.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);

        g.setPaint(new RadialGradientPaint(new Point2D.Double(820, 70), 410f,
                new float[]{0f, 1f}, new Color[]{new Color(255, 151, 54, 27), new Color(255, 151, 54, 0)}));
        g.fill(new Ellipse2D.Double(410, -280, 820, 700));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(120, 660), 360f,
                new float[]{0f, 1f}, new Color[]{new Color(55, 218, 193, 16), new Color(55, 218, 193, 0)}));
        g.fill(new Ellipse2D.Double(-240, 300, 720, 700));

        g.setColor(new Color(111, 146, 165, 12));
        g.setStroke(new BasicStroke(1f));
        for (int x = -GameConfig.HEIGHT; x < GameConfig.WIDTH; x += 74) {
            g.drawLine(x, 0, x + GameConfig.HEIGHT, GameConfig.HEIGHT);
        }
        for (int x = 0; x < GameConfig.WIDTH; x += 128) {
            g.drawLine(x, 0, x, GameConfig.HEIGHT);
        }
        for (int y = 0; y < GameConfig.HEIGHT; y += 128) {
            g.drawLine(0, y, GameConfig.WIDTH, y);
        }

        g.setColor(new Color(255, 171, 64, 15));
        for (int i = 0; i < 14; i++) {
            double x = (i * 149 + time * (3 + i % 4)) % (GameConfig.WIDTH + 120) - 60;
            double y = 70 + (i * 193) % 540;
            double alpha = 0.35 + 0.35 * Math.sin(time * 0.8 + i);
            g.setColor(new Color(255, 171, 64, (int) (15 + 17 * alpha)));
            g.fill(new Ellipse2D.Double(x, y, 1.6, 1.6));
        }
        g.setColor(new Color(108, 208, 195, 18));
        for (int i = 0; i < 8; i++) {
            double x = (i * 271 + time * (2 + i % 3)) % (GameConfig.WIDTH + 100) - 50;
            double y = 100 + (i * 89) % 500;
            g.fill(new Ellipse2D.Double(x, y, 2, 2));
        }
    }

    private void drawMenuTarget(Graphics2D g, double time) {
        double cx = GameConfig.WIDTH / 2.0;
        double cy = 268;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(255, 171, 64, 24));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(new Ellipse2D.Double(cx - 195, cy - 195, 390, 390));
        g2.draw(new Ellipse2D.Double(cx - 152, cy - 152, 304, 304));
        g2.setColor(new Color(99, 201, 192, 18));
        g2.draw(new Ellipse2D.Double(cx - 236, cy - 236, 472, 472));

        g2.setColor(new Color(255, 171, 64, 20));
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + time * 0.03;
            double inner = 238;
            double outer = 250;
            g2.draw(new Line2D.Double(cx + Math.cos(a) * inner, cy + Math.sin(a) * inner,
                    cx + Math.cos(a) * outer, cy + Math.sin(a) * outer));
        }
        g2.setColor(new Color(255, 171, 64, 16));
        g2.draw(new Line2D.Double(cx - 320, cy, cx - 205, cy));
        g2.draw(new Line2D.Double(cx + 205, cy, cx + 320, cy));
        g2.draw(new Line2D.Double(cx, cy - 320, cx, cy - 205));
        g2.draw(new Line2D.Double(cx, cy + 205, cx, cy + 320));
        g2.setColor(new Color(67, 219, 193, 25));
        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                1f, new float[]{2f, 12f}, 0f));
        g2.draw(new Arc2D.Double(cx - 174, cy - 174, 348, 348, time * 8, 230, Arc2D.OPEN));
        g2.dispose();
    }

    private void drawMenuContent(Graphics2D g, double time, SaveData saveData) {
        double cx = GameConfig.WIDTH / 2.0;

        g.setFont(GameConfig.mono(10));
        g.setColor(new Color(255, 171, 64, 185));
        drawTrackedCentered(g, "TACTICAL ARENA  /  JAVA 2D", GameConfig.mono(10),
                new Color(255, 171, 64, 190), cx, 82, 3);

        g.setColor(new Color(68, 214, 194, 190));
        g.fill(new RoundRectangle2D.Double(cx - 22, 108, 44, 3, 3, 3));

        Font titleFont = GameConfig.font(Font.BOLD, 65);
        g.setFont(titleFont);
        FontMetrics metrics = g.getFontMetrics();
        String title = "枪火突围";
        int titleWidth = metrics.stringWidth(title);
        g.setColor(new Color(0, 0, 0, 180));
        g.drawString(title, (float) (cx - titleWidth / 2.0 + 2), 253);
        g.setColor(GameConfig.TEXT);
        g.drawString(title, (float) (cx - titleWidth / 2.0), 250);

        drawTrackedCentered(g, "GUNFIRE BREAKOUT", GameConfig.mono(13),
                new Color(255, 171, 64, 235), cx, 281, 6);

        drawCentered(g, "在封锁区里，活到最后一波。", GameConfig.font(Font.PLAIN, 15),
                new Color(171, 188, 200), cx, 326);

        drawTrackedCentered(g, "SELECT OPERATION MODE", GameConfig.mono(9),
                new Color(146, 166, 179, 190), cx, 351, 3);

        drawModeCard(g, CAMPAIGN_CARD, GameMode.CAMPAIGN, saveData, time, true);
        drawModeCard(g, ENDLESS_CARD, GameMode.ENDLESS, saveData, time, false);

        drawKeycap(g, "H", 410, 500, 25, 22, false);
        drawText(g, "操作说明", GameConfig.font(Font.PLAIN, 12), GameConfig.MUTED, 443, 516);
        g.setColor(new Color(64, 84, 98, 150));
        g.fill(new RoundRectangle2D.Double(513, 505, 1, 13, 1, 1));
        drawText(g, "完成区域或无尽波次后，可从三项强化中选择一项",
                GameConfig.font(Font.PLAIN, 11), GameConfig.MUTED, 532, 516);

        g.setColor(new Color(69, 92, 107, 100));
        g.fill(new RoundRectangle2D.Double(cx - 290, 556, 580, 1, 1, 1));
        drawCentered(g, "WASD  移动       鼠标  瞄准 / 射击       SPACE  冲刺       R  换弹       1 - 3  换枪",
                GameConfig.font(Font.PLAIN, 11), new Color(145, 163, 175, 220), cx, 587);

        g.setFont(GameConfig.mono(9));
        g.setColor(new Color(103, 121, 135, 150));
        g.drawString("JAVA PROGRAMMING / FINAL PROJECT", 36, 654);
        String version = "2026-2  ·  v2.0";
        g.drawString(version, GameConfig.WIDTH - 36 - g.getFontMetrics().stringWidth(version), 654);

        drawCornerBrackets(g, 18, 18, GameConfig.WIDTH - 36, GameConfig.HEIGHT - 36,
                new Color(255, 171, 64, 70));

        g.setColor(new Color(80, 104, 119, 110));
        g.setFont(GameConfig.mono(9));
        g.drawString("CAMPAIGN 01-06 / ENDLESS", 36, 36);
        String status = "SYSTEM READY";
        g.drawString(status, GameConfig.WIDTH - 36 - g.getFontMetrics().stringWidth(status), 36);
    }

    private void drawModeCard(Graphics2D g, Rectangle2D card, GameMode mode,
                              SaveData saveData, double time, boolean primary) {
        double x = card.getX();
        double y = card.getY();
        double w = card.getWidth();
        double h = card.getHeight();
        Color accent = mode == GameMode.CAMPAIGN ? GameConfig.ACCENT : GameConfig.TEAL;
        int pulse = (int) (12 + 8 * Math.sin(time * 1.8 + (primary ? 0 : 1.7)));

        g.setColor(new Color(10, 17, 23, 226));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 11, 11));
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 125 + pulse));
        g.setStroke(new BasicStroke(1.3f));
        g.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 1, h - 1, 11, 11));
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 155));
        g.fill(new RoundRectangle2D.Double(x + 18, y, 72, 2, 2, 2));

        drawKeycap(g, mode == GameMode.CAMPAIGN ? "1" : "2",
                x + 18, y + 16, 24, 22, true);
        drawText(g, mode.getEnglishName(), GameConfig.mono(9), accent, x + 52, y + 31);
        drawText(g, mode.getDisplayName(), GameConfig.font(Font.BOLD, 22),
                GameConfig.TEXT, x + 18, y + 64);
        drawText(g, mode.getDescription(), GameConfig.font(Font.PLAIN, 11),
                new Color(164, 183, 195), x + 18, y + 83);

        String record;
        if (mode == GameMode.CAMPAIGN) {
            record = saveData.getCampaignBestLevel() > 0
                    ? "最高 " + formatNumber(saveData.getCampaignBestScore())
                    + "  ·  区域 " + saveData.getCampaignBestLevel() + " / 6"
                    : "尚无通关记录";
        } else {
            record = saveData.getEndlessBestWave() > 0
                    ? "最高 " + formatNumber(saveData.getEndlessBestScore())
                    + "  ·  第 " + saveData.getEndlessBestWave() + " 波"
                    : "尚无挑战记录";
        }
        drawText(g, record, GameConfig.font(Font.PLAIN, 9),
                new Color(117, 140, 153), x + 18, y + 102);

        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 155));
        g.setFont(GameConfig.mono(18));
        g.drawString(">", (float) (x + w - 27), (float) (y + 64));
    }

    private void drawHelpOverlay(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(new Color(3, 6, 9, 195));
        g2.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double x = 132;
        double y = 104;
        double w = 760;
        double h = 474;
        g2.setColor(new Color(12, 19, 26, 250));
        g2.fill(new RoundRectangle2D.Double(x, y, w, h, 16, 16));
        g2.setColor(new Color(255, 171, 64, 170));
        g2.setStroke(new BasicStroke(1.3f));
        g2.draw(new RoundRectangle2D.Double(x, y, w, h, 16, 16));
        g2.setColor(GameConfig.ACCENT);
        g2.fill(new RoundRectangle2D.Double(x + 28, y, 65, 3, 3, 3));

        drawText(g2, "操作说明", GameConfig.font(Font.BOLD, 30), GameConfig.TEXT, x + 36, y + 58);
        drawText(g2, "SURVIVAL MANUAL", GameConfig.mono(10), GameConfig.ACCENT, x + 230, y + 52);
        g2.setColor(new Color(80, 104, 119, 120));
        g2.draw(new Line2D.Double(x + 36, y + 80, x + w - 36, y + 80));

        drawText(g2, "控制", GameConfig.font(Font.BOLD, 14), GameConfig.ACCENT, x + 48, y + 114);
        drawHelpRow(g2, "W A S D", "移动", x + 48, y + 140);
        drawHelpRow(g2, "鼠标", "瞄准方向", x + 48, y + 172);
        drawHelpRow(g2, "左键", "射击 / 连续射击", x + 48, y + 204);
        drawHelpRow(g2, "SPACE", "冲刺（短暂无敌）", x + 48, y + 236);
        drawHelpRow(g2, "R", "重新装填", x + 48, y + 268);
        drawHelpRow(g2, "1 / 2 / 3", "切换手枪 / 霰弹枪 / 步枪", x + 48, y + 300);
        drawHelpRow(g2, "滚轮", "循环切换武器", x + 48, y + 332);
        drawHelpRow(g2, "ESC / P", "暂停游戏", x + 48, y + 364);

        g2.setColor(new Color(80, 104, 119, 100));
        g2.draw(new Line2D.Double(x + 384, y + 104, x + 384, y + 390));
        drawText(g2, "行动要点", GameConfig.font(Font.BOLD, 14), GameConfig.ACCENT,
                x + 416, y + 114);
        drawBulletPoint(g2, x + 416, y + 142, "菜单按 1 进入战役，按 2 进入无尽模式。");
        drawBulletPoint(g2, x + 416, y + 170, "战役共有 6 个区域，每个区域 2 波敌人。");
        drawBulletPoint(g2, x + 416, y + 198, "每完成区域或无尽波次，可从三项强化中选择一项。");
        drawBulletPoint(g2, x + 416, y + 226, "强化效果叠加并保留到本局结束。");
        drawBulletPoint(g2, x + 416, y + 254, "盾卫的正面护盾会周期性过载，狙击兵开火前有红线。");
        drawBulletPoint(g2, x + 416, y + 282, "掩体可以挡住子弹，也可以阻断敌人的射线。");
        drawBulletPoint(g2, x + 416, y + 310, "冲刺期间不会受到伤害，但不能射击。");
        drawBulletPoint(g2, x + 416, y + 338, "最高分和最高波次会自动保存到用户目录。");

        g2.setColor(new Color(80, 104, 119, 100));
        g2.draw(new Line2D.Double(x + 36, y + 412, x + w - 36, y + 412));
        drawKeycap(g2, "ESC", x + 280, y + 430, 44, 24, true);
        drawText(g2, "返回主菜单", GameConfig.font(Font.PLAIN, 12), GameConfig.MUTED,
                x + 334, y + 447);
        drawKeycap(g2, "H", x + 432, y + 430, 24, 24, false);
        drawText(g2, "关闭说明", GameConfig.font(Font.PLAIN, 12), GameConfig.MUTED,
                x + 464, y + 447);
        g2.dispose();
    }

    private void drawHelpRow(Graphics2D g, String key, String description, double x, double y) {
        drawKeycap(g, key, x, y - 17, Math.max(45, key.length() * 10 + 14), 22, false);
        drawText(g, description, GameConfig.font(Font.PLAIN, 12), GameConfig.TEXT,
                x + Math.max(62, key.length() * 10 + 30), y);
    }

    private void drawBulletPoint(Graphics2D g, double x, double y, String text) {
        g.setColor(GameConfig.TEAL);
        g.fill(new Ellipse2D.Double(x, y - 5, 4, 4));
        drawText(g, text, GameConfig.font(Font.PLAIN, 11), new Color(177, 194, 205), x + 12, y);
    }

    private void drawArenaFloor(Graphics2D g, World world) {
        Color accent = world.getLevelAccent();
        g.setColor(new Color(0, 0, 0, 105));
        g.fill(new RoundRectangle2D.Double(ARENA.x - 5, ARENA.y - 4,
                ARENA.width + 10, ARENA.height + 12, 10, 10));

        Graphics2D g2 = (Graphics2D) g.create();
        g2.clip(ARENA);
        g2.setPaint(new GradientPaint(0, (float) ARENA.y, new Color(21, 34, 43),
                0, (float) (ARENA.y + ARENA.height), new Color(10, 19, 25)));
        g2.fill(ARENA);
        g2.setPaint(new RadialGradientPaint(new Point2D.Double(ARENA.getCenterX(), ARENA.getCenterY()),
                380f, new float[]{0f, 1f},
                new Color[]{new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 16),
                        new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0)}));
        g2.fill(new Ellipse2D.Double(ARENA.getCenterX() - 380, ARENA.getCenterY() - 380, 760, 760));

        g2.setColor(new Color(255, 255, 255, 5));
        g2.setFont(GameConfig.mono(190));
        String sectorNumber = world.isEndless()
                ? String.format(Locale.CHINA, "%02d", world.getEndlessWave())
                : String.format(Locale.CHINA, "%02d", world.getLevelNumber());
        FontMetrics sectorMetrics = g2.getFontMetrics();
        g2.drawString(sectorNumber,
                (float) (ARENA.getCenterX() - sectorMetrics.stringWidth(sectorNumber) / 2.0),
                (float) (ARENA.getCenterY() + 68));

        g2.setColor(new Color(0, 0, 0, 35));
        g2.setStroke(new BasicStroke(4f));
        for (int x = (int) ARENA.x + 160; x < ARENA.x + ARENA.width; x += 160) {
            g2.drawLine(x, (int) ARENA.y, x, (int) (ARENA.y + ARENA.height));
        }
        for (int y = (int) ARENA.y + 160; y < ARENA.y + ARENA.height; y += 160) {
            g2.drawLine((int) ARENA.x, y, (int) (ARENA.x + ARENA.width), y);
        }

        g2.setStroke(new BasicStroke(1f));
        for (int x = (int) ARENA.x; x < ARENA.x + ARENA.width; x += 40) {
            g2.setColor(new Color(103, 142, 158, 23));
            g2.drawLine(x, (int) ARENA.y, x, (int) (ARENA.y + ARENA.height));
        }
        for (int y = (int) ARENA.y; y < ARENA.y + ARENA.height; y += 40) {
            g2.setColor(new Color(103, 142, 158, 23));
            g2.drawLine((int) ARENA.x, y, (int) (ARENA.x + ARENA.width), y);
        }
        for (int x = (int) ARENA.x; x < ARENA.x + ARENA.width; x += 160) {
            g2.setColor(new Color(118, 159, 174, 42));
            g2.drawLine(x, (int) ARENA.y, x, (int) (ARENA.y + ARENA.height));
        }
        for (int y = (int) ARENA.y; y < ARENA.y + ARENA.height; y += 160) {
            g2.setColor(new Color(118, 159, 174, 42));
            g2.drawLine((int) ARENA.x, y, (int) (ARENA.x + ARENA.width), y);
        }

        double cx = ARENA.getCenterX();
        double cy = ARENA.getCenterY();
        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 42));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(new Ellipse2D.Double(cx - 92, cy - 92, 184, 184));
        g2.draw(new Ellipse2D.Double(cx - 36, cy - 36, 72, 72));
        g2.draw(new Line2D.Double(cx - 128, cy, cx + 128, cy));
        g2.draw(new Line2D.Double(cx, cy - 128, cx, cy + 128));
        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 50));
        g2.setStroke(new BasicStroke(1f));
        for (int i = 0; i < 4; i++) {
            double angle = Math.PI / 4 + i * Math.PI / 2;
            g2.draw(new Line2D.Double(cx + Math.cos(angle) * 100, cy + Math.sin(angle) * 100,
                    cx + Math.cos(angle) * 118, cy + Math.sin(angle) * 118));
        }

        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 25));
        g2.setStroke(new BasicStroke(4f));
        for (int i = 0; i < 18; i++) {
            int x = (int) (ARENA.x + 14 + i * 14);
            g2.drawLine(x, (int) (ARENA.y + ARENA.height - 12), x + 10,
                    (int) (ARENA.y + ARENA.height - 1));
        }
        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 20));
        for (int i = 0; i < 18; i++) {
            int x = (int) (ARENA.x + ARENA.width - 24 - i * 14);
            g2.drawLine(x, (int) ARENA.y + 1, x + 10, (int) ARENA.y + 12);
        }

        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 90));
        g2.setFont(GameConfig.mono(9));
        String floorLabel = world.isEndless()
                ? "ENDLESS WAVE " + String.format(Locale.CHINA, "%02d", world.getEndlessWave())
                + " / ROTATING SECTOR"
                : "SECTOR " + world.getLevelCode() + " / CONTAINMENT ZONE";
        g2.drawString(floorLabel, (float) ARENA.x + 18,
                (float) (ARENA.y + ARENA.height - 19));
        g2.drawString("AUTHORIZED FIREARMS ONLY", (float) ARENA.x + 18,
                (float) (ARENA.y + ARENA.height - 7));
        g2.dispose();
    }

    private void drawAimLine(Graphics2D g, World world, InputState input) {
        Player player = world.getPlayer();
        if (!player.isAlive() || !ARENA.contains(input.getMouseX(), input.getMouseY())) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.clip(ARENA);
        Color bulletColor = player.getCurrentWeapon().getType().getBulletColor();
        g2.setColor(new Color(bulletColor.getRed(), bulletColor.getGreen(), bulletColor.getBlue(), 38));
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                1f, new float[]{5f, 8f}, 0f));
        g2.draw(new Line2D.Double(player.getGunTipX(), player.getGunTipY(),
                input.getMouseX(), input.getMouseY()));
        g2.dispose();
    }

    private void drawArenaLighting(Graphics2D g, World world) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.clip(ARENA);

        double time = world.getElapsedTime();
        for (int i = 0; i < 22; i++) {
            double x = ARENA.x + 30 + ((i * 127 + time * (4 + i % 5)) % (ARENA.width - 60));
            double y = ARENA.y + 30 + ((i * 73 + Math.sin(time * 0.4 + i) * 18)
                    % (ARENA.height - 60));
            int alpha = 10 + (i % 4) * 5;
            g2.setColor(new Color(183, 208, 215, alpha));
            g2.fill(new Ellipse2D.Double(x, y, i % 3 == 0 ? 2 : 1.2,
                    i % 3 == 0 ? 2 : 1.2));
        }

        g2.setPaint(new RadialGradientPaint(new Point2D.Double(ARENA.getCenterX(), ARENA.getCenterY()),
                610f, new float[]{0.42f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 125)}));
        g2.fill(ARENA);

        double flash = world.getDamageFlash();
        if (flash > 0) {
            g2.setColor(new Color(235, 68, 82, (int) (42 * flash)));
            g2.fill(ARENA);
            g2.setColor(new Color(255, 81, 94, (int) (130 * flash)));
            g2.setStroke(new BasicStroke(5f));
            g2.draw(new Rectangle2D.Double(ARENA.x + 2, ARENA.y + 2,
                    ARENA.width - 4, ARENA.height - 4));
        }
        g2.dispose();

        Color theme = world.getLevelAccent();
        g.setColor(new Color(57, 84, 98, 210));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(ARENA);
        g.setColor(new Color(theme.getRed(), theme.getGreen(), theme.getBlue(), 95));
        g.setStroke(new BasicStroke(1f));
        g.draw(new Rectangle2D.Double(ARENA.x + 5, ARENA.y + 5,
                ARENA.width - 10, ARENA.height - 10));

        Color accent = new Color(theme.getRed(), theme.getGreen(), theme.getBlue(), 220);
        g.setColor(accent);
        g.setStroke(new BasicStroke(2.2f));
        double len = 24;
        drawCornerBrackets(g, ARENA.x - 1, ARENA.y - 1, ARENA.width + 2, ARENA.height + 2, accent, len);
    }

    private void drawObstacles(Graphics2D g, List<Obstacle> obstacles, Color accent) {
        for (Obstacle obstacle : obstacles) {
            Rectangle2D bounds = obstacle.getBounds();
            double x = bounds.getX();
            double y = bounds.getY();
            double w = bounds.getWidth();
            double h = bounds.getHeight();

            g.setColor(new Color(0, 0, 0, 125));
            g.fill(new RoundRectangle2D.Double(x + 5, y + 6, w, h, 7, 7));

            g.setPaint(new GradientPaint((float) x, (float) y, new Color(57, 75, 82),
                    (float) (x), (float) (y + h), new Color(29, 43, 50)));
            g.fill(new RoundRectangle2D.Double(x, y, w, h, 7, 7));
            g.setColor(new Color(255, 255, 255, 25));
            g.fill(new RoundRectangle2D.Double(x + 2, y + 2, w - 4, 4, 3, 3));
            g.setColor(new Color(123, 151, 158, 200));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 1, h - 1, 7, 7));
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 185));
            g.fill(new RoundRectangle2D.Double(x + 5, y + 4, w - 10, 2, 2, 2));

            Graphics2D stripes = (Graphics2D) g.create();
            stripes.clip(new RoundRectangle2D.Double(x + 2, y + 2, w - 4, h - 4, 6, 6));
            stripes.setStroke(new BasicStroke(2f));
            for (int i = -2; i < (int) (w / 16) + 2; i++) {
                int sx = (int) (x + 6 + i * 16);
                stripes.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 26));
                stripes.drawLine(sx, (int) (y + h - 3), sx + 10, (int) (y + h - 13));
                stripes.setColor(new Color(8, 16, 20, 45));
                stripes.drawLine(sx - 8, (int) (y + h - 3), sx + 2, (int) (y + h - 13));
            }
            stripes.dispose();

            g.setColor(new Color(158, 177, 178, 190));
            g.fill(new Ellipse2D.Double(x + 6, y + h / 2 - 2, 4, 4));
            g.fill(new Ellipse2D.Double(x + w - 10, y + h / 2 - 2, 4, 4));
            g.setColor(new Color(50, 66, 71, 220));
            g.fill(new Ellipse2D.Double(x + w / 2 - 3, y + 5, 6, 6));
        }
    }

    private void drawTopHud(Graphics2D g, World world) {
        Player player = world.getPlayer();
        g.setPaint(new GradientPaint(0, 0, new Color(7, 12, 17, 250), 0, 76,
                new Color(10, 16, 22, 232)));
        g.fillRect(0, 0, GameConfig.WIDTH, 76);
        g.setColor(new Color(58, 82, 96, 180));
        g.drawLine(0, 75, GameConfig.WIDTH, 75);

        g.setColor(new Color(47, 66, 78, 150));
        g.drawLine(422, 18, 422, 58);
        g.drawLine(736, 18, 736, 58);

        drawText(g, "生命值", GameConfig.font(Font.PLAIN, 11), GameConfig.MUTED, 36, 27);
        double healthWidth = 258;
        double healthX = 88;
        double healthY = 19;
        double ratio = player.getHealth() / (double) player.getMaxHealth();
        Color healthColor = ratio > 0.6 ? new Color(91, 218, 159)
                : ratio > 0.3 ? GameConfig.ACCENT : GameConfig.RED;
        g.setColor(new Color(30, 43, 51));
        g.fill(new RoundRectangle2D.Double(healthX, healthY, healthWidth, 14, 5, 5));
        g.setColor(new Color(healthColor.getRed(), healthColor.getGreen(), healthColor.getBlue(), 45));
        g.fill(new RoundRectangle2D.Double(healthX, healthY, healthWidth * ratio, 14, 5, 5));
        g.setPaint(new GradientPaint((float) healthX, 0, healthColor,
                (float) (healthX + healthWidth), 0, new Color(healthColor.getRed(),
                healthColor.getGreen(), healthColor.getBlue(), 145)));
        g.fill(new RoundRectangle2D.Double(healthX, healthY, Math.max(2, healthWidth * ratio), 14, 5, 5));
        g.setColor(new Color(8, 14, 18, 130));
        for (int i = 1; i < 10; i++) {
            g.fill(new RoundRectangle2D.Double(healthX + healthWidth * i / 10, healthY + 2,
                    1, 10, 1, 1));
        }
        g.setColor(new Color(99, 120, 130, 180));
        g.setStroke(new BasicStroke(1f));
        g.draw(new RoundRectangle2D.Double(healthX, healthY, healthWidth, 14, 5, 5));
        drawRight(g, player.getHealth() + " / " + player.getMaxHealth(),
                GameConfig.mono(11), healthColor, 407, 31);

        drawText(g, "冲刺", GameConfig.font(Font.PLAIN, 11), GameConfig.MUTED, 36, 57);
        double dashWidth = 168;
        double dashRatio = Math.max(0, Math.min(1, player.getDashCharge()));
        g.setColor(new Color(27, 40, 48));
        g.fill(new RoundRectangle2D.Double(88, 51, dashWidth, 5, 3, 3));
        g.setColor(player.getDashCharge() >= 1 ? GameConfig.TEAL : new Color(95, 131, 139));
        g.fill(new RoundRectangle2D.Double(88, 51, dashWidth * dashRatio, 5, 3, 3));
        g.setFont(GameConfig.mono(9));
        g.setColor(player.getDashCharge() >= 1 ? GameConfig.TEAL : GameConfig.MUTED);
        g.drawString(player.getDashCharge() >= 1 ? "READY" : String.format(Locale.CHINA, "%.0f%%",
                player.getDashCharge() * 100), 266, 57);
        drawRight(g, "强化 +" + player.getTotalUpgradeCount(), GameConfig.font(Font.PLAIN, 9),
                new Color(126, 145, 160), 407, 57);

        Color theme = world.getLevelAccent();
        String levelLine;
        String waveText;
        if (world.isEndless()) {
            levelLine = "ENDLESS · " + world.getLevelName();
            waveText = "WAVE " + String.format(Locale.CHINA, "%02d", world.getEndlessWave());
        } else {
            levelLine = String.format(Locale.CHINA, "SECTOR %02d / %02d · %s",
                    world.getLevelNumber(), LevelCatalog.LEVEL_COUNT, world.getLevelName());
            waveText = String.format(Locale.CHINA, "WAVE %d / %d",
                    world.getWaveInLevel(), world.getWavesInLevel());
        }
        drawCentered(g, levelLine, GameConfig.font(Font.PLAIN, 9), theme, 512, 19);
        drawCentered(g, waveText, GameConfig.mono(21), GameConfig.TEXT, 512, 43);

        String status;
        Color statusColor = GameConfig.MUTED;
        if (world.getBoss() != null) {
            status = world.getBoss().getDisplayName() + " 交战中";
            statusColor = GameConfig.RED;
        } else if (world.getPhase() == World.WavePhase.PREPARING) {
            status = String.format(Locale.CHINA, "下一波 %.1fs", Math.max(0, world.getPhaseTimer()));
            statusColor = GameConfig.ACCENT;
        } else if (world.getPhase() == World.WavePhase.CLEARING) {
            status = "区域安全";
            statusColor = GameConfig.TEAL;
        } else if (world.getPhase() == World.WavePhase.REWARD) {
            status = "等待强化选择";
            statusColor = theme;
        } else {
            status = "剩余目标 " + world.getRemainingEnemies();
        }
        drawCentered(g, status, GameConfig.font(Font.PLAIN, 10), statusColor, 512, 62);

        drawRight(g, "SCORE", GameConfig.mono(9), GameConfig.MUTED, 988, 21);
        drawRight(g, formatNumber(world.getScore()), GameConfig.mono(23), GameConfig.TEXT, 989, 46);
        drawRight(g, world.isEndless() ? "ENDLESS MODE" : "CAMPAIGN MODE", GameConfig.mono(8),
                new Color(109, 131, 144, 160), 988, 62);
    }

    private void drawBottomHud(Graphics2D g, World world) {
        Player player = world.getPlayer();
        g.setPaint(new GradientPaint(0, 588, new Color(12, 19, 26, 235),
                0, GameConfig.HEIGHT, new Color(7, 12, 17, 252)));
        g.fillRect(0, 588, GameConfig.WIDTH, GameConfig.HEIGHT - 588);
        g.setColor(new Color(58, 82, 96, 180));
        g.drawLine(0, 588, GameConfig.WIDTH, 588);

        for (int i = 0; i < player.getWeaponCount(); i++) {
            drawWeaponCard(g, player.getWeapon(i), i, i == player.getWeaponIndex(),
                    32 + i * 214, 603, 204, 55);
        }

        g.setColor(new Color(56, 77, 89, 130));
        g.drawLine(676, 604, 676, 660);
        drawText(g, "操作", GameConfig.font(Font.PLAIN, 9), GameConfig.MUTED, 694, 616);
        drawKeycap(g, "WASD", 694, 626, 36, 18, false);
        drawText(g, "移动", GameConfig.font(Font.PLAIN, 10), new Color(157, 174, 185), 736, 640);
        drawKeycap(g, "鼠标", 781, 626, 36, 18, false);
        drawText(g, "瞄准 / 射击", GameConfig.font(Font.PLAIN, 10),
                new Color(157, 174, 185), 823, 640);

        drawKeycap(g, "SPACE", 694, 650, 49, 18, false);
        drawText(g, "冲刺", GameConfig.font(Font.PLAIN, 10), new Color(157, 174, 185), 749, 664);
        drawKeycap(g, "R", 786, 650, 21, 18, false);
        drawText(g, "换弹", GameConfig.font(Font.PLAIN, 10), new Color(157, 174, 185), 813, 664);
        drawKeycap(g, "1-3", 861, 650, 30, 18, false);
        drawText(g, "换枪", GameConfig.font(Font.PLAIN, 10), new Color(157, 174, 185), 897, 664);
    }

    private void drawWeaponCard(Graphics2D g, Weapon weapon, int index, boolean selected,
                                double x, double y, double w, double h) {
        WeaponType type = weapon.getType();
        g.setColor(selected ? new Color(26, 39, 49, 252) : new Color(16, 25, 33, 225));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 8, 8));
        g.setStroke(new BasicStroke(selected ? 1.3f : 1f));
        g.setColor(selected ? new Color(255, 171, 64, 190) : new Color(54, 75, 87, 180));
        g.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 1, h - 1, 8, 8));
        if (selected) {
            g.setColor(GameConfig.ACCENT);
            g.fill(new RoundRectangle2D.Double(x, y + 10, 3, h - 20, 2, 2));
        }

        drawKeycap(g, String.valueOf(index + 1), x + 9, y + 9, 21, 21, selected);
        drawText(g, type.getDisplayName(), GameConfig.font(Font.BOLD, 13),
                selected ? GameConfig.TEXT : new Color(183, 197, 205), x + 39, y + 24);
        drawText(g, type.getEnglishName(), GameConfig.mono(8),
                new Color(105, 127, 140), x + 39, y + 39);

        String ammo = weapon.getMagazine() + " / "
                + (type.hasInfiniteReserve() ? "∞" : String.valueOf(weapon.getReserve()));
        drawRight(g, ammo, GameConfig.mono(12),
                selected ? GameConfig.ACCENT : new Color(142, 160, 171), x + w - 10, y + 27);

        if (weapon.isReloading()) {
            g.setColor(new Color(34, 48, 57));
            g.fill(new RoundRectangle2D.Double(x + 39, y + h - 10, w - 49, 3, 2, 2));
            g.setColor(GameConfig.ACCENT);
            g.fill(new RoundRectangle2D.Double(x + 39, y + h - 10,
                    (w - 49) * weapon.getReloadProgress(), 3, 2, 2));
            g.setFont(GameConfig.mono(8));
            g.setColor(GameConfig.ACCENT);
            g.drawString("RELOADING", (float) (x + w - 74), (float) (y + h - 14));
        } else {
            g.setColor(new Color(74, 97, 108, 90));
            g.fill(new RoundRectangle2D.Double(x + 39, y + h - 9, w - 49, 1, 1, 1));
        }
    }

    private void drawBossBar(Graphics2D g, World world) {
        Enemy boss = world.getBoss();
        if (boss == null || boss.isDead()) {
            return;
        }
        double width = 520;
        double x = (GameConfig.WIDTH - width) / 2;
        double y = 100;
        g.setColor(new Color(7, 12, 17, 185));
        g.fill(new RoundRectangle2D.Double(x - 14, y - 3, width + 28, 29, 7, 7));
        drawText(g, boss.getDisplayName(), GameConfig.font(Font.BOLD, 10), GameConfig.RED,
                x, y + 10);
        drawRight(g, boss.getEnglishName(), GameConfig.mono(8), new Color(190, 126, 126),
                x + width, y + 10);
        g.setColor(new Color(39, 24, 28));
        g.fill(new RoundRectangle2D.Double(x, y + 14, width, 5, 3, 3));
        g.setColor(GameConfig.RED);
        g.fill(new RoundRectangle2D.Double(x, y + 14, width * boss.getHealthRatio(), 5, 3, 3));
        g.setColor(new Color(255, 212, 154, 100));
        for (int i = 1; i < 10; i++) {
            g.fill(new RoundRectangle2D.Double(x + width * i / 10, y + 14, 1, 5, 1, 1));
        }
    }

    private void drawBanner(Graphics2D g, World world) {
        if (world.getBannerTimer() <= 0 || world.getBannerTitle().isEmpty()) {
            return;
        }
        double remaining = world.getBannerTimer();
        double duration = world.getBannerDuration();
        double elapsed = duration - remaining;
        double alpha = Math.min(1, Math.min(elapsed / 0.16, remaining / 0.35));
        Color color = world.getBannerColor();
        int alphaInt = (int) (255 * Math.max(0, alpha));

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double centerX = GameConfig.WIDTH / 2.0;
        double y = 238;
        g2.setColor(new Color(5, 9, 12, (int) (140 * alpha)));
        g2.fill(new RoundRectangle2D.Double(centerX - 248, y - 43, 496, 78, 6, 6));
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (80 * alpha)));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(new Line2D.Double(centerX - 270, y, centerX - 248, y));
        g2.draw(new Line2D.Double(centerX + 248, y, centerX + 270, y));

        g2.setFont(GameConfig.font(Font.BOLD, 23));
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alphaInt));
        drawCentered(g2, world.getBannerTitle(), GameConfig.font(Font.BOLD, 23),
                new Color(color.getRed(), color.getGreen(), color.getBlue(), alphaInt), centerX, y - 8);
        g2.setFont(GameConfig.font(Font.PLAIN, 10));
        drawCentered(g2, world.getBannerSubtitle(), GameConfig.font(Font.PLAIN, 10),
                new Color(199, 213, 221, (int) (180 * alpha)), centerX, y + 17);
        g2.dispose();
    }

    private void drawToast(Graphics2D g, World world) {
        if (world.getToastTimer() <= 0 || world.getToastText().isEmpty()) {
            return;
        }
        double alpha = Math.min(1, world.getToastTimer() / 0.25);
        int a = (int) (alpha * 220);
        Font font = GameConfig.font(Font.PLAIN, 11);
        int textWidth = g.getFontMetrics(font).stringWidth(world.getToastText());
        double width = Math.max(140, textWidth + 34);
        g.setColor(new Color(6, 11, 15, a));
        g.fill(new RoundRectangle2D.Double(512 - width / 2, 555, width, 26, 6, 6));
        drawCentered(g, world.getToastText(), font,
                new Color(255, 198, 124, a), 512, 572);
    }

    private void drawCrosshair(Graphics2D g, World world, InputState input) {
        Player player = world.getPlayer();
        if (!player.isAlive()) {
            return;
        }
        int mx = input.getMouseX();
        int my = input.getMouseY();
        Color color = player.getCurrentWeapon().getType().getBulletColor();
        if (input.isMouseDown()) {
            color = GameConfig.ACCENT;
        }
        boolean shotgun = player.getCurrentWeapon().getType() == WeaponType.SHOTGUN;
        double radius = shotgun ? 13 : 9;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(3, 7, 10, 135));
        g2.setStroke(new BasicStroke(3.2f));
        g2.draw(new Ellipse2D.Double(mx - radius, my - radius, radius * 2, radius * 2));
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 235));
        g2.setStroke(new BasicStroke(1.3f));
        g2.draw(new Ellipse2D.Double(mx - radius, my - radius, radius * 2, radius * 2));
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(mx, my - radius - 8, mx, my - radius - 2));
        g2.draw(new Line2D.Double(mx, my + radius + 2, mx, my + radius + 8));
        g2.draw(new Line2D.Double(mx - radius - 8, my, mx - radius - 2, my));
        g2.draw(new Line2D.Double(mx + radius + 2, my, mx + radius + 8, my));
        g2.fill(new Ellipse2D.Double(mx - 1.5, my - 1.5, 3, 3));
        if (world.getHitMarker() > 0) {
            g2.setColor(new Color(255, 255, 255, 220));
            g2.setStroke(new BasicStroke(1.4f));
            g2.draw(new Line2D.Double(mx - 7, my - 7, mx - 3, my - 3));
            g2.draw(new Line2D.Double(mx + 3, my + 3, mx + 7, my + 7));
            g2.draw(new Line2D.Double(mx + 7, my - 7, mx + 3, my - 3));
            g2.draw(new Line2D.Double(mx - 3, my + 3, mx - 7, my + 7));
        }
        g2.dispose();
    }

    private void drawCornerBrackets(Graphics2D g, double x, double y, double w, double h,
                                    Color color) {
        drawCornerBrackets(g, x, y, w, h, color, 19);
    }

    private void drawCornerBrackets(Graphics2D g, double x, double y, double w, double h,
                                    Color color, double length) {
        Color old = g.getColor();
        java.awt.Stroke oldStroke = g.getStroke();
        g.setColor(color);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Line2D.Double(x, y + length, x, y));
        g.draw(new Line2D.Double(x, y, x + length, y));
        g.draw(new Line2D.Double(x + w - length, y, x + w, y));
        g.draw(new Line2D.Double(x + w, y, x + w, y + length));
        g.draw(new Line2D.Double(x, y + h - length, x, y + h));
        g.draw(new Line2D.Double(x, y + h, x + length, y + h));
        g.draw(new Line2D.Double(x + w - length, y + h, x + w, y + h));
        g.draw(new Line2D.Double(x + w, y + h - length, x + w, y + h));
        g.setColor(old);
        g.setStroke(oldStroke);
    }

    private void drawRecordPill(Graphics2D g, double centerX, double y, Color accent) {
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 22));
        g.fill(new RoundRectangle2D.Double(centerX - 53, y - 2, 106, 21, 10, 10));
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 185));
        g.setStroke(new BasicStroke(1f));
        g.draw(new RoundRectangle2D.Double(centerX - 53, y - 2, 106, 21, 10, 10));
        drawTrackedCentered(g, "NEW RECORD", GameConfig.mono(8), accent, centerX, y + 11, 2);
    }

    private void drawStatCell(Graphics2D g, double centerX, double y, String label, String value) {
        drawTrackedCentered(g, label, GameConfig.font(Font.PLAIN, 10), GameConfig.MUTED,
                centerX, y, 1);
        drawCentered(g, value, GameConfig.mono(18), GameConfig.TEXT, centerX, y + 25);
    }

    private void drawKeycap(Graphics2D g, String label, double x, double y,
                            double width, double height, boolean active) {
        g.setColor(active ? new Color(52, 43, 30, 250) : new Color(23, 34, 43, 230));
        g.fill(new RoundRectangle2D.Double(x, y, width, height, 5, 5));
        g.setColor(active ? new Color(255, 171, 64, 180) : new Color(81, 104, 117, 190));
        g.setStroke(new BasicStroke(1f));
        g.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, width - 1, height - 1, 5, 5));
        Font font = containsCjk(label) ? GameConfig.font(Font.PLAIN, 9) : GameConfig.mono(9);
        drawCentered(g, label, font, active ? GameConfig.ACCENT : new Color(185, 200, 209),
                x + width / 2, y + height / 2 + 3);
    }

    private boolean containsCjk(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) > 127) {
                return true;
            }
        }
        return false;
    }

    private void drawText(Graphics2D g, String text, Font font, Color color, double x, double baselineY) {
        g.setFont(font);
        g.setColor(color);
        g.drawString(text, (float) x, (float) baselineY);
    }

    private void drawCentered(Graphics2D g, String text, Font font, Color color,
                              double centerX, double baselineY) {
        g.setFont(font);
        g.setColor(color);
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (float) (centerX - width / 2.0), (float) baselineY);
    }

    private void drawRight(Graphics2D g, String text, Font font, Color color,
                           double rightX, double baselineY) {
        g.setFont(font);
        g.setColor(color);
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (float) (rightX - width), (float) baselineY);
    }

    private void drawTrackedCentered(Graphics2D g, String text, Font font, Color color,
                                     double centerX, double baselineY, double tracking) {
        g.setFont(font);
        g.setColor(color);
        FontMetrics metrics = g.getFontMetrics();
        double width = 0;
        for (int i = 0; i < text.length(); i++) {
            width += metrics.charWidth(text.charAt(i));
            if (i < text.length() - 1) {
                width += tracking;
            }
        }
        double x = centerX - width / 2;
        for (int i = 0; i < text.length(); i++) {
            String character = String.valueOf(text.charAt(i));
            g.drawString(character, (float) x, (float) baselineY);
            x += metrics.charWidth(text.charAt(i)) + tracking;
        }
    }

    private String formatNumber(int value) {
        return NUMBER.format(value);
    }

    private String formatTime(double seconds) {
        int total = (int) seconds;
        return String.format(Locale.CHINA, "%02d:%02d", total / 60, total % 60);
    }
}
