package com.dani.mijuego;

public interface SaveableGame {
    boolean isGameStarted();
    void saveGame();
    void loadGame();
}
