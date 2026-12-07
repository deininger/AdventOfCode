package aoc.year26;

import aoc.util.Grid;
import aoc.util.Loc;
import aoc.util.Node;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Day06Tests {
    @Test
    void buildsTheGraphFromSmallInput() {
        Day06 day = new Day06("data/year26/day06-small");
        day.parse();

        Map<Integer, List<Integer>> neighbors = new TreeMap<>();
        day.nodes.forEach((id, node) ->
                neighbors.put(id, node.getNeighbors().stream().map(Node::getValue).sorted().toList()));

        // 6 lists only 9 and 8, but "1-4,6" and "5-7,6,2" connect it to 1 and 5 as well
        assertEquals(Map.of(
                1, List.of(3, 4, 6),
                2, List.of(5, 9),
                3, List.of(1, 8),
                4, List.of(1, 9),
                5, List.of(2, 6, 7),
                6, List.of(1, 5, 8, 9),
                7, List.of(5, 8),
                8, List.of(3, 6, 7),
                9, List.of(2, 4, 6)
        ), neighbors);
    }

    @Test
    void findsTheMiddleOfSmallInput() {
        // 4 9 2
        // 1 6 5
        // 3 8 7
        Day06 day = new Day06("data/year26/day06-small");
        day.parse();

        day.process();

        assertEquals(List.of(6), day.middle);
    }

    @Test
    void readsTheKnownCoordinatesForPartTwo() {
        Day06 day = new Day06("data/year26/day06", "data/year26/day06-part2");
        day.parse();

        assertEquals(Map.of(
                1, new Loc(47, 30),
                2, new Loc(29, 59),
                3, new Loc(56, 35)
        ), day.knownCoordinates);
    }

    @Test
    void buildsTheGridFromTheLowestCorner() {
        Day06 day = new Day06("data/year26/day06-small");
        day.parse();

        day.buildGrid();
        Grid<Node<Integer>> grid = day.grid;

        // The Lo Shu square from part 1, turned so corner 2 is at the top-left with its neighbour 5 to the right
        int[][] expected = {
                {2, 5, 7},
                {9, 6, 8},
                {4, 1, 3},
        };
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                assertEquals(expected[row][col], grid.get(row, col).value().getValue(), "row " + row + ", col " + col);
            }
        }
    }

    @Test
    void buildsTheWholeRealGrid() {
        Day06 day = new Day06("data/year26/day06");
        day.parse();

        day.buildGrid();
        Grid<Node<Integer>> grid = day.grid;

        // Every node placed exactly once, and every pair of side-by-side cells actually connected
        Set<Integer> ids = new HashSet<>();
        for (int row = 0; row < grid.height(); row++) {
            for (int col = 0; col < grid.width(); col++) {
                Node<Integer> node = grid.get(row, col).value();
                ids.add(node.getValue());
                if (col + 1 < grid.width()) assertTrue(node.isConnectedTo(grid.get(row, col + 1).value()));
                if (row + 1 < grid.height()) assertTrue(node.isConnectedTo(grid.get(row + 1, col).value()));
            }
        }
        assertEquals(day.nodes.keySet(), ids);
        assertEquals(700, grid.get(20, 20).value().getValue());
    }

    @Test
    void findsNode2026sCoordinates() {
        Day06 day = new Day06();
        day.parse();

        day.processPartTwo();

        // Worked out by hand from the known nodes: x = 60 - row, y = 66 - col in the unrotated grid
        assertEquals("rotated 270 degrees, then flipped", day.orientation);
        assertEquals(new Loc(34, 50), day.target);
    }
}
