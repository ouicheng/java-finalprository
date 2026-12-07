package com.gunfire;

import com.gunfire.render.GameRenderer;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;

/**
 * 游戏主面板：用 Timer 驱动更新，接收键鼠输入，并在菜单、游戏、强化和结算之间切换。
 */
@SuppressWarnings("serial")
public final class GamePanel extends JPanel {

    private static final int TIMER_DELAY = 16;

    private final InputState input = new InputState(GameConfig.WIDTH / 2, GameConfig.HEIGHT / 2);
    private final GameRenderer renderer = new GameRenderer();
    private final SaveData saveData = new SaveData();
    private final World world = new World();
    private final Timer timer;
    private final Cursor defaultCursor;
    private final Cursor aimCursor;

    private GameState state = GameState.MENU;
    private boolean showHelp;
    private boolean newRecord;
    private double menuTime;
    private long lastFrameNanos;

    public GamePanel() {
        setPreferredSize(new Dimension(GameConfig.WIDTH, GameConfig.HEIGHT));
        setBackground(GameConfig.BG_DARK);
        setOpaque(true);
        setFocusable(true);
        setDoubleBuffered(true);

        defaultCursor = Cursor.getDefaultCursor();
        aimCursor = createAimCursor();
        setCursor(defaultCursor);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                input.keyPressed(e.getKeyCode());
            }

