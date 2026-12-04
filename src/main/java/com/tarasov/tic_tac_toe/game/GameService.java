package com.tarasov.tic_tac_toe.game;

import java.util.UUID;

public interface GameService {
    public void createGame(
            Long userIdFirst,
            Long userIdSecond
    );

    public void makeMove(
            UUID gameId,
            int cell,
            Long userId
    );
}