package aoc.util;

import aoc.util.Dijkstra.Edge;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DijkstraTests {
    // A -> B costs 1, A -> C costs 5, B -> C costs 2, C -> D costs 1. E is not reachable from A.
    private static final Map<String, List<Edge<String>>> GRAPH = Map.of(
            "A", List.of(new Edge<>("B", 1), new Edge<>("C", 5)),
            "B", List.of(new Edge<>("C", 2)),
            "C", List.of(new Edge<>("D", 1)),
            "E", List.of(new Edge<>("A", 1)));

    @Test
    void findsShortestDistancesAndLeavesOutUnreachableNodes() {
        Map<String, Long> dist = Dijkstra.distances("A", n -> GRAPH.getOrDefault(n, List.of()));

        assertEquals(Map.of("A", 0L, "B", 1L, "C", 3L, "D", 4L), dist);
    }

    @Test
    void canSearchTheSameGraphFromAnotherStart() {
        Dijkstra.distances("A", n -> GRAPH.getOrDefault(n, List.of()));
        Map<String, Long> dist = Dijkstra.distances("B", n -> GRAPH.getOrDefault(n, List.of()));

        assertEquals(Map.of("B", 0L, "C", 2L, "D", 3L), dist);
    }

    @Test
    void handlesDistancesBeyondIntRange() {
        long big = 3_000_000_000L;
        Map<String, List<Edge<String>>> graph = Map.of(
                "A", List.of(new Edge<>("B", big)),
                "B", List.of(new Edge<>("C", big)));

        assertEquals(2 * big, Dijkstra.distances("A", n -> graph.getOrDefault(n, List.of())).get("C"));
    }
}
