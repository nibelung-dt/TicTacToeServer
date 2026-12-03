package com.tarasov.tic_tac_toe.game;

public enum GameStatus {
    IN_PROGRESS,
    X_WON,
    O_WON,
    DRAW
}
// еще возможна ситуация, когда один из участников покинул игру. В этом случае поставим DRAW или лучше придумать особый статус?
