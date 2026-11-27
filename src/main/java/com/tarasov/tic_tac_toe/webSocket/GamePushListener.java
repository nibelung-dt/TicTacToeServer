package com.tarasov.tic_tac_toe.webSocket;

import com.tarasov.tic_tac_toe.auth.UserRepository;
import com.tarasov.tic_tac_toe.data.CellType;
import com.tarasov.tic_tac_toe.data.UserEntity;
import com.tarasov.tic_tac_toe.game.GameStarted;
import com.tarasov.tic_tac_toe.webSocket.events.GameStartedEvent;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import java.util.Optional;


@Component
@RequiredArgsConstructor
public class GamePushListener {
    private static final Logger log = LoggerFactory.getLogger(GamePushListener.class);

    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;


    @EventListener
    public void onGameStarted(GameStarted event) {
        Optional<UserEntity> user1 = userRepository.findById(event.userIdFirst());
        Optional<UserEntity> user2 = userRepository.findById(event.userIdSecond());

        if (user1.isEmpty() || user2.isEmpty()) {
            log.warn("GamePushListener: Game {} not pushed: user not found (from={}, to={})",
                    event.gameId(), event.userIdFirst(), event.userIdSecond());
            return;
        }

        GameStartedEvent payloadUser1 = new GameStartedEvent(event.gameId(), CellType.X);
        GameStartedEvent payloadUser2 = new GameStartedEvent(event.gameId(), CellType.O);

        try {
            messagingTemplate.convertAndSendToUser(
                    user1.get().getUsername(),   // кому
                    "/queue/gameStarted",        // куда (без /user)
                    payloadUser1
            );
            log.info("GamePushListener: Game {} pushed to {}", event.gameId(), user1.get().getUsername());
        } catch (Exception e) {
            log.error("GamePushListener: Failed to push game {} to {}", event.gameId(), user1.get().getUsername(), e);
        }

        try {
            messagingTemplate.convertAndSendToUser(
                    user2.get().getUsername(),   // кому
                    "/queue/gameStarted",        // куда (без /user)
                    payloadUser2
            );
            log.info("GamePushListener: Game {} pushed to {}", event.gameId(), user2.get().getUsername());
        } catch (Exception e) {
            log.error("GamePushListener: Failed to game {} to {}", event.gameId(), user2.get().getUsername(), e);
        }
    }
}
