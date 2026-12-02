package aoc.year26;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day01Tests {
    @Test
    void parsesIntegersAndPreservesDuplicates() {
        Day01 day = new Day01();
        day.parseLine("57");
        day.parseLine("57");

        assertEquals(List.of(57L, 57L), day.numbers);
    }

    @Test
    void findsTheThreeMostCommonIntegersAndTheirProduct() {
        Day01 day = new Day01();
        for (int number : List.of(1, 1, 1, 1, 2, 2, 2, 4, 4, 5)) {
            day.parseLine(String.valueOf(number));
        }

        day.process();

        assertEquals(List.of(1L, 2L, 4L), day.mostCommonNumbers);
        assertEquals(8, day.productOfMostCommonNumbers);
    }

    @Test
    void findsTheThreeLeastCommonIntegersAndTheirProduct() {
        Day01 day = new Day01();
        for (int number : List.of(1, 2, 2, 3, 3, 3, 4, 4, 4, 4)) {
            day.parseLine(String.valueOf(number));
        }

        day.processPartTwo();

        assertEquals(List.of(1L, 2L, 3L), day.leastCommonNumbers);
        assertEquals(6, day.productOfLeastCommonNumbers);
    }
}
