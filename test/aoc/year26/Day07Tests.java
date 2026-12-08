package aoc.year26;

import aoc.util.Fraction;
import aoc.util.Loc;
import aoc.year26.Day07.At;
import aoc.year26.Day07.Between;
import aoc.year26.Day07.Offset;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class Day07Tests {
    @Test
    void parsesAllThreeKindsOfClue() {
        Day07 day = new Day07("data/year26/day07-small");
        day.parse();

        assertEquals(Map.of(
                "A", List.of(new At(new Loc(10606, 13707))),
                "B", List.of(new Offset(17, -161, "A")),
                "C", List.of(new Offset(-91, 60, "D")),
                "E", List.of(new At(new Loc(10379, 13888))),
                "G", List.of(new Offset(0, 0, "H")),
                "SHOVEL", List.of(new Between("F", "C")),
                "F", List.of(new At(new Loc(9960, 13817))),
                "D", List.of(new Between("E", "B"))
        ), day.clues);
    }

    @Test
    void locatesTheShovelInSmallInput() {
        Day07 day = new Day07("data/year26/day07-small");
        day.parse();

        day.process();

        // B = A + (17,-161) = (10623,13546); D = midpoint of E and B = (10501,13717);
        // C = D + (-91,60) = (10410,13777); SHOVEL = midpoint of F and C = (10185,13797)
        assertEquals(new Loc(10185, 13797), day.shovel);
        // G depends on H, which has no clue at all, but nothing leads from SHOVEL to G
        assertEquals(Map.of(
                "A", new Loc(10606, 13707),
                "B", new Loc(10623, 13546),
                "C", new Loc(10410, 13777),
                "D", new Loc(10501, 13717),
                "E", new Loc(10379, 13888),
                "F", new Loc(9960, 13817),
                "SHOVEL", new Loc(10185, 13797)
        ), day.located);
    }

    @Test
    void skipsCluesThatLeadNowhere() {
        Day07 day = new Day07();
        day.parseLine("X is +1,+1 from NOBODY");    // NOBODY has no clue
        day.parseLine("X is between X and Y");      // X depends on itself
        day.parseLine("Y is -1,-1 from X");         // loops back to X, which is still being worked out
        day.parseLine("Y is at 10,20");
        day.parseLine("X is +5,+0 from Y");         // the only clue for X that works

        assertEquals(new Loc(15, 20), day.locate("X"));
        assertNull(day.locate("NOBODY"));
    }

    @Test
    void solvesEverythingReachableInSmallInput() {
        Day07 day = new Day07("data/year26/day07-small");
        day.parse();

        day.solveAll();

        // The same seven names part 1 locates; G and H are only tied to each other, so neither can be placed
        assertEquals(Map.of(
                "A", new Loc(10606, 13707),
                "B", new Loc(10623, 13546),
                "C", new Loc(10410, 13777),
                "D", new Loc(10501, 13717),
                "E", new Loc(10379, 13888),
                "F", new Loc(9960, 13817),
                "SHOVEL", new Loc(10185, 13797)
        ), day.solved);
    }

    @Test
    void usesCluesInBothDirections() {
        Day07 day = new Day07();
        day.parseLine("M is at 10,10");
        day.parseLine("M is between P and Q");   // gives Q once P is known
        day.parseLine("M is +2,-4 from P");       // gives P from M

        day.solveAll();

        assertEquals(new Loc(8, 14), day.solved.get("P"));
        assertEquals(new Loc(12, 6), day.solved.get("Q"));
    }

    @Test
    void solvingEverythingAgreesWithPartOne() {
        Day07 day = new Day07();
        day.parse();

        day.process();
        day.solveAll();

        assertEquals(278, day.solved.size());
        day.located.forEach((name, location) -> assertEquals(location, day.solved.get(name), name));
    }

    @Test
    void keepsOnlyCluesWithUnsolvedNames() {
        Day07 day = new Day07("data/year26/day07-small");
        day.parse();

        day.solveAll();

        // Every clue except G's is fully used up
        assertEquals(List.of(new Day07.NamedClue("G", new Offset(0, 0, "H"))), day.unsolvedClues());
    }

    private static Equation equationFor(String line) {
        Day07 day = new Day07();
        day.parseLine(line);
        String name = day.clues.keySet().iterator().next();
        return Equation.of(new Day07.NamedClue(name, day.clues.get(name).getFirst()));
    }

    @Test
    void turnsEachKindOfClueIntoAnEquation() {
        assertEquals("N = (10, 20)", equationFor("N is at 10,20").toString());
        assertEquals("-F + N = (5, -3)", equationFor("N is +5,-3 from F").toString());
        assertEquals("-A - B + 2N = (0, 0)", equationFor("N is between A and B").toString());
        // N appears twice, so its coefficients combine: 2N - N - B = 0 is N - B = 0
        assertEquals("-B + N = (0, 0)", equationFor("N is between N and B").toString());
    }

    @Test
    void fillsInSolvedNames() {
        Equation between = equationFor("N is between A and B");

        // A is at (100, 40): 2N - (100, 40) - B = 0, so 2N - B = (100, 40)
        assertEquals("-B + 2N = (100, 40)", between.substitute(Map.of("A", new Loc(100, 40))).toString());
        // With A and B both known, only N is left: 2N = A + B
        assertEquals("2N = (110, 60)",
                between.substitute(Map.of("A", new Loc(100, 40), "B", new Loc(10, 20))).toString());
    }

    @Test
    void pivotsOnANameByDividingThroughByItsCoefficient() {
        // X's clue: 2X - HVVBM - QDTF = 0, so X = 1/2 HVVBM + 1/2 QDTF
        assertEquals("-1/2HVVBM - 1/2QDTF + X = (0, 0)",
                equationFor("X is between HVVBM and QDTF").pivotOn("X").toString());
        // Pivoting on a name with coefficient -1 flips every sign
        assertEquals("F - N = (-5, 3)", equationFor("N is +5,-3 from F").pivotOn("F").toString());
    }

    @Test
    void eliminatesAPivotFromAnotherEquation() {
        // The example from our discussion, after C = (10, 0) is filled in:
        //   C is between A and B:  A + B = (20, 0)
        //   B is +4,+0 from A:    -A + B = (4, 0)
        Equation sum = new Equation(new TreeMap<>(Map.of("A", Fraction.ONE, "B", Fraction.ONE)),
                Fraction.of(20), Fraction.ZERO);
        Equation difference = new Equation(new TreeMap<>(Map.of("A", Fraction.of(-1), "B", Fraction.ONE)),
                Fraction.of(4), Fraction.ZERO);

        // Pivot on A in the first, and remove A from the second: -A + B - (-1)(A + B) = 2B
        Equation pivotA = sum.pivotOn("A");
        Equation onlyB = difference.eliminate("A", pivotA);
        assertEquals("2B = (24, 0)", onlyB.toString());

        // Pivot on B, and remove B from the first equation: that solves both
        Equation pivotB = onlyB.pivotOn("B");
        assertEquals("B = (12, 0)", pivotB.toString());
        assertEquals("A = (8, 0)", pivotA.eliminate("B", pivotB).toString());

        // An equation without the pivot is left alone
        assertEquals(pivotB, pivotB.eliminate("A", pivotA));
    }

    @Test
    void eliminationSolvesWhatNoSingleClueCan() {
        Day07 day = new Day07();
        day.parseLine("C is at 10,0");
        day.parseLine("C is between A and B");
        day.parseLine("B is +4,+0 from A");
        day.parseLine("D is +1,+1 from E");     // D and E are only tied to each other: never solvable

        day.solveAll();
        assertEquals(Set.of("C"), day.solved.keySet());

        assertEquals(Map.of("A", new Loc(8, 0), "B", new Loc(12, 0)), Day07.eliminateAll(day.unsolvedEquations()));
    }

    @Test
    void findsTheBarrelUnderTheX() {
        Day07 day = new Day07();
        day.parse();

        day.processPartTwo();

        // 278 names from solving one clue at a time, 318 more from elimination
        assertEquals(907, day.allNames().size());
        assertEquals(596, day.solved.size());
        assertEquals(new Loc(14259, 14236), day.barrel);
    }
}
