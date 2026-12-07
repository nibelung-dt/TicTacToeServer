package com.tarasov.tic_tac_toe.webSocket;

import com.tarasov.tic_tac_toe.data.exceptions.GameException;
import com.tarasov.tic_tac_toe.webSocket.events.GameErrorEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class StompExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(StompExceptionHandler.class);

    @MessageExceptionHandler(GameException.class)
    @SendToUser(destinations = "/queue/errors", broadcast = false)
    public GameErrorEvent onGameError(GameException e) {
        log.info("StompExceptionHandler: onGameError - ошибка во время игры", e);

        return new GameErrorEvent(e.getMessage());
    }

    @MessageExceptionHandler(Exception.class)
    @SendToUser(destinations = "/queue/errors", broadcast = false)
    public GameErrorEvent onUnexpected(Exception e) {
        log.error("StompExceptionHandler: GameErrorEvent - неожиданная ошибка при обработке сообщения", e);

        return new GameErrorEvent("Некорректная команда");
    }
}
