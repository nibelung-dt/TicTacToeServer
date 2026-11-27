package com.tarasov.tic_tac_toe.webSocket.events;

import com.tarasov.tic_tac_toe.data.CellType;
import com.tarasov.tic_tac_toe.lobby.dto.UserResponse;
import java.util.ArrayList;
import java.util.UUID;

// Этот ивент возвращаем после получения хода от игрока

public record GameGridChangedEvent(
        UUID gameSessionId,
        UserResponse user, //TODO может быть, это поле не нужно
        ArrayList<CellType> gridList
) { }