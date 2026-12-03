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


   // TODO чем отличается @MessageMapping и @PostMapping ? И что здесь правильнее использовать?
    @MessageMapping("/game/{gameId}/move")
    public void gameMakeMove(
            @DestinationVariable UUID gameId,
            GameMoveRequest req,
            Authentication auth
    ) {
        log.info("GameController: gameMakeMove - gameId = {}, req= {}", gameId, req.cell());
        AuthUser me = (AuthUser) auth.getPrincipal();

        assert me != null; // допустимо ли добавлять такую проверку?
        gameService.makeMove(gameId, req.cell(), me.id());
    }

    @MessageExceptionHandler(GameException.class)
    @SendToUser("/queue/errors")
    public GameErrorEvent onGameError(GameException e) {
        return new GameErrorEvent(e.getMessage());
    }
}