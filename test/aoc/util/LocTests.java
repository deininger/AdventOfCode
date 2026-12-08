package aoc.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LocTests {
    @Test
    void findsTheMidpoint() {
        assertEquals(new Loc(10501, 13717), new Loc(10379, 13888).midpoint(new Loc(10623, 13546)));
        assertEquals(new Loc(0, 0), new Loc(-4, 6).midpoint(new Loc(4, -6)));
    }

    @Test
    void roundsAnOddTotalTowardsZero() {
        assertEquals(new Loc(1, -1), new Loc(0, 0).midpoint(new Loc(3, -3)));
    }
}
