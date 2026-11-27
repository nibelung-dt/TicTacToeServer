package com.tarasov.tic_tac_toe.game;


public interface GameService {
    public void createGame(
            Long userIdFirst,
            Long userIdSecond
    );
}