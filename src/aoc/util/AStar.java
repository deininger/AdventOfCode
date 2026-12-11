package aoc.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/*
 * A* search: finds the cheapest path from a start state to any goal state.
 *
 * It works like Dijkstra's algorithm, always expanding the most promising state next, except that "most promising"
 * means lowest (cost so far + estimate of the cost still to go) rather than lowest cost so far. A good estimate steers
 * the search straight at the goal instead of spreading out in every direction.
 *
 * The estimate must never be more than the true remaining cost, or the answer may not be the cheapest. An estimate of
 * 0 everywhere is always safe, and turns this back into Dijkstra's algorithm. The estimate can return UNREACHABLE for
 * a state that can't lead to a goal at all, and the search drops it.
 *
 * States are used as map keys, so they need equals() and hashCode() (records and Locs are fine; arrays are not).
 */
public class AStar {
    public static final int UNREACHABLE = Integer.MAX_VALUE;

    // One move to a next state, and what it costs.
    public record Step<S>(S state, int cost) {}

    // The cheapest cost found, the states along the way (start first, goal last), and how many states the search
    // expanded getting there, which shows how well the estimate is working.
    public record Result<S>(int cost, List<S> path, int expanded) {}

    // A state waiting in the queue, with its cost so far and its priority (cost so far + estimate).
    private record Entry<S>(S state, int cost, int priority) {}

    // Searches where every move costs 1. Returns null if no goal can be reached.
    public static <S> Result<S> search(S start, Predicate<S> isGoal, Function<S, List<S>> nextStates,
                                       ToIntFunction<S> estimate) {
        return searchWeighted(start, isGoal,
                state -> nextStates.apply(state).stream().map(next -> new Step<>(next, 1)).toList(),
                estimate);
    }

    // Searches where each move has its own cost (which mustn't be negative). Returns null if no goal can be reached.
    public static <S> Result<S> searchWeighted(S start, Predicate<S> isGoal, Function<S, List<Step<S>>> steps,
                                               ToIntFunction<S> estimate) {
        // Lowest priority first; between equal priorities, the one further along first, which tends to reach the
        // goal sooner.
        PriorityQueue<Entry<S>> queue = new PriorityQueue<>(
                Comparator.comparingInt((Entry<S> e) -> e.priority).thenComparing(e -> -e.cost));
        Map<S, Integer> bestCost = new HashMap<>(); // cheapest cost found so far to reach each state
        Map<S, S> cameFrom = new HashMap<>();       // the state before it on that cheapest path

        int startEstimate = estimate.applyAsInt(start);
        if (startEstimate == UNREACHABLE) return null;
        bestCost.put(start, 0);
        queue.add(new Entry<>(start, 0, startEstimate));

        int expanded = 0;
        while (!queue.isEmpty()) {
            Entry<S> entry = queue.remove();
            S state = entry.state;
            if (entry.cost > bestCost.get(state)) continue; // a cheaper way here was found after this was queued
            expanded++;

            if (isGoal.test(state)) return new Result<>(entry.cost, pathTo(state, cameFrom), expanded);

            for (Step<S> step : steps.apply(state)) {
                int cost = entry.cost + step.cost();
                if (cost >= bestCost.getOrDefault(step.state(), Integer.MAX_VALUE)) continue; // not an improvement
                int remaining = estimate.applyAsInt(step.state());
                if (remaining == UNREACHABLE) continue;
                bestCost.put(step.state(), cost);
                cameFrom.put(step.state(), state);
                queue.add(new Entry<>(step.state(), cost, cost + remaining));
            }
        }
        return null;
    }

    // Follows cameFrom back from the goal to the start, then reverses it.
    private static <S> List<S> pathTo(S goal, Map<S, S> cameFrom) {
        List<S> path = new ArrayList<>();
        for (S state = goal; state != null; state = cameFrom.get(state)) {
            path.add(state);
        }
        return path.reversed();
    }
}