            @Override
            public void keyReleased(KeyEvent e) {
                input.keyReleased(e.getKeyCode());
            }
        });

        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                input.mousePressed(e.getX(), e.getY());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                input.mouseReleased(e.getX(), e.getY());
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                input.mouseMoved(e.getX(), e.getY());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                input.mouseMoved(e.getX(), e.getY());
            }
        };
        addMouseListener(mouseAdapter);
        addMouseMotionListener(mouseAdapter);
        addMouseWheelListener(this::handleMouseWheel);

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                input.clear();
            }
        });

        lastFrameNanos = System.nanoTime();
        timer = new Timer(TIMER_DELAY, e -> tick());
        timer.start();
    }

    private static Cursor createAimCursor() {
        try {
            BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            return Toolkit.getDefaultToolkit().createCustomCursor(
                    image, new Point(0, 0), "gunfire-aim");
        } catch (RuntimeException ex) {
            return Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR);
        }
    }

    private void handleMouseWheel(MouseWheelEvent e) {
        input.mouseWheel(e.getWheelRotation());
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = (now - lastFrameNanos) / 1_000_000_000.0;
        lastFrameNanos = now;
        dt = Math.max(0, Math.min(0.05, dt));
        menuTime += dt;

        try {
            if (showHelp) {
                if (input.wasPressed(KeyEvent.VK_ESCAPE) || input.wasPressed(KeyEvent.VK_H)) {
                    showHelp = false;
                }
            } else {
                updateState(dt);
            }
        } finally {
            input.endFrame();
        }
        repaint();
    }

    private void updateState(double dt) {
        switch (state) {
            case MENU:
                updateMenu();
                break;
            case PLAYING:
                if (input.wasPressed(KeyEvent.VK_ESCAPE) || input.wasPressed(KeyEvent.VK_P)) {
                    pauseGame();
                    break;
                }
                world.update(dt, input);
                if (world.isPlayerDead()) {
                    finishGame(false);
                } else if (world.isUpgradePending()) {
                    enterUpgrade();
                } else if (world.isVictory()) {
                    finishGame(true);
                }
                break;
            case UPGRADE:
                updateUpgrade();
                break;
            case PAUSED:
                if (input.wasPressed(KeyEvent.VK_ESCAPE) || input.wasPressed(KeyEvent.VK_P)) {
                    state = GameState.PLAYING;
                    setCursor(aimCursor);
                    lastFrameNanos = System.nanoTime();
                    input.clear();
                } else if (input.wasPressed(KeyEvent.VK_Q)) {
                    returnToMenu();
                }
                break;
            case GAME_OVER:
            case VICTORY:
                if (input.wasPressed(KeyEvent.VK_R) || input.wasPressed(KeyEvent.VK_ENTER)) {
                    startGame(world.getMode());
                } else if (input.wasPressed(KeyEvent.VK_ESCAPE)) {
                    returnToMenu();
                }
                break;
            default:
                break;
        }
    }

    private void updateMenu() {
        if (input.wasPressed(KeyEvent.VK_1) || input.wasPressed(KeyEvent.VK_ENTER)
                || input.wasPressed(KeyEvent.VK_SPACE)) {
            startGame(GameMode.CAMPAIGN);
            return;
        }
        if (input.wasPressed(KeyEvent.VK_2) || input.wasPressed(KeyEvent.VK_E)) {
            startGame(GameMode.ENDLESS);
            return;
        }
        if (input.wasPressed(KeyEvent.VK_H)) {
            showHelp = true;
            return;
        }
        if (input.wasMousePressed()) {
            GameMode mode = renderer.getMenuModeAt(input.getMouseX(), input.getMouseY());
            if (mode != null) {
                startGame(mode);
            }
        }
    }

    private void updateUpgrade() {
        int choice = -1;
        if (input.wasPressed(KeyEvent.VK_1)) {
            choice = 0;
        } else if (input.wasPressed(KeyEvent.VK_2)) {
            choice = 1;
        } else if (input.wasPressed(KeyEvent.VK_3)) {
            choice = 2;
        } else if (input.wasMousePressed()) {
            choice = renderer.getUpgradeChoiceAt(input.getMouseX(), input.getMouseY());
        }

        if (choice < 0 || choice >= world.getUpgradeChoices().size()) {
            return;
        }

        world.chooseUpgrade(choice);
        lastFrameNanos = System.nanoTime();
        input.clear();
        if (world.isVictory()) {
            finishGame(true);
        } else {
            state = GameState.PLAYING;
            setCursor(aimCursor);
        }
    }

    private void enterUpgrade() {
        state = GameState.UPGRADE;
        input.clear();
        setCursor(defaultCursor);
    }

    private void startGame(GameMode mode) {
        if (mode == GameMode.ENDLESS) {
            world.startEndless();
        } else {
            world.startCampaign();
        }
        state = GameState.PLAYING;
        showHelp = false;
        newRecord = false;
        menuTime = 0;
        lastFrameNanos = System.nanoTime();
        input.clear();
        setCursor(aimCursor);
        requestFocusInWindow();
        repaint();
    }

    private void pauseGame() {
        if (state != GameState.PLAYING) {
            return;
        }
        state = GameState.PAUSED;
        input.clear();
        setCursor(defaultCursor);
    }

    private void finishGame(boolean victory) {
        state = victory ? GameState.VICTORY : GameState.GAME_OVER;
        if (world.getMode() == GameMode.ENDLESS) {
            newRecord = saveData.recordEndless(world.getScore(), world.getEndlessWave());
        } else {
            newRecord = saveData.recordCampaign(world.getScore(), world.getLevelNumber());
        }
        input.clear();
        setCursor(defaultCursor);
    }

    private void returnToMenu() {
        state = GameState.MENU;
        showHelp = false;
        newRecord = false;
        input.clear();
        setCursor(defaultCursor);
        requestFocusInWindow();
    }

    public void onWindowDeactivated() {
        if (state == GameState.PLAYING) {
            pauseGame();
        } else {
            input.clear();
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            switch (state) {
                case MENU:
                    renderer.renderMenu(g, menuTime, saveData, showHelp);
                    break;
                case PLAYING:
                    renderer.renderGame(g, world, input, true);
                    break;
                case UPGRADE:
                    renderer.renderGame(g, world, input, false);
                    renderer.renderUpgrade(g, world, input);
                    break;
                case PAUSED:
                    renderer.renderGame(g, world, input, false);
                    renderer.renderPause(g, world);
                    break;
                case GAME_OVER:
                case VICTORY:
                    renderer.renderGame(g, world, input, false);
                    renderer.renderEnd(g, world, state == GameState.VICTORY,
                            newRecord, saveData);
                    break;
                default:
                    break;
            }
        } finally {
            g.dispose();
        }
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }
}
