package com.tarasov.tic_tac_toe.webSocket.events;

import com.tarasov.tic_tac_toe.data.CellType;
import com.tarasov.tic_tac_toe.lobby.dto.UserResponse;
import java.util.ArrayList;
import java.util.UUID;


public record GamePlayerMadeMoveEvent(
        UUID gameSessionId,
        UserResponse user,
        ArrayList<CellType> gridList //TODO пусть присылает номер клетки
) { }