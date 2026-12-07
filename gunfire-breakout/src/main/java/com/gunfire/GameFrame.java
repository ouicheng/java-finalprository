package com.gunfire;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;

/**
 * 游戏主窗口，负责窗口图标、固定尺寸和失焦暂停。
 */
@SuppressWarnings("serial")
public final class GameFrame extends JFrame {

    public GameFrame() {
        super("枪火突围 | Gunfire Breakout");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setIconImage(createIcon());

        GamePanel panel = new GamePanel();
        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowDeactivated(WindowEvent e) {
                panel.onWindowDeactivated();
            }
        });

        setVisible(true);
        SwingUtilities.invokeLater(panel::requestFocusInWindow);
    }

    private BufferedImage createIcon() {
        BufferedImage icon = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(10, 17, 23));
        g.fillRoundRect(0, 0, 32, 32, 7, 7);
        g.setColor(GameConfig.ACCENT);
        g.setStroke(new BasicStroke(2f));
        g.draw(new Ellipse2D.Double(7, 7, 18, 18));
        g.draw(new Line2D.Double(16, 2, 16, 8));
        g.draw(new Line2D.Double(16, 24, 16, 30));
        g.draw(new Line2D.Double(2, 16, 8, 16));
        g.draw(new Line2D.Double(24, 16, 30, 16));
        g.setColor(new Color(68, 218, 196));
        g.fill(new Ellipse2D.Double(14, 14, 4, 4));
        g.dispose();
        return icon;
    }
}
