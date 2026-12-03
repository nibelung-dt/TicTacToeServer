package com.tarasov.tic_tac_toe.game.dto;

import com.tarasov.tic_tac_toe.auth.AuthUser;

import java.util.UUID;

public record GameMoveRequest(
        UUID gameId,
        int cell,
        AuthUser me
) { }
