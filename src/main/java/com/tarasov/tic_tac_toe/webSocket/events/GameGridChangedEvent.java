package com.tarasov.tic_tac_toe.webSocket.events;

import com.tarasov.tic_tac_toe.data.CellType;
import com.tarasov.tic_tac_toe.lobby.dto.UserResponse;
import java.util.ArrayList;

// Этот ивент возвращаем после получения хода от игрока

public record GameGridChangedEvent(
        Long gameSessionId,
        UserResponse user, //TODO может быть, это поле не нужно
        ArrayList<CellType> gridList
) { }