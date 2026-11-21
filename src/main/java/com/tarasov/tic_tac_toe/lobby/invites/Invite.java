package com.tarasov.tic_tac_toe.lobby.invites;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;


public record Invite(
        UUID id,
        Long fromUserId,
        Long toUserId,
        Status status,
        Instant createdAt,
        Instant expiresAt
) {
    public enum Status { PENDING, ACCEPTED, DECLINED, EXPIRED, CANCELLED }

    public static Invite pending(Long fromUserId, Long toUserId, Duration ttl) {
        Instant now = Instant.now();
        return new Invite(
                UUID.randomUUID(),
                fromUserId,
                toUserId,
                Status.PENDING,
                now,
                now.plus(ttl)
        );
    }
}