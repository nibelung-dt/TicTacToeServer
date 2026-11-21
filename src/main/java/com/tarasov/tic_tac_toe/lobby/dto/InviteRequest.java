package com.tarasov.tic_tac_toe.lobby.dto;

import jakarta.validation.constraints.NotNull;


public record InviteRequest(@NotNull Long targetUserId) { }