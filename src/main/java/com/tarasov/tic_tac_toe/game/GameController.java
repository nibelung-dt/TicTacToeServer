package com.tarasov.tic_tac_toe.game;

import com.tarasov.tic_tac_toe.auth.AuthUser;
import com.tarasov.tic_tac_toe.data.exceptions.GameException;
import com.tarasov.tic_tac_toe.game.dto.GameMoveRequest;
import com.tarasov.tic_tac_toe.webSocket.events.GameErrorEvent;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import java.util.UUID;


@Controller
@RequiredArgsConstructor
public class GameController {
    private static final Logger log = LoggerFactory.getLogger(GameController.class);

    private final GameService gameService;


//    @MessageMapping("/game")
//    @SendTo("/topic/grid")
//    public GameGridChangedEvent hello(HelloMessage message) {
//        return new GameGridChangedEvent();
//    }


    @MessageMapping("/game/{gameId}/move") // ход приходит по STOMP, чтобы обновление ушло обоим игрокам одним каналом
    public void gameMakeMove(
            @DestinationVariable UUID gameId,
            GameMoveRequest req,
            Authentication auth
    ) {
        log.info("GameController: gameMakeMove - gameId = {}, req= {}", gameId, req.cell());
        AuthUser me = (AuthUser) auth.getPrincipal();

        gameService.makeMove(gameId, req.cell(), me.id());
    }

    @MessageExceptionHandler(GameException.class)
    @SendToUser(destinations = "/queue/errors", broadcast = false)
    public GameErrorEvent onGameError(GameException e) {
        return new GameErrorEvent(e.getMessage());
    }
}