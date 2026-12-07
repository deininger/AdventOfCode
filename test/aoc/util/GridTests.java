package aoc.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GridTests {
    // 1 2 3
    // 4 5 6
    private static Grid<Integer> twoByThree() {
        Grid<Integer> grid = new Grid<>(2, 3);
        int value = 1;
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 3; col++) {
                grid.set(row, col, value++);
            }
        }
        return grid;
    }

    @Test
    void rotatesClockwise() {
        Grid<Integer> rotated = twoByThree().rotate();

        assertEquals(3, rotated.height());
        assertEquals(2, rotated.width());
        assertEquals("""
                4\t1\t
                5\t2\t
                6\t3\t
                """, rotated.toString());
    }

    @Test
    void fourRotationsGetBackToTheStart() {
        Grid<Integer> grid = twoByThree();

        assertEquals(grid.toString(), grid.rotate().rotate().rotate().rotate().toString());
    }

    @Test
    void flipsLeftToRight() {
        Grid<Integer> flipped = twoByThree().flip();

        assertEquals("""
                3\t2\t1\t
                6\t5\t4\t
                """, flipped.toString());
    }
}
