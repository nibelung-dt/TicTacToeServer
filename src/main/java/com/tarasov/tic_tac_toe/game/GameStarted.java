package com.tarasov.tic_tac_toe.game;

import java.util.UUID;

public record GameStarted(
        UUID gameId,
        Long userIdFirst,
        Long userIdSecond
) { }