package com.tarasov.tic_tac_toe.game;

import com.tarasov.tic_tac_toe.data.CellType;
import java.util.List;
import java.util.UUID;

public record GameState(
        UUID gameId,
        Long playerXId,
        String playerXusername,
        Long playerOId,
        String playerOusername,
        List<CellType> grid,
        CellType nextTurn,
        GameStatus gameStatus
) { }