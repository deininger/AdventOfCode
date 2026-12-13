package aoc.util;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.function.Function;

// Dijkstra's shortest paths with long distances, over any graph given as a function from a node to its outgoing
// edges. Nodes can be any type with equals and hashCode; nothing is stored on them, so the same graph can be searched
// from as many starting nodes as needed. Edge weights must not be negative.
public final class Dijkstra {
    private Dijkstra() {
    }

    // An edge to the given node, of the given weight.
    public record Edge<T>(T to, long weight) {
    }

    // The shortest distance from the start to every node it can reach, the start included at 0. Nodes it can't
    // reach are left out.
    public static <T> Map<T, Long> distances(T start, Function<? super T, ? extends Iterable<Edge<T>>> edges) {
        record Entry<T>(T node, long distance) {
        }

        Map<T, Long> dist = new HashMap<>();
        PriorityQueue<Entry<T>> queue = new PriorityQueue<>((a, b) -> Long.compare(a.distance(), b.distance()));
        dist.put(start, 0L);
        queue.add(new Entry<>(start, 0L));
        while (!queue.isEmpty()) {
            Entry<T> current = queue.poll();
            // Skip stale queue entries: the node was reached more cheaply after this one was added.
            if (current.distance() > dist.get(current.node())) continue;
            for (Edge<T> edge : edges.apply(current.node())) {
                long d = current.distance() + edge.weight();
                Long old = dist.get(edge.to());
                if (old == null || d < old) {
                    dist.put(edge.to(), d);
                    queue.add(new Entry<>(edge.to(), d));
                }
            }
        }
        return dist;
    }
}
