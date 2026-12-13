package aoc.year26;

import aoc.util.CharacterGrid;
import aoc.util.Loc;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Day12Tests {
    // A plain reference version of the expanded map, built cell by cell, to check Day12's solver against at small
    // numbers of expansions. Day12 itself never builds the map.

    // The side length of the map after the given number of recursive expansions, then the final mundane one.
    // The top-level room's recursive grid always places one level of rooms, so even 0 expansions gives N^2; each
    // expansion multiplies that by N, for N^(expansions + 2). With 19x19 rooms, 8 expansions gives 19^10, about
    // 6.1e12 cells on a side.
    private static long sideSize(Day12 day, int expansions) {
        long n = day.rooms.get(Day12.START).size();
        long side = n * n;
        for (int i = 0; i < expansions; i++) {
            side = Math.multiplyExact(side, n);
        }
        return side;
    }

    // The mundane character at (row, col) of the map after the given number of recursive expansions. Walks down
    // from the top-level room: at each level the map is an N by N arrangement of blocks, and the recursive grid of
    // the current room says which room fills the block the cell is in. That takes expansions + 1 steps, the first
    // through the top-level room itself. At the bottom, the room reached gives the character from its mundane grid.
    private static char cellAt(Day12 day, int expansions, long row, long col) {
        Day12.Room room = day.rooms.get(Day12.START);
        int n = room.size();
        long block = sideSize(day, expansions) / n;
        for (int level = expansions; level >= 0; level--) {
            char next = room.recursive().at((int) (row / block), (int) (col / block));
            room = day.rooms.get(next);
            row %= block;
            col %= block;
            block /= n;
        }
        return room.mundane().at((int) row, (int) col);
    }

    // The whole map after the given number of recursive expansions, built cell by cell. Only for small numbers of
    // expansions: the side grows by a factor of N each time.
    private static CharacterGrid expand(Day12 day, int expansions) {
        long side = sideSize(day, expansions);
        if (side > 10_000) {
            throw new IllegalArgumentException("A " + side + "x" + side + " map is too large to build");
        }
        CharacterGrid map = new CharacterGrid();
        StringBuilder sb = new StringBuilder();
        for (long r = 0; r < side; r++) {
            sb.setLength(0);
            for (long c = 0; c < side; c++) {
                sb.append(cellAt(day, expansions, r, c));
            }
            map.addRow(sb.toString());
        }
        return map;
    }

    @Test
    void parsesSmallInput() {
        Day12 day = new Day12("data/year26/day12-small");
        day.parse();

        assertEquals(List.of('T', 't', '9', '2'), List.copyOf(day.rooms.keySet()));

        Day12.Room t = day.rooms.get('T');
        assertEquals(5, t.size());
        assertEquals(List.of("92tt9", "2929t", "TTt2T", "ttt29", "99t9t"), t.recursive().rows());
        assertEquals(List.of("##.##", "##..#", "..#..", "#...#", "##.##"), t.mundane().rows());

        Day12.Room two = day.rooms.get('2');
        assertEquals("29229", two.recursive().rows().get(4));
        assertEquals("##.##", two.mundane().rows().get(4));
    }

    @Test
    void parsesFullInput() {
        Day12 day = new Day12();
        day.parse();

        assertEquals(36, day.rooms.size());
        assertEquals('m', day.rooms.keySet().iterator().next());
        assertEquals(19, day.rooms.get('m').size());
    }

    @Test
    void expandsTheSmallInputWithNoExpansions() {
        Day12 day = new Day12("data/year26/day12-small");
        day.parse();

        // Each cell of T's recursive grid replaced by that room's mundane grid.
        List<String> expected = """
                ##.####.####.####.####.##
                ###.##..####..###..####.#
                ..#....#....#....#....#..
                #.#####..##..###..###.###
                ##.####.####.####.####.##
                ##.####.####.####.####.##
                #..#####.##..#####.###..#
                ..#....#....#....#....#..
                ##..##.#####..##.####..##
                ##.####.####.####.####.##
                ##.####.####.####.####.##
                ##..###..###..##..####..#
                ..#....#....#....#....#..
                #...##...##..####..##...#
                ##.####.####.####.####.##
                ##.####.####.####.####.##
                ##..###..###..##..#####.#
                ..#....#....#....#....#..
                #..###..###..####..##.###
                ##.####.####.####.####.##
                ##.####.####.####.####.##
                ###.####.###..####.###..#
                ..#....#....#....#....#..
                #.####.####..###.####..##
                ##.####.####.####.####.##
                """.lines().toList();

        assertEquals(25, sideSize(day, 0));
        assertEquals(expected, expand(day, 0).rows());
    }

    @Test
    void expandsTheSmallInputWithOneExpansion() {
        Day12 day = new Day12("data/year26/day12-small");
        day.parse();

        assertEquals(125, sideSize(day, 1));
        List<String> map = expand(day, 1).rows();
        Day12.Room two = day.rooms.get('2');
        Day12.Room nine = day.rooms.get('9');
        for (int r = 0; r < 5; r++) {
            // Top-left: T's top-left cell is 9, whose top-left cell is 9.
            assertEquals(nine.mundane().rows().get(r), map.get(r).substring(0, 5));
            // Next one right: T's top-left cell is 9, whose next cell right is 2.
            assertEquals(two.mundane().rows().get(r), map.get(r).substring(5, 10));
            // Bottom-right: T's bottom-right cell is t, whose bottom-right cell is 9.
            assertEquals(nine.mundane().rows().get(r), map.get(120 + r).substring(120));
        }
    }

    @Test
    void sizesTheFullInputAfterEightExpansions() {
        Day12 day = new Day12();
        day.parse();

        assertEquals(6_131_066_257_801L, sideSize(day, 8)); // 19^10
    }

    // Plain breadth-first search over the whole built map, from every cell on the left edge at once, to the
    // nearest open cell on the right edge.
    private static long bruteForceCrossing(CharacterGrid map) {
        int side = map.height();
        List<Loc> leftEdge = new java.util.ArrayList<>();
        for (int r = 0; r < side; r++) leftEdge.add(new Loc(0, r));
        int[][] steps = map.stepsFrom(leftEdge, '.');
        long best = -1;
        for (int r = 0; r < side; r++) {
            int d = steps[r][side - 1];
            if (d >= 0 && (best < 0 || d < best)) best = d;
        }
        return best;
    }

    @Test
    void crossesTheSmallMapWithNoExpansions() {
        Day12 day = new Day12("data/year26/day12-small");
        day.parse();

        assertEquals(40, day.shortestCrossing(0));
    }

    @ParameterizedTest
    @CsvSource({
            "data/year26/day12-small, 0",
            "data/year26/day12-small, 1",
            "data/year26/day12-small, 2",
            "data/year26/day12-small, 3",
            "data/year26/day12, 0",
            "data/year26/day12, 1",
    })
    void crossingMatchesBruteForce(String file, int expansions) {
        Day12 day = new Day12(file);
        day.parse();

        assertEquals(bruteForceCrossing(expand(day, expansions)), day.shortestCrossing(expansions));
    }

    @Test
    void crossesTheSmallMapWithEightExpansions() {
        Day12 day = new Day12("data/year26/day12-small");
        day.parse();

        assertEquals(19_472_200, day.shortestCrossing(8));
    }

    @Test
    void keepsTheDoorDistancesOfEveryLevel() {
        Day12 day = new Day12("data/year26/day12-small");
        day.parse();

        List<Map<Character, Day12.DoorDistances>> levels = day.doorDistancesByLevel(3);

        assertEquals(4, levels.size());
        long doorsPerSide = 1;
        for (Map<Character, Day12.DoorDistances> level : levels) {
            assertEquals(day.rooms.keySet(), level.keySet());
            for (Day12.DoorDistances room : level.values()) {
                // At most 4 live doors per room, each numbered within its side of the room at this level.
                assertTrue(room.distances().size() <= 4);
                for (Day12.Door door : room.distances().keySet()) {
                    assertTrue(door.index() >= 0 && door.index() < doorsPerSide, door.toString());
                }
            }
            doorsPerSide *= 5;
        }
        // Level 1 of T is the map with no expansions: 40 steps across, from its W door at row 12 to its E door at
        // row 12, both in the third block down (index 2 of 5 doors per side).
        assertEquals(40L, levels.get(1).get('T').distances()
                .get(new Day12.Door(Day12.Side.W, 2)).get(new Day12.Door(Day12.Side.E, 2)));
    }
}
