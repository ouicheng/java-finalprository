package com.gunfire;

/**
 * 窗口层面的游戏状态，与 World 内部的波次状态相互独立。
 */
public enum GameState {
    MENU,
    PLAYING,
    PAUSED,
    UPGRADE,
    GAME_OVER,
    VICTORY
}
