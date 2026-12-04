package com.tarasov.tic_tac_toe.webSocket.events;

import com.tarasov.tic_tac_toe.game.GameState;


public record GameMovedEvent(
        GameState gameState
) { }