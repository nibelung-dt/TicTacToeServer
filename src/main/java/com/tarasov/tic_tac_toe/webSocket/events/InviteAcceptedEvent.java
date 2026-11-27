package com.tarasov.tic_tac_toe.webSocket.events;

import java.util.UUID;

// возможно, этот ивент нам не нужен?
public record InviteAcceptedEvent(UUID inviteId) { } // убрал поле UUID gameId