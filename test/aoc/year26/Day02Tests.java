package aoc.year26;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day02Tests {
    @Test
    void walksEachProgramFromR() {
        Day02 day = new Day02();
        day.parseLine("obbvb");
        day.parseLine("r");

        day.process();

        assertEquals(List.of(16L, 6L), day.distances);
    }

    @Test
    void rearrangesEachProgramForTheLongestWalk() {
        Day02 day = new Day02();
        day.parseLine("obbvb");

        day.processPartTwo();

        // r->v 5, v->b 5, b->b 6, b->b 6, then only "o" is left: b->o 3
        assertEquals(List.of("vbbbo"), day.longestPrograms);
        assertEquals(List.of(25L), day.longestDistances);
    }
}
