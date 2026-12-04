package com.tarasov.tic_tac_toe.webSocket;

import com.tarasov.tic_tac_toe.data.CellType;
import com.tarasov.tic_tac_toe.game.GameStarted;
import com.tarasov.tic_tac_toe.game.MadeMoveEvent;
import com.tarasov.tic_tac_toe.lobby.PresenceService;
import com.tarasov.tic_tac_toe.webSocket.events.GameMovedEvent;
import com.tarasov.tic_tac_toe.webSocket.events.GameStartedEvent;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class GamePushListener {
    private static final Logger log = LoggerFactory.getLogger(GamePushListener.class);

    private final SimpMessagingTemplate messagingTemplate;
    private final PresenceService presenceService;

    @EventListener
    public void onGameStarted(GameStarted event) {
        GameStartedEvent payloadUser1 = new GameStartedEvent(event.gameState().gameId(), CellType.X);
        GameStartedEvent payloadUser2 = new GameStartedEvent(event.gameState().gameId(), CellType.O);

        try {
            messagingTemplate.convertAndSendToUser(
                    event.gameState().playerXusername(),   // кому
                    "/queue/gameStarted",        // куда (без /user)
                    payloadUser1
            );
            log.info("GamePushListener: Game {} pushed to {}", event.gameState().gameId(), event.gameState().playerXusername());
        } catch (Exception e) {
            log.error("GamePushListener: Failed to push game {} to {}", event.gameState().gameId(), event.gameState().playerXusername(), e);
        }

        try {
            messagingTemplate.convertAndSendToUser(
                    event.gameState().playerOusername(),   // кому
                    "/queue/gameStarted",        // куда (без /user)
                    payloadUser2
            );
            log.info("GamePushListener: Game {} pushed to {}", event.gameState().gameId(), event.gameState().playerOusername());
        } catch (Exception e) {
            log.error("GamePushListener: Failed to game {} to {}", event.gameState().gameId(), event.gameState().playerOusername(), e);
        }
    }

    @EventListener
    public void onMadeMove(MadeMoveEvent event) {
        GameMovedEvent payload = new GameMovedEvent(event.gameState());

        try {
            messagingTemplate.convertAndSendToUser(
                    event.gameState().playerXusername(),   // кому
                    "/queue/madeMove",        // куда (без /user)
                    payload
            );
            if (!presenceService.isOnline(event.gameState().playerXId())) {
                log.info("GamePushListener: onMadeMove: gameId {}, playerXusername = {} is offline",
                        event.gameState().gameId(), event.gameState().playerXusername());
            }
        } catch (Exception e) {
            log.error("GamePushListener: onMadeMove: Failed to push game {} to {}",
                    event.gameState().gameId(), event.gameState().playerXusername(), e);
        }

        try {
            messagingTemplate.convertAndSendToUser(
                    event.gameState().playerOusername(),   // кому
                    "/queue/madeMove",        // куда (без /user)
                    payload
            );
            if (!presenceService.isOnline(event.gameState().playerOId())) {
                log.info("GamePushListener: onMadeMove: gameId {}, playerOusername = {} is offline",
                        event.gameState().gameId(), event.gameState().playerOusername());
            }
        } catch (Exception e) {
            log.error("GamePushListener: onMadeMove: Failed to push game {} to {}",
                    event.gameState().gameId(), event.gameState().playerOusername(), e);
        }
    }
}