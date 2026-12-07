package com.tarasov.tic_tac_toe.game;

import com.tarasov.tic_tac_toe.auth.UserRepository;
import com.tarasov.tic_tac_toe.data.CellType;
import com.tarasov.tic_tac_toe.data.UserEntity;
import com.tarasov.tic_tac_toe.data.exceptions.GameException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.parameters.P;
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
    private final UserRepository userRepository;
    private final GameStatusHandler gameStatusHandler;

    // при выполнении хода будем заменять GameState. Пока так, а потом посмотрим
    private final ConcurrentHashMap<UUID, GameState> games = new ConcurrentHashMap<>();

    @Override
    public void createGame(Long userIdFirst, Long userIdSecond) {

        //TODO перенесес эти строки сюда из GamePushListener
        // нужно ли проверять, существуют ли пользователи? Кажется, что не нужно. Вероятно, мы это проверили при создании инвайта
        Optional<UserEntity> user1 = userRepository.findById(userIdFirst);
        Optional<UserEntity> user2 = userRepository.findById(userIdSecond);

        UUID gameId = randomUUID();

        GameState gameState = new GameState(
                gameId,
                userIdFirst,
                user1.get().getUsername() , //TODO не знаю, как добавить orElseThrow(() -> new GameException("Игрок не найден: " + userIdFirst))
                userIdSecond,
                user2.get().getUsername(),
                List.of(CellType.EMPTY, CellType.EMPTY, CellType.EMPTY,
                        CellType.EMPTY, CellType.EMPTY, CellType.EMPTY,
                        CellType.EMPTY, CellType.EMPTY, CellType.EMPTY),
                CellType.X,
                GameStatus.IN_PROGRESS
        );

        games.put(gameId, gameState);

        eventPublisher.publishEvent(new GameStarted(gameState));
    }


    @Override
    synchronized public void makeMove(
        UUID gameId,
        int cell,
        Long userId
    ) {
        //TODO подумать над оптимизацией
        GameState newState = applyMove(gameId, cell, userId);
        //TODO здесь вызвать специальный метод для проверки, кто победил, а потом решить, какое ивент отправлять?




        eventPublisher.publishEvent(new MadeMoveEvent(newState));
    }

    private GameState applyMove(UUID gameId, int cell, Long userId) {
        GameState currentGameState = games.get(gameId);
        //  games.compute(gameId) //TODO можно применить в будущем для оптимизации

        if (currentGameState == null) throw new GameException("Игра не существует");

        // проверяем, за кого играет userId: за Х или за О
        CellType currentUserSymbol;
        //  if (userId.equals(currentGameState.userIdFirst())) {
        if (userId.equals(currentGameState.playerXId())) {
            currentUserSymbol = CellType.X;
        } else if(userId.equals(currentGameState.playerOId())) {
            currentUserSymbol = CellType.O;
        } else {
            throw new GameException("Вы не участвуете в этой игре");
        }

        if (currentGameState.gameStatus() != GameStatus.IN_PROGRESS
        ) throw new GameException("Игра завершена");
        if (cell < 0 || cell >= 9) throw new GameException("Ячейка невалидна");
        if (currentGameState.grid().get(cell) != CellType.EMPTY) throw new GameException("Ячейка не пуста");

        // CellType currentPlayerSymbol = symbolOf(currentGameState, userId);
        if (currentGameState.nextTurn() != currentUserSymbol) {
            throw new GameException("Сейчас очередь другого игрока");
        }

        // определяем, кто будет ходить следующим
        CellType nextMoveSymbol;
        if (CellType.X == currentUserSymbol) {
            nextMoveSymbol = CellType.O;
        } else {
            nextMoveSymbol = CellType.X;
        }

        List<CellType> newGrid = new ArrayList<>(currentGameState.grid());
        newGrid.set(cell, currentUserSymbol);

        GameStatus newStatus = gameStatusHandler.checkStatus(newGrid, currentUserSymbol);

        GameState newState = new GameState(
                gameId,
                currentGameState.playerXId(),
                currentGameState.playerXusername(),
                currentGameState.playerOId(),
                currentGameState.playerOusername(),
                newGrid.stream().toList(),
                nextMoveSymbol, // актуально только при статусе IN_PROGRESS
                newStatus
        );
        games.put(gameId, newState);

        return newState;
    }

    Optional<GameState> findGame(UUID gameId) {
        return Optional.ofNullable(games.get(gameId));
    }
}