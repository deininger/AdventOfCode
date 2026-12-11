package aoc.util;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AStarTests {
    private static CharacterGrid maze(String... rows) {
        CharacterGrid grid = new CharacterGrid();
        for (String row : rows) grid.addRow(row);
        return grid;
    }

    private static final CharacterGrid MAZE = maze(
            "#########",
            "#S..#...#",
            "#.#.#.#.#",
            "#.#...#.#",
            "#.#####.#",
            "#......E#",
            "#########");

    private static List<Loc> open(CharacterGrid grid, Loc loc) {
        return loc.adjacent().filter(n -> grid.contains(n) && grid.at(n) != '#').toList();
    }

    @Test
    void findsTheShortestPathThroughAMaze() {
        Loc start = MAZE.locate('S');
        Loc end = MAZE.locate('E');

        AStar.Result<Loc> result = AStar.search(start, end::equals, loc -> open(MAZE, loc), loc -> loc.manhattanDistance(end));

        int expected = MazeSolver.solveWithBreadthFirstSearch(start, end, l -> MAZE.contains(l) && MAZE.at(l) != '#').totalDistance();
        assertEquals(expected, result.cost());
        assertEquals(start, result.path().getFirst());
        assertEquals(end, result.path().getLast());
        assertEquals(result.cost() + 1, result.path().size());
    }

    @Test
    void aZeroEstimateGetsTheSameAnswerTheSlowWay() {
        Loc start = MAZE.locate('S');
        Loc end = MAZE.locate('E');

        AStar.Result<Loc> guided = AStar.search(start, end::equals, loc -> open(MAZE, loc), loc -> loc.manhattanDistance(end));
        AStar.Result<Loc> blind = AStar.search(start, end::equals, loc -> open(MAZE, loc), loc -> 0);

        assertEquals(guided.cost(), blind.cost());
        assertTrue(guided.expanded() <= blind.expanded());
    }

    @Test
    void takesTheCheapestRouteNotTheShortest() {
        // A -> D directly costs 10; A -> B -> C -> D costs 1 + 2 + 3 = 6.
        Map<String, List<AStar.Step<String>>> graph = Map.of(
                "A", List.of(new AStar.Step<>("D", 10), new AStar.Step<>("B", 1)),
                "B", List.of(new AStar.Step<>("C", 2)),
                "C", List.of(new AStar.Step<>("D", 3)),
                "D", List.of());

        AStar.Result<String> result = AStar.searchWeighted("A", "D"::equals, graph::get, s -> 0);

        assertEquals(6, result.cost());
        assertEquals(List.of("A", "B", "C", "D"), result.path());
    }

    @Test
    void returnsNullWhenTheGoalCantBeReached() {
        CharacterGrid walledOff = maze(
                "#####",
                "#S#E#",
                "#####");
        Loc end = walledOff.locate('E');

        assertNull(AStar.search(walledOff.locate('S'), end::equals, loc -> open(walledOff, loc), loc -> 0));
    }
}
