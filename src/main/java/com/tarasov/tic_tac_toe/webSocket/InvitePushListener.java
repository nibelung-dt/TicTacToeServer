package com.tarasov.tic_tac_toe.webSocket;

import com.tarasov.tic_tac_toe.auth.UserRepository;
import com.tarasov.tic_tac_toe.data.UserEntity;
import com.tarasov.tic_tac_toe.lobby.dto.UserResponse;
import com.tarasov.tic_tac_toe.lobby.invites.Invite;
import com.tarasov.tic_tac_toe.lobby.invites.InviteCreated;
import com.tarasov.tic_tac_toe.webSocket.events.InviteReceivedEvent;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class InvitePushListener {
    private static final Logger log = LoggerFactory.getLogger(InvitePushListener.class);

    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;

    @EventListener
    public void onInviteCreated(InviteCreated event) {
        Invite invite = event.invite();

        Optional<UserEntity> fromUser = userRepository.findById(invite.fromUserId());
        Optional<UserEntity> toUser = userRepository.findById(invite.toUserId());

        if (fromUser.isEmpty() || toUser.isEmpty()) {
            log.warn("InvitePushListener: Invite {} not pushed: user not found (from={}, to={})",
                    invite.id(), invite.fromUserId(), invite.toUserId());
            return;
        }

        UserResponse from = new UserResponse(
                fromUser.get().getId(),
                fromUser.get().getUsername()
        );

        InviteReceivedEvent payload = new InviteReceivedEvent(
                invite.id(),
                from,
                invite.expiresAt()
        );

        try {
            messagingTemplate.convertAndSendToUser(
                    toUser.get().getUsername(),   // кому
                    "/queue/invite",              // куда (без /user)
                    payload
            );
            log.info("InvitePushListener: Invite {} pushed to {}", invite.id(), toUser.get().getUsername());
        } catch (Exception e) {
            log.error("InvitePushListener: Failed to push invite {} to {}", invite.id(), toUser.get().getUsername(), e);
        }
    }
}
