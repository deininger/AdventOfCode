package aoc.year26;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day01Tests {
    @Test
    void parsesIntegersAndPreservesDuplicates() {
        Day01 day = new Day01();
        day.parseLine("57");
        day.parseLine("57");

        assertEquals(List.of(57, 57), day.numbers);
    }

    @Test
    void findsTheThreeMostCommonIntegers() {
        Day01 day = new Day01();
        for (int number : List.of(1, 1, 1, 2, 2, 3)) {
            day.parseLine(String.valueOf(number));
        }

        day.process();

        assertEquals(List.of(1, 2, 3), day.mostCommonNumbers);
        assertEquals(List.of(), day.tiedAtTopThreeCutoff);
        assertEquals(BigInteger.valueOf(6), day.productOfMostCommonNumbers);
    }

    @Test
    void ranksFiveIntegersWithTheirOccurrenceCounts() {
        Day01 day = new Day01();
        for (int number : List.of(1, 1, 1, 1, 2, 2, 2, 3, 3, 4, 4, 5)) {
            day.parseLine(String.valueOf(number));
        }

        day.process();

        assertEquals(List.of(
                Map.entry(1, 4L),
                Map.entry(2, 3L),
                Map.entry(3, 2L),
                Map.entry(4, 2L),
                Map.entry(5, 1L)), day.topFiveNumbers);
        assertEquals(List.of(3, 4), day.tiedAtTopThreeCutoff);
        assertEquals(3, day.topThreeTieRank);
    }

    @Test
    void identifiesATieForSecondPlace() {
        Day01 day = new Day01();
        for (int number : List.of(1, 1, 1, 2, 2, 3, 3, 4)) {
            day.parseLine(String.valueOf(number));
        }

        day.process();

        assertEquals(List.of(1, 2, 3), day.mostCommonNumbers);
        assertEquals(List.of(2, 3), day.tiedAtTopThreeCutoff);
        assertEquals(2, day.topThreeTieRank);
        assertEquals(BigInteger.valueOf(6), day.productOfMostCommonNumbers);
    }

    @Test
    void findsThreeLeastCommonIntegersAndTheirProduct() {
        Day01 day = new Day01();
        for (int number : List.of(1, 2, 2, 3, 3, 3, 4, 4, 4, 4)) {
            day.parseLine(String.valueOf(number));
        }

        day.processPartTwo();

        assertEquals(List.of(
                Map.entry(1, 1L),
                Map.entry(2, 2L),
                Map.entry(3, 3L)), day.leastCommonNumbersWithCounts);
        assertEquals(List.of(1, 2, 3), day.leastCommonNumbers);
        assertEquals(BigInteger.valueOf(6), day.productOfLeastCommonNumbers);
    }

    @Test
    void identifiesTieAtTheLeastCommonCutoff() {
        Day01 day = new Day01();
        for (int number : List.of(1, 2, 2, 3, 3, 4, 4, 4, 4)) {
            day.parseLine(String.valueOf(number));
        }

        day.processPartTwo();

        assertEquals(List.of(2, 3), day.tiedAtBottomThreeCutoff);
        assertEquals(2, day.bottomThreeTieRank);
    }
}
