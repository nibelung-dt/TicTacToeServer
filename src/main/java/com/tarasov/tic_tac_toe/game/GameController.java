package com.tarasov.tic_tac_toe.game;

import com.tarasov.tic_tac_toe.webSocket.events.GameGridChangedEvent;
import com.tarasov.tic_tac_toe.webSocket.events.GamePlayerMadeMoveEvent;
import com.tarasov.tic_tac_toe.webSocket.events.HelloMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
public class GameController {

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
}