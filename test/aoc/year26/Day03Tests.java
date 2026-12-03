package aoc.year26;

import aoc.util.Loc;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day03Tests {
    @Test
    void parsesSmallInputIntoForestGrid() {
        Day03 day = new Day03("data/year26/day03-small");
        day.parse();

        assertEquals(5, day.forest.height());
        assertEquals(5, day.forest.width());
        assertEquals(Set.of(new Loc(0, 0), new Loc(4, 0), new Loc(0, 4), new Loc(4, 4)),
                day.forest.locateAll('#'));
    }

    @Test
    void ignoresRectanglesAndCountsNestedSquares() {
        Day03 day = new Day03();
        day.parseLine("#.##.#");
        day.parseLine("......");
        day.parseLine("#.##.#");
        day.parseLine("......");
        day.parseLine("......");
        day.parseLine("#....#");

        day.process();

        // Squares (top-left col/row, side): (0,0,2), (3,0,2), (0,0,5).
        // Rows 0 and 2 also form rectangles (e.g. cols 0 and 3, 3 wide by 2 tall) that must not count.
        assertEquals(3, day.squareCount);
    }

    // Full grids check by formula. In an n x n grid of trees, every square fits snugly in an unrotated
    // bounding box of side s, which holds s squares (itself plus s - 1 tilted) and fits (n - s)^2 times.
    //   small10 (5x5): part 1 = 16 + 9 + 4 + 1 = 30, part 2 = 1*16 + 2*9 + 3*4 + 4*1 = 50
    //   small16 (7x7): part 1 = 36 + 25 + 16 + 9 + 4 + 1 = 91, part 2 = 6 + 20 + 36 + 48 + 50 + 36 = 196
    @ParameterizedTest(name = "{0}: part 1 = {1}, part 2 = {2}")
    @CsvSource({
            "day03-small,           1,   1",
            "day03-small2,          1,   1",
            "day03-small3,          1,   1",
            "day03-small4,          1,   5",
            "day03-small5,          2,   2",
            "day03-small6,          2,   2",
            "day03-small7,          2,   4",
            "day03-small8,          2,   3",
            "day03-small9,          5,   6",
            "day03-small10,        30,  50",
            "day03-small11-rotated, 0,   1",
            "day03-small12-rotated, 0,   1",
            "day03-small13-rotated, 0,   1",
            "day03-small14-rotated, 5,   6",
            "day03-small15-rotated, 0,   6",
            "day03-small16-rotated, 91, 196",
    })
    void countsSquaresInExampleFiles(String file, long squares, long allSquares) {
        Day03 day = new Day03("data/year26/" + file);
        day.parse();

        day.process();
        day.processPartTwo();

        assertEquals(squares, day.squareCount);
        assertEquals(allSquares, day.allSquareCount);
    }
}
