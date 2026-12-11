package aoc.year26;

import aoc.util.AStar;
import aoc.util.CharacterGrid;
import aoc.util.Direction;
import aoc.util.Loc;
import aoc.util.PuzzleApp;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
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

    // Part 2: one robot's walled-off area, with its squares numbered so a robot's position is just an int.
    //   squares: the squares, by number. Square 0 is where the robot starts.
    //   moves:   moves[square][direction] is the square a command in that direction takes the robot to. Bumping into a
    //            wall means it stays where it is.
    //   shelter: the number of the region's one shelter.
    //   toShelter: toShelter[square] is the fewest moves from that square to the shelter.
    record Region(List<Loc> squares, int[][] moves, int shelter, int[] toShelter) {
        int size() {
            return squares.size();
        }
    }

    // Breadth-first search outward from the shelter: how far every square in the region is from it. Moves work the
    // same in both directions, so this is also the distance from each square to the shelter.
    static int[] distancesToShelter(int[][] moves, int shelter) {
        int[] distance = new int[moves.length];
        Arrays.fill(distance, -1);
        distance[shelter] = 0;
        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(shelter);
        while (!queue.isEmpty()) {
            int square = queue.remove();
            for (int next : moves[square]) {
                if (distance[next] < 0) {
                    distance[next] = distance[square] + 1;
                    queue.add(next);
                }
            }
        }
        return distance;
    }

    // Numbers every square the robot can reach (breadth-first, starting with its own square), then works out where
    // each command takes it from each square.
    static Region regionOf(CharacterGrid maze, Loc robot) {
        List<Loc> squares = new ArrayList<>();
        Map<Loc, Integer> number = new HashMap<>();
        Queue<Loc> queue = new ArrayDeque<>();
        number.put(robot, 0);
        squares.add(robot);
        queue.add(robot);
        while (!queue.isEmpty()) {
            queue.remove().adjacent()
                    .filter(n -> maze.contains(n) && maze.at(n) != WALL && !number.containsKey(n))
                    .forEach(n -> {
                        number.put(n, squares.size());
                        squares.add(n);
                        queue.add(n);
                    });
        }

        int[][] moves = new int[squares.size()][Direction.values().length];
        int shelter = -1;
        for (int square = 0; square < squares.size(); square++) {
            Loc here = squares.get(square);
            if (maze.at(here) == SAFE) shelter = square;
            for (Direction d : Direction.values()) {
                // A wall isn't numbered, so a move into one stays on the same square.
                moves[square][d.ordinal()] = number.getOrDefault(here.step(d), square);
            }
        }
        if (shelter < 0) throw new IllegalStateException("The robot at " + robot + " has no shelter");
        return new Region(squares, moves, shelter, distancesToShelter(moves, shelter));
    }

    // Every robot's region, in reading order of the robots.
    static List<Region> regionsOf(CharacterGrid maze) {
        return maze.locateAll(ROBOT).stream()
                .sorted(Comparator.comparingInt(Loc::y).thenComparingInt(Loc::x))
                .map(robot -> regionOf(maze, robot))
                .toList();
    }

    // Where every robot in a maze is at once: at[r] is robot r's square number in its region. Wraps the array so
    // that two states with the same positions are equal, which AStar needs (plain arrays only compare by identity).
    record Positions(int[] at) {
        @Override
        public boolean equals(Object other) {
            return other instanceof Positions p && Arrays.equals(at, p.at);
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(at);
        }
    }

    // One broadcast command: every robot moves the same way (or stays put if it bumps into a wall).
    static Positions broadcast(List<Region> regions, Positions from, Direction d) {
        int[] at = new int[regions.size()];
        for (int r = 0; r < at.length; r++) {
            at[r] = regions.get(r).moves()[from.at[r]][d.ordinal()];
        }
        return new Positions(at);
    }

    // The lower bound for A*: the largest of the robots' distances from their shelters.
    static int farthestFromShelter(List<Region> regions, Positions positions) {
        int farthest = 0;
        for (int r = 0; r < regions.size(); r++) {
            farthest = Math.max(farthest, regions.get(r).toShelter()[positions.at[r]]);
        }
        return farthest;
    }

    static boolean allSheltered(List<Region> regions, Positions positions) {
        for (int r = 0; r < regions.size(); r++) {
            if (positions.at[r] != regions.get(r).shelter()) return false;
        }
        return true;
    }

    // The fewest broadcast commands that leave every robot on its shelter at the same moment. Robots keep following
    // commands while on a shelter, so they may leave and come back along the way.
    // Searched with A*. The lower bound is the farthest any one robot is from its shelter: each broadcast moves a robot
    // at most one square, so the robots can't all be home in fewer commands than that.
    static int fewestBroadcasts(CharacterGrid maze) {
        List<Region> regions = regionsOf(maze);
        Positions start = new Positions(new int[regions.size()]); // every robot starts on its square 0
        AStar.Result<Positions> result = AStar.search(start,
                positions -> allSheltered(regions, positions),
                positions -> Arrays.stream(Direction.values()).map(d -> broadcast(regions, positions, d)).toList(),
                positions -> farthestFromShelter(regions, positions));
        if (result == null) throw new IllegalStateException("No commands get every robot sheltered at once");
        return result.cost();
    }

    final List<Integer> broadcasts = new ArrayList<>();

    long productOfBroadcasts() {
        long product = 1;
        for (int b : broadcasts) product = Math.multiplyExact(product, b);
        return product;
    }

    @Override
    public void processPartTwo() {
        for (CharacterGrid maze : mazes) {
            broadcasts.add(fewestBroadcasts(maze));
        }
    }

    @Override
    public void resultsPartTwo() {
        for (int i = 0; i < mazes.size(); i++) {
            System.out.println("Maze " + (i + 1) + ": fewest broadcasts " + broadcasts.get(i));
        }
        System.out.println("Product of broadcasts: " + productOfBroadcasts());
    }
}
