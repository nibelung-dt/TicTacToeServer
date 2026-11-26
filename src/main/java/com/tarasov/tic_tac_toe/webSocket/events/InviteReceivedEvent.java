package com.tarasov.tic_tac_toe.webSocket.events;

import com.tarasov.tic_tac_toe.lobby.dto.UserResponse;
import java.time.Instant;
import java.util.UUID;

// этот ивент получает пользователь, которого пригласили в игру
public record InviteReceivedEvent(
        UUID inviteId,
        UserResponse from,
        Instant expiresAt
) { }
