package aoc.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CountedRangeTests {
    @Test
    void combinesOverlappingRangesByAddingTheirCounts() {
        List<CountedRange> combined = CountedRange.combine(List.of(
                new CountedRange(0, 9, 1),
                new CountedRange(5, 14, 2),
                new CountedRange(15, 19, 3)));

        assertEquals(List.of(
                new CountedRange(0, 4, 1),
                new CountedRange(5, 9, 3),
                new CountedRange(10, 14, 2),
                new CountedRange(15, 19, 3)), combined);
    }

    @Test
    void mergesNeighboursWithTheSameCountAndSortsTheResult() {
        List<CountedRange> combined = CountedRange.combine(List.of(
                new CountedRange(10, 19, 2),
                new CountedRange(0, 9, 2)));

        assertEquals(List.of(new CountedRange(0, 19, 2)), combined);
    }

    @Test
    void leavesGapsAndSkipsEmptyRanges() {
        List<CountedRange> combined = CountedRange.combine(List.of(
                new CountedRange(0, 4, 1),
                new CountedRange(7, 3, 5),
                new CountedRange(10, 14, 1)));

        assertEquals(List.of(new CountedRange(0, 4, 1), new CountedRange(10, 14, 1)), combined);
    }

    @Test
    void reportsSizeAndMembership() {
        CountedRange range = new CountedRange(-2, 2, 7);

        assertEquals(5, range.size());
        assertTrue(range.contains(-2));
        assertTrue(range.contains(2));
        assertFalse(range.contains(3));
        assertEquals(0, new CountedRange(5, 4, 1).size());
    }
}
