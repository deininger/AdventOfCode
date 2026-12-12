package aoc.year26;

import aoc.util.CountedRange;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day11Tests {
    @Test
    void parsesSmallInput() {
        Day11 day = new Day11("data/year26/day11-small");
        day.parse();

        assertEquals(12, day.program.size());
        assertEquals(new Day11.Instruction(48, false, '<', 460), day.program.get(0));
        assertEquals(new Day11.Instruction(1538, true, ' ', 0), day.program.get(1));
        assertEquals(new Day11.Instruction(-8, false, '>', 1554), day.program.get(4));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "acc = acc + 5         | 10   | 15",
            "acc = acc + -5        | 10   | 5",
            "acc = 100 - acc       | 10   | 90",
            "acc = acc + 5 if acc < 10 | 9  | 14",
            "acc = acc + 5 if acc < 10 | 10 | 10",
            "acc = 100 - acc if acc > 10 | 11 | 89",
            "acc = 100 - acc if acc > 10 | 10 | 10"
    })
    void executesSingleInstructions(String line, long before, long after) {
        assertEquals(after, Day11.Instruction.parse(line).execute(before));
    }

    @Test
    void runsTheSmallProgram() {
        Day11 day = new Day11("data/year26/day11-small");
        day.parse();

        // Traced by hand: 2026 -> -488 -> 25 -> 3912 -> 861 -> 3904 -> 3545
        assertEquals(3545, Day11.run(day.program, 2026));
    }

    @Test
    void countsTheStartingValuesThatEndAt2026InTheSmallProgram() {
        Day11 day = new Day11("data/year26/day11-small");
        day.parse();

        // Brute force over a range wide enough to hold every answer: the small program's numbers are all in the
        // thousands, so a start further out than this can't get back to 2026.
        long bruteForce = 0;
        for (long start = -100_000; start <= 100_000; start++) {
            if (Day11.run(day.program, start) == 2026) bruteForce++;
        }

        assertEquals(40, bruteForce);
        assertEquals(40, Day11.countStartingValues(day.program, 2026));
    }

    @Test
    void executesAnInstructionOnARange() {
        // Values above 10 get flipped around 50; the rest stay put.
        Day11.Instruction instruction = Day11.Instruction.parse("acc = 100 - acc if acc > 10");

        assertEquals(List.of(new CountedRange(80, 89, 4), new CountedRange(0, 10, 4)),
                instruction.execute(new CountedRange(0, 20, 4)));
    }

    @Test
    void boundsTheStartingValuesBySumOfNumbersAndTarget() {
        Day11 day = new Day11("data/year26/day11-small");
        day.parse();

        // 48 + 1538 + 2109 + 513 + 8 + 3937 + 4773 + 1 + 4765 + 1 + 4769 + 359, plus |2026|
        assertEquals(22821 + 2026, Day11.startBound(day.program, 2026));
    }
}
