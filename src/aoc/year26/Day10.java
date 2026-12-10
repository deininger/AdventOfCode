package aoc.year26;

import aoc.util.CharacterGrid;
import aoc.util.Loc;
import aoc.util.PuzzleApp;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class Day10 extends PuzzleApp {
    private final String inputFile;

    public static void main(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: Day10 [input-file]");
        }

        System.out.println("Day 10: Icy Expanse");
        PuzzleApp app = args.length == 1 ? new Day10(args[0]) : new Day10();
        app.run();
    }

    public Day10() {
        this("data/year26/day10");
    }

    public Day10(String inputFile) {
        this.inputFile = inputFile;
    }

    @Override
    public String filename() {
        return inputFile;
    }

    static final char WALL = '#';
    static final char ROBOT = '@';
    static final char SAFE = 'S';

    // The mazes, in input order. Each is a grid of # walls and . paths, with @ robots and S safe spaces.
    final List<CharacterGrid> mazes = new ArrayList<>();

    // The maze currently being read, or null between mazes.
    private CharacterGrid current;

    // Mazes are separated by blank lines: a blank line ends the current maze, and the next line starts a new one.
    @Override
    public void parseLine(String line) {
        if (line.isBlank()) {
            current = null;
            return;
        }
        if (current == null) {
            current = new CharacterGrid();
            mazes.add(current);
        }
        current.addRow(line);
    }

    // Breadth-first search to find the number of steps to the nearest shelter.
    static int movesToShelter(CharacterGrid maze, Loc robot) {
        Map<Loc, Integer> distance = new HashMap<>();
        Queue<Loc> queue = new ArrayDeque<>();
        distance.put(robot, 0);
        queue.add(robot);
        while (!queue.isEmpty()) {
            Loc here = queue.remove();
            if (maze.at(here) == SAFE) return distance.get(here);
            int next = distance.get(here) + 1;
            here.adjacent()
                    .filter(n -> maze.contains(n) && maze.at(n) != WALL && !distance.containsKey(n))
                    .forEach(n -> {
                        distance.put(n, next);
                        queue.add(n);
                    });
        }
        throw new IllegalStateException("The robot at " + robot + " can't reach a shelter");
    }

    // The fewest total moves to put every robot in a shelter.
    static int fewestMoves(CharacterGrid maze) {
        return maze.locateAll(ROBOT).stream().mapToInt(robot -> movesToShelter(maze, robot)).sum();
    }

    final List<Integer> moves = new ArrayList<>();

    // The part 1 answer: every maze's fewest moves multiplied together.
    long productOfMoves() {
        long product = 1;
        for (int m : moves) product = Math.multiplyExact(product, m);
        return product;
    }

    @Override
    public void process() {
        for (CharacterGrid maze : mazes) {
            moves.add(fewestMoves(maze));
        }
    }

    @Override
    public void results() {
        for (int i = 0; i < mazes.size(); i++) {
            CharacterGrid maze = mazes.get(i);
            System.out.println("Maze " + (i + 1) + ": " + maze.locateAll(ROBOT).size() + " robots, fewest moves "
                    + moves.get(i));
        }
        System.out.println("Product of moves: " + productOfMoves());
    }

    @Override
    public void processPartTwo() {
    }

    @Override
    public void resultsPartTwo() {
    }
}
