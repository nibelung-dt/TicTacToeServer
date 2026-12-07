package com.tarasov.tic_tac_toe.game;

import com.tarasov.tic_tac_toe.data.CellType;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Определяет статус игры после очередного хода.
 * Класс чистый: ни Spring-контекста, ни WebSocket, ни состояния — только доска.
 */
@Component
public class GameStatusHandler {

    /** Восемь выигрышных линий: три строки, три столбца, две диагонали. */
    private static final int[][] LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},   // строки
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},   // столбцы
            {0, 4, 8}, {2, 4, 6}               // диагонали
    };

    /**
     * @param grid           доска после хода — уже с поставленной фигурой
     * @param lastMoveSymbol символ того, кто сделал ход (X или O)
     * @return X_WON / O_WON, если сложилась линия;
     *         DRAW, если линий нет и свободных клеток не осталось;
     *         иначе IN_PROGRESS
     */
    public GameStatus checkStatus(List<CellType> grid, CellType lastMoveSymbol) {
        // Победу проверяем ПЕРВОЙ: последний ход может одновременно
        // закрыть линию и заполнить доску — это победа, а не ничья.
        if (hasLine(grid, lastMoveSymbol)) {
            return lastMoveSymbol == CellType.X ? GameStatus.X_WON : GameStatus.O_WON;
        }

        boolean allCellsFilled = !grid.contains(CellType.EMPTY);
        return allCellsFilled ? GameStatus.DRAW : GameStatus.IN_PROGRESS;
    }

    private static boolean hasLine(List<CellType> grid, CellType symbol) {
        for (int[] line : LINES) {
            if (grid.get(line[0]) == symbol
                    && grid.get(line[1]) == symbol
                    && grid.get(line[2]) == symbol) {
                return true;
            }
        }
        return false;
    }
}
