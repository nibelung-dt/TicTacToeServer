package com.tarasov.tic_tac_toe.game;

import com.tarasov.tic_tac_toe.webSocket.events.GameGridChangedEvent;
import com.tarasov.tic_tac_toe.webSocket.events.GamePlayerMadeMoveEvent;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;


@RestController
@RequiredArgsConstructor
public class GameController {
    private static final Logger log = LoggerFactory.getLogger(GameController.class);

    private final GameService gameService;

//    @MessageMapping("/game")
//    @SendTo("/topic/grid")
//    public GamePlayerMadeMoveEvent hello1(HelloMessage message) {
//        return new GamePlayerMadeMoveEvent();
//    }
//
//    @MessageMapping("/game")
//    @SendTo("/topic/grid")
//    public GameGridChangedEvent hello(HelloMessage message) {
//        return new GameGridChangedEvent();
//    }

    //TODO нужен метод POST от игрока, который принял приглашение в игру

//    @PostMapping
//    public GameRequest userAcceptedInvite(UUID inviteId) {   // нужен ли UserResponse from здесь? inviteId уникален, и его достаточно же?
//        gameService.userAcceptedInvite(inviteId);
//
//    }
}