package com.tarasov.tic_tac_toe.game;

import com.tarasov.tic_tac_toe.data.CellType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Юнит-тесты правил окончания игры.
 * Без Spring-контекста: класс под тестом — чистая функция от доски.
 */
class GameStatusHandlerTest {

    private final GameStatusHandler handler = new GameStatusHandler();

    // ---------- победы по строкам ----------

    @Test
    void xWinsWithTopRow() {
        assertStatus(GameStatus.X_WON, CellType.X, "XXX", "OO.", ".O.");
    }

    @Test
    void xWinsWithMiddleRow() {
        assertStatus(GameStatus.X_WON, CellType.X, "O.O", "XXX", "O..");
    }

    @Test
    void xWinsWithBottomRow() {
        assertStatus(GameStatus.X_WON, CellType.X, "OO.", "X.O", "XXX");
    }

    // ---------- победы по столбцам ----------

    @Test
    void xWinsWithLeftColumn() {
        assertStatus(GameStatus.X_WON, CellType.X, "XOO", "X.O", "X..");
    }

    @Test
    void oWinsWithMiddleColumn() {
        assertStatus(GameStatus.O_WON, CellType.O, "XOX", ".O.", "XO.");
    }

    @Test
    void oWinsWithRightColumn() {
        assertStatus(GameStatus.O_WON, CellType.O, "XXO", "..O", "X.O");
    }

    // ---------- победы по диагоналям ----------

    @Test
    void xWinsWithMainDiagonal() {
        assertStatus(GameStatus.X_WON, CellType.X, "XO.", "OX.", ".OX");
    }

    @Test
    void oWinsWithAntiDiagonal() {
        assertStatus(GameStatus.O_WON, CellType.O, "XXO", "XO.", "O..");
    }

    // ---------- ничья ----------

    @Test
    void drawWhenBoardIsFullAndNoLine() {
        assertStatus(GameStatus.DRAW, CellType.X, "XOX", "XOO", "OXX");
    }

    // ---------- игра продолжается ----------

    @Test
    void inProgressWhenBoardIsNotFullAndNoLine() {
        assertStatus(GameStatus.IN_PROGRESS, CellType.X, "XOX", "O..", "...");
    }

    @Test
    void emptyBoardIsInProgress() {
        assertStatus(GameStatus.IN_PROGRESS, CellType.X, "...", "...", "...");
    }

    // ---------- граничные случаи ----------

    /** Победный ход заполняет доску последней клеткой — это победа, а не ничья. */
    @Test
    void winOnLastMoveFillingTheBoardIsNotDraw() {
        assertStatus(GameStatus.X_WON, CellType.X, "XXX", "OOX", "OXO");
    }

    /** Победа засчитывается только тому, кто сходил: чужая линия не даёт победы. */
    @Test
    void reportsOnlyWinOfTheLastMoveSymbol() {
        assertStatus(GameStatus.IN_PROGRESS, CellType.O, "XXX", "OO.", "...");
    }

    private void assertStatus(GameStatus expected, CellType lastMoveSymbol,
                              String row0, String row1, String row2) {
        assertEquals(expected, handler.checkStatus(grid(row0, row1, row2), lastMoveSymbol));
    }

    /** "X" — крестик, "O" — нолик, "." — пустая клетка. Три строки по три символа. */
    private static List<CellType> grid(String row0, String row1, String row2) {
        return (row0 + row1 + row2).chars()
                .mapToObj(c -> switch (c) {
                    case 'X' -> CellType.X;
                    case 'O' -> CellType.O;
                    case '.' -> CellType.EMPTY;
                    default -> throw new IllegalArgumentException("Unexpected cell: " + (char) c);
                })
                .toList();
    }
}
