package com.tarasov.tic_tac_toe.game;

import com.tarasov.tic_tac_toe.data.CellType;

import java.util.List;
import java.util.UUID;

public record GameState(
        UUID gameId,
        Long userIdFirst,
        Long userIdSecond,
        List<CellType> grid,
        boolean isNextMoveByUserIdFirst,
        GameStatus gameStatus
) { }
