package com.gunfire;

import java.util.HashSet;
import java.util.Set;

/**
 * 保存当前帧的键盘与鼠标状态。
 * “wasPressed / wasMousePressed”只在一帧内有效，帧末由 GamePanel 清空。
 */
public final class InputState {

    private final Set<Integer> heldKeys = new HashSet<Integer>();
    private final Set<Integer> pressedKeys = new HashSet<Integer>();

    private int mouseX;
    private int mouseY;
    private boolean mouseDown;
    private boolean mouseJustDown;
    private int wheelRotation;

    public InputState(int mouseX, int mouseY) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
    }

    public void keyPressed(int keyCode) {
        if (heldKeys.add(keyCode)) {
            pressedKeys.add(keyCode);
        }
    }

    public void keyReleased(int keyCode) {
        heldKeys.remove(keyCode);
    }

    public boolean isHeld(int keyCode) {
        return heldKeys.contains(keyCode);
    }

    public boolean wasPressed(int keyCode) {
        return pressedKeys.contains(keyCode);
    }

    public void mouseMoved(int x, int y) {
        mouseX = x;
        mouseY = y;
    }

    public void mousePressed(int x, int y) {
        mouseMoved(x, y);
        if (!mouseDown) {
            mouseJustDown = true;
        }
        mouseDown = true;
    }

    public void mouseReleased(int x, int y) {
        mouseMoved(x, y);
        mouseDown = false;
    }

    public void mouseWheel(int amount) {
        wheelRotation += amount;
    }

    public int getMouseX() {
        return mouseX;
    }

    public int getMouseY() {
        return mouseY;
    }

    public boolean isMouseDown() {
        return mouseDown;
    }

    public boolean wasMousePressed() {
        return mouseJustDown;
    }

    public int getWheelRotation() {
        return wheelRotation;
    }

    public void endFrame() {
        pressedKeys.clear();
        mouseJustDown = false;
        wheelRotation = 0;
    }

    /**
     * 失焦时清空所有输入，避免按键状态卡住。
     */
    public void clear() {
        heldKeys.clear();
        pressedKeys.clear();
        mouseDown = false;
        mouseJustDown = false;
        wheelRotation = 0;
    }
}
