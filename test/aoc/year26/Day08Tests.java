package aoc.year26;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day08Tests {
    @Test
    void parsesSmallInput() {
        Day08 day = new Day08("data/year26/day08-small");
        day.parse();

        assertEquals("abcde", day.seed);
        assertEquals(60, day.start);
        assertEquals(8, day.length);
    }

    @Test
    void growsByReversingTheStepLettersFromTheStepthLetter() {
        StringBuilder text = new StringBuilder("abcde");
        Day08.grow(text, 1);
        assertEquals("abcdea", text.toString());
        Day08.grow(text, 2);
        assertEquals("abcdeacb", text.toString());
        Day08.grow(text, 3);
        assertEquals("abcdeacbedc", text.toString());
    }

    @Test
    void extractsThePasswordFromSmallInput() {
        Day08 day = new Day08("data/year26/day08-small");
        day.parse();
        day.process();

        assertEquals("dceacbed", day.password);
    }

    @Test
    void letterAtMatchesTheGrownString() {
        String grown = Day08.growTo("abcde", 2000);
        for (int i = 0; i < grown.length(); i++) {
            assertEquals(grown.charAt(i), Day08.letterAt("abcde", i), "letter " + i);
        }
    }

    @Test
    void passwordAtMatchesPartOne() {
        assertEquals("dceacbed", Day08.passwordAt("abcde", 60, 8));
        assertEquals("nscnkhscmqkhsjsc", Day08.passwordAt("mjncshkq", 1405, 16));
    }

    @Test
    void findsThePartTwoPasswordInSmallInput() {
        Day08 day = new Day08("data/year26/day08-small");
        day.parse();
        day.processPartTwo();

        assertEquals("edebcaac", day.passwordTwo);
    }
}
