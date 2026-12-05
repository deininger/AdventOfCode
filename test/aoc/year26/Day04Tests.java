package aoc.year26;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day04Tests {
    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "rgbrgbrgbr, 3",  // "rgb" repeated, with the last copy cut short
            "?rv,        2",  // r and v can't share a position, so "vr"
            "o??v???y,   5",  // o, v and y clash at every shorter length
            "??bg?v??,   4",  // b/v clash at 3, g/v at 2
            "??b?????,   1",  // only one known color
            "???,        1",  // nothing known, but a sequence still needs at least one color
    })
    void findsShortestRepeatingSequence(String line, long expected) {
        assertEquals(expected, new Day04().calculate(line));
    }

    @ParameterizedTest(name = "{0}: part 1 = {1}, part 2 = {2}")
    @CsvSource({
            "day04-small,  16, 29",  // part 2: the 40 characters joined together
            "day04-small2, 31, 16",
    })
    void solvesExampleFiles(String file, long total, long wholeFileLength) {
        Day04 day = new Day04("data/year26/" + file);
        day.parse();

        day.process();
        day.processPartTwo();

        assertEquals(total, day.total);
        assertEquals(wholeFileLength, day.wholeFileLength);
    }
}
