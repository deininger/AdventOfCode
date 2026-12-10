package aoc.year26;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day10Tests {
    @Test
    void parsesSmallInput() {
        Day10 day = new Day10("data/year26/day10-small");
        day.parse();

        assertEquals(3, day.mazes.size());
        assertEquals(7, day.mazes.get(0).height());
        assertEquals(19, day.mazes.get(0).width());
        assertEquals(25, day.mazes.get(1).width());
        assertEquals(9, day.mazes.get(2).height());
        assertEquals(3, day.mazes.get(0).locateAll(Day10.ROBOT).size());
        assertEquals(4, day.mazes.get(1).locateAll(Day10.SAFE).size());
    }

    @ParameterizedTest
    @CsvSource({
            "0, 28",
            "1, 36",
            "2, 48"
    })
    void findsTheFewestMovesForEachSmallMaze(int maze, int expected) {
        Day10 day = new Day10("data/year26/day10-small");
        day.parse();

        assertEquals(expected, Day10.fewestMoves(day.mazes.get(maze)));
    }

    @Test
    void multipliesTheMazeResults() {
        Day10 day = new Day10("data/year26/day10-small");
        day.parse();
        day.process();

        assertEquals(28L * 36 * 48, day.productOfMoves());
    }
}
