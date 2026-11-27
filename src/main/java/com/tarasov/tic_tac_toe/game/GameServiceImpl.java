package com.tarasov.tic_tac_toe.game;

import com.tarasov.tic_tac_toe.data.CellType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import java.util.List;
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
                GameStatus.STARTED
        ));

        eventPublisher.publishEvent(new GameStarted(gameId, userIdFirst, userIdSecond));
    }

//    Optional<GameState> findGame(UUID gameId) {
//        return Optional(games.get(gameId)); //TODO не понимаю, как вернуть
//    }
}
