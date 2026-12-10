package aoc.year26;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Day09Tests {
    @Test
    void parsesTinyInput() {
        Day09 day = new Day09("data/year26/day09-tiny");
        day.parse();

        assertEquals(3, day.board.height());
        assertEquals(3, day.board.width());
        assertEquals('F', day.board.at(0, 0));
        assertEquals('#', day.board.at(1, 1));
        assertEquals('J', day.board.at(2, 2));
    }

    @Test
    void repairsWhatTheNeighboursDecide() {
        Day09 day = new Day09("data/year26/day09-small");
        day.parse();

        assertEquals(13, day.repair());
        assertEquals("""
                F-7#F7
                L.....
                F..JF.
                L..7..
                F.....
                L-J#LJ
                """, day.board.toString());
    }

    @Test
    void positionFactorGrowsByOnePerRowAndAThousandPerColumn() {
        assertEquals(1, Day09.positionFactor(0, 0));
        assertEquals(2026, Day09.positionFactor(25, 2));
    }

    @Test
    void printTimeWeightsEachTraceByItsPosition() {
        Day09 day = new Day09("data/year26/day09-tiny");
        day.parse();
        day.process();

        // F-7 / |#| / L-J: column 0 is F | L, column 1 is - -, column 2 is 7 | J
        long expected = 5 * 1 + 2 * 2 + 11 * 3
                + 3 * 1001 + 3 * 1003
                + 7 * 2001 + 2 * 2002 + 13 * 2003;
        assertEquals(expected, day.printTime);
    }

    @ParameterizedTest
    @CsvSource({
            "day09-tiny, 50104",
            "day09-small, 290521",
            "day09-larger, 1853455"
    })
    void findsThePrintTime(String file, long expected) {
        Day09 day = new Day09("data/year26/" + file);
        day.parse();
        day.process();

        assertEquals(expected, day.printTime);
    }

    @ParameterizedTest
    @CsvSource({
            "day09-tiny, 50104",
            "day09-small, 662985",
            "day09-larger, 2663193"
    })
    void findsThePrintTimeOfTheFilledInCircuit(String file, long expected) {
        Day09 day = new Day09("data/year26/" + file);
        day.parse();
        day.process();
        day.processPartTwo();

        assertEquals(expected, day.printTimeTwo);
        assertTrue(day.board.locateAll(Day09.DAMAGED).isEmpty());
    }
}
