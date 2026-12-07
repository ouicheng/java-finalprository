package com.gunfire;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * 程序入口：设置 Swing 外观并在事件分发线程中创建窗口。
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // 使用当前外观即可，游戏画面不依赖 Swing 默认组件。
            }
            new GameFrame();
        });
    }
}
