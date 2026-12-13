package aoc.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

public class CharacterGridTests {
    private static CharacterGrid grid(String... rows) {
        CharacterGrid grid = new CharacterGrid();
        for (String row : rows) grid.addRow(row);
        return grid;
    }

    @Test
    void countsStepsAroundWallsAndMarksUnreachableCells() {
        CharacterGrid grid = grid(
                "..#.",
                "#...",
                "..#.");

        assertArrayEquals(new int[][]{
                {0, 1, -1, 5},
                {-1, 2, 3, 4},
                {4, 3, -1, 5}}, grid.stepsFrom(new Loc(0, 0), '.'));
    }

    @Test
    void searchesFromSeveralStartsAtOnceAndIgnoresWallStarts() {
        CharacterGrid grid = grid(
                "...",
                "###",
                "...");

        assertArrayEquals(new int[][]{
                {0, 1, 2},
                {-1, -1, -1},
                {2, 1, 0}}, grid.stepsFrom(List.of(new Loc(0, 0), new Loc(2, 2), new Loc(1, 1)), '.'));
    }
}
