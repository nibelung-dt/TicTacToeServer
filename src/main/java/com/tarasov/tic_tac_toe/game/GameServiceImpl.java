package com.tarasov.tic_tac_toe.game;

import com.tarasov.tic_tac_toe.data.CellType;
import com.tarasov.tic_tac_toe.data.exceptions.GameException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import static java.util.UUID.randomUUID;


@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {

    private final ApplicationEventPublisher eventPublisher;

    // при выполнении хода будем заменять GameState. Пока так, а потом посмотрим
    private final ConcurrentHashMap<UUID, GameState> games = new ConcurrentHashMap<>();

    @Override
    public void createGame(Long userIdFirst, Long userIdSecond) {
        UUID gameId = randomUUID();

        games.put(gameId, new GameState(
                gameId,
                userIdFirst,
                userIdSecond,
                List.of(CellType.EMPTY, CellType.EMPTY, CellType.EMPTY,
                        CellType.EMPTY, CellType.EMPTY, CellType.EMPTY,
                        CellType.EMPTY, CellType.EMPTY, CellType.EMPTY),
                true,
                GameStatus.IN_PROGRESS
        ));

        eventPublisher.publishEvent(new GameStarted(gameId, userIdFirst, userIdSecond));
    }


    @Override
    synchronized public void makeMove(
        UUID gameId,
        int cell,
        Long userId
    ) {
        //TODO подумать над оптимизацией
        GameState newState = applyMove(gameId, cell, userId);
        eventPublisher.publishEvent(new MadeMoveEvent(newState)); //это сообщение MadeMoveEvent получит GamePushListener и отправит ивент GamePlayerMadeMoveEvent
    }

    private GameState applyMove(UUID gameId, int cell, Long userId) {
        GameState currentGameState = games.get(gameId);
        //  games.compute(gameId) //TODO можно применить в будущем для оптимизации

        if (currentGameState == null) throw new GameException("Игра не существует");

        // проверяем, за кого играет userId: за Х или за О
        CellType currentUserSymbol;
        if (userId.equals(currentGameState.userIdFirst())) {
            currentUserSymbol = CellType.X;
        } else if(userId.equals(currentGameState.userIdSecond())) {
            currentUserSymbol = CellType.O;
        } else {
            throw new GameException("Вы не участвуете в этой игре");
        }

        if (currentGameState.gameStatus() != GameStatus.IN_PROGRESS
        ) throw new GameException("Игра завершена");
        if (cell < 0 || cell > 9) throw new GameException("Ячейка невалидна");
        if (currentGameState.grid().get(cell) != CellType.EMPTY) throw new GameException("Ячейка не пуста");

        CellType nextMoveSymbol = currentGameState.isNextMoveByUserIdFirst() ? CellType.X : CellType.O;
        if (currentUserSymbol != nextMoveSymbol) throw new GameException("Сейчас очередь другого игрока");

        List<CellType> newGrid = new ArrayList<>(currentGameState.grid());
        newGrid.set(cell, currentUserSymbol);

        GameState newState = new GameState(
                gameId,
                currentGameState.userIdFirst(),
                currentGameState.userIdSecond(),
                newGrid.stream().toList(),
                !currentGameState.isNextMoveByUserIdFirst(), // если предыдущий ход сделал первый пользователь, то следующий сделает второй
                currentGameState.gameStatus()
        );
        games.put(gameId, newState);

        return newState;
    }

    Optional<GameState> findGame(UUID gameId) {
        return Optional.ofNullable(games.get(gameId));
    }
}
