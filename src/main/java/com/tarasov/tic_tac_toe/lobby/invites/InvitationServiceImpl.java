package com.tarasov.tic_tac_toe.lobby.invites;

import com.tarasov.tic_tac_toe.auth.UserRepository;
import com.tarasov.tic_tac_toe.data.exceptions.InviteException;
import com.tarasov.tic_tac_toe.game.GameService;
import com.tarasov.tic_tac_toe.lobby.PresenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;


@Service
@RequiredArgsConstructor
public class InvitationServiceImpl implements InvitationService {

    private final UserRepository userRepository;
    private final PresenceService presenceService;
    private final GameService gameService;
    private final ApplicationEventPublisher eventPublisher;

    private final Map<UUID, Invite> invitesMap = new ConcurrentHashMap<>();

    private static final Duration INVITE_TTL = Duration.ofSeconds(60);

    @Override
    synchronized public Invite sendInvite(Long fromUserId, Long toUserId) {
        // проверяем, что не отправляем инвайт самим себе
        if (Objects.equals(fromUserId, toUserId)) throw new InviteException("отправляем инвайт самим себе");

        // проверяем существует ли пользователь, которому отправили инвайт
        if (!userRepository.existsById(toUserId)) throw new InviteException("не существует пользователь, которому отправили инвайт");

        // проверяем, не существует ли уже инвайт
        if (checkActiveInvite(fromUserId, toUserId) ||
            checkActiveInvite(toUserId, fromUserId)
        ) throw new InviteException("инвайт уже существует");

        // проверяем, в онлайне ли второй пользователь
        if (!presenceService.isOnline(toUserId)) throw new InviteException("второй пользователь оффлайн");

        Invite invite = Invite.pending(fromUserId, toUserId, INVITE_TTL);
        invitesMap.put(invite.id(), invite);

        eventPublisher.publishEvent(new InviteCreated(invite));

        return invite;
    }

    @Override
    synchronized public Invite acceptInvite(UUID inviteId, Long acceptingUserId) {
        Invite invite = invitesMap.get(inviteId);

        if (invite == null) throw new InviteException("приглашения не существует");
        if (!invite.toUserId().equals(acceptingUserId)) throw new InviteException("приглашение адресовано другому пользователю");
        if (!invite.status().equals(Invite.Status.PENDING)) throw new InviteException("приглашение уже обработано");
        if (!invite.expiresAt().isAfter(Instant.now())) {
            Invite newInvite = new Invite(
                    inviteId,
                    invite.fromUserId(),
                    invite.toUserId(),
                    Invite.Status.EXPIRED,
                    invite.createdAt(),
                    invite.expiresAt()
            );
            invitesMap.put(inviteId, newInvite);
            throw new InviteException("приглашение просрочено");
        }

        Invite newInvite = new Invite(
                inviteId,
                invite.fromUserId(),
                invite.toUserId(),
                Invite.Status.ACCEPTED,
                invite.createdAt(),
                invite.expiresAt()
        );
        invitesMap.put(inviteId, newInvite);

        gameService.createGame(
                invite.fromUserId(),
                invite.toUserId()
        );

        return newInvite;
    }

    @Override
    synchronized public Invite declineInvite(UUID inviteId, Long decliningUserId) {
        Invite invite = invitesMap.get(inviteId);

        if (invite == null) throw new InviteException("инвайта не существует");
        if (!invite.toUserId().equals(decliningUserId)) throw new InviteException("приглашение адресовано другому пользователю");
        if (!invite.status().equals(Invite.Status.PENDING)) throw new InviteException("инвайт уже обработан");
        if (!invite.expiresAt().isAfter(Instant.now())) {
            Invite newInvite = new Invite(
                    inviteId,
                    invite.fromUserId(),
                    invite.toUserId(),
                    Invite.Status.EXPIRED,
                    invite.createdAt(),
                    invite.expiresAt()
            );
            invitesMap.put(inviteId, newInvite);

            throw new InviteException("инвайт просрочен");
        }

        Invite newInvite = new Invite(
                inviteId,
                invite.fromUserId(),
                invite.toUserId(),
                Invite.Status.DECLINED,
                invite.createdAt(),
                invite.expiresAt()
        );
        invitesMap.put(inviteId, newInvite);
        return newInvite;
    }

    @Override
    public List<Invite> getPendingInvites(Long userId) {
        Instant now = Instant.now();

        return invitesMap.values()
                .stream()
                .filter(invite ->
                    invite.toUserId().equals(userId) &&
                    invite.status().equals(Invite.Status.PENDING) &&
                    invite.expiresAt().isAfter(now)
                )
                .toList();
    }

    // выполнить перебор в invites


    // нет ли активного приглашения от A;
    // нет ли активного приглашения между A и B в обратную сторону.
    private boolean checkActiveInvite(Long fromUserId, Long toUserId) {
        Instant now = Instant.now();

        for (Invite invite : invitesMap.values()) {
            if (
                invite.status().equals(Invite.Status.PENDING) &&
                invite.expiresAt().isAfter(now) &&
                invite.fromUserId().equals(fromUserId) && invite.toUserId().equals(toUserId)
            ) {
                return true;
            }
        }
        return false;
    }
}