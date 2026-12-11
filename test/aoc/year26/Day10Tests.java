package aoc.year26;

import aoc.util.Direction;
import aoc.util.Loc;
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

    @Test
    void numbersARobotsRegionAndWorksOutItsMoves() {
        Day10 day = new Day10("data/year26/day10-small");
        day.parse();

        // The leftmost robot in the first maze starts at column 1, row 1, with a wall on three sides:
        //   #@#
        //   #.#
        Day10.Region region = Day10.regionsOf(day.mazes.get(0)).getFirst();
        assertEquals(17, region.size());
        assertEquals(new Loc(1, 1), region.squares().get(0));
        assertEquals(0, region.moves()[0][Direction.UP.ordinal()]);    // wall: stays put
        assertEquals(0, region.moves()[0][Direction.LEFT.ordinal()]);  // wall: stays put
        assertEquals(0, region.moves()[0][Direction.RIGHT.ordinal()]); // wall: stays put
        assertEquals(new Loc(1, 2), region.squares().get(region.moves()[0][Direction.DOWN.ordinal()]));
        assertEquals(new Loc(5, 5), region.squares().get(region.shelter()));
        assertEquals(8, region.toShelter()[0]); // DDDDRRRR, as in part 1
        assertEquals(0, region.toShelter()[region.shelter()]);
    }

    @ParameterizedTest
    @CsvSource({
            "0, 21",
            "1, 16",
            "2, 34"
    })
    void findsTheFewestBroadcastsForEachSmallMaze(int maze, int expected) {
        Day10 day = new Day10("data/year26/day10-small");
        day.parse();

        assertEquals(expected, Day10.fewestBroadcasts(day.mazes.get(maze)));
    }
}
