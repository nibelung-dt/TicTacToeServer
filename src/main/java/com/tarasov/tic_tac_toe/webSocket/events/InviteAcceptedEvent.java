package com.tarasov.tic_tac_toe.webSocket.events;

import java.util.UUID;


public record InviteAcceptedEvent(UUID inviteId, UUID gameId) { }