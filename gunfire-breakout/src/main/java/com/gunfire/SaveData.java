package com.gunfire;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 本地最高分保存在用户目录下，分别记录战役和无尽模式。
 */
public final class SaveData {

    private final Path saveFile;
    private int campaignBestScore;
    private int campaignBestLevel;
    private int endlessBestScore;
    private int endlessBestWave;

    public SaveData() {
        Path dir = Paths.get(System.getProperty("user.home"), ".gunfire-breakout");
        saveFile = dir.resolve("save.txt");
        load();
    }

    public int getCampaignBestScore() {
        return campaignBestScore;
    }

    public int getCampaignBestLevel() {
        return campaignBestLevel;
    }

    public int getEndlessBestScore() {
        return endlessBestScore;
    }

    public int getEndlessBestWave() {
        return endlessBestWave;
    }

    /**
     * 返回是否刷新了任意一项战役记录。
     */
    public boolean recordCampaign(int score, int level) {
        boolean newRecord = score > campaignBestScore || level > campaignBestLevel;
        if (!newRecord) {
            return false;
        }
        campaignBestScore = Math.max(campaignBestScore, Math.max(0, score));
        campaignBestLevel = Math.max(campaignBestLevel, Math.max(0, level));
        save();
        return true;
    }

    /**
     * 返回是否刷新了任意一项无尽记录。
     */
    public boolean recordEndless(int score, int wave) {
        boolean newRecord = score > endlessBestScore || wave > endlessBestWave;
        if (!newRecord) {
            return false;
        }
        endlessBestScore = Math.max(endlessBestScore, Math.max(0, score));
        endlessBestWave = Math.max(endlessBestWave, Math.max(0, wave));
        save();
        return true;
    }

    private void load() {
        if (!Files.exists(saveFile)) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(saveFile, StandardCharsets.UTF_8);
            for (String line : lines) {
                String trimmed = line.trim();
                int split = trimmed.indexOf('=');
                if (split <= 0) {
                    continue;
                }
                String key = trimmed.substring(0, split).trim();
                String value = trimmed.substring(split + 1).trim();
                switch (key) {
                    case "campaignBest":
                        campaignBestScore = Math.max(0, Integer.parseInt(value));
                        break;
                    case "campaignBestLevel":
                        campaignBestLevel = Math.max(0, Integer.parseInt(value));
                        break;
                    case "endlessBest":
                        endlessBestScore = Math.max(0, Integer.parseInt(value));
                        break;
                    case "endlessBestWave":
                        endlessBestWave = Math.max(0, Integer.parseInt(value));
                        break;
                    case "best":
                        // 兼容旧版本只有单一最高分的存档。
                        campaignBestScore = Math.max(0, Integer.parseInt(value));
                        break;
                    default:
                        break;
                }
            }
        } catch (IOException | NumberFormatException ex) {
            System.err.println("读取存档失败，将使用默认最高分：" + ex.getMessage());
            campaignBestScore = 0;
            campaignBestLevel = 0;
            endlessBestScore = 0;
            endlessBestWave = 0;
        }
    }

    private void save() {
        try {
            Files.createDirectories(saveFile.getParent());
            String content = "# Gunfire Breakout local record\n"
                    + "campaignBest=" + campaignBestScore + "\n"
                    + "campaignBestLevel=" + campaignBestLevel + "\n"
                    + "endlessBest=" + endlessBestScore + "\n"
                    + "endlessBestWave=" + endlessBestWave + "\n";
            Files.write(saveFile, content.getBytes(StandardCharsets.UTF_8));
        } catch (IOException ex) {
            System.err.println("写入存档失败：" + ex.getMessage());
        }
    }
}
