package com.tarasov.tic_tac_toe.webSocket.events;

import com.tarasov.tic_tac_toe.data.CellType;
import java.util.UUID;

public record GameStartedEvent(UUID gameId, CellType yourSymbol ) { }