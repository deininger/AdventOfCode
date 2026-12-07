package aoc.year26;

import aoc.util.Grid;
import aoc.util.Loc;
import aoc.util.Node;
import aoc.util.PuzzleApp;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day06 extends PuzzleApp {
    private final String inputFile;
    private final String coordinatesFile;  // part 2's known coordinates; null to skip them

    public static void main(String[] args) {
        if (args.length > 2) {
            throw new IllegalArgumentException("Usage: Day06 [input-file [coordinates-file]]");
        }

        System.out.println("Day 6: Obscured Airfield");
        PuzzleApp app = switch (args.length) {
            case 0 -> new Day06();
            case 1 -> new Day06(args[0]);
            default -> new Day06(args[0], args[1]);
        };
        app.run();
    }

    public Day06() {
        this("data/year26/day06", "data/year26/day06-part2");
    }

    public Day06(String inputFile) {
        this(inputFile, null);
    }

    public Day06(String inputFile, String coordinatesFile) {
        this.inputFile = inputFile;
        this.coordinatesFile = coordinatesFile;
    }

    @Override
    public String filename() {
        return inputFile;
    }

    final Map<Integer, Node<Integer>> nodes = new TreeMap<>();

    Node<Integer> node(int id) {
        return nodes.computeIfAbsent(id, Node::new);
    }

    // Part 2: coordinates given for a few nodes, by node ID.
    final Map<Integer, Loc> knownCoordinates = new TreeMap<>();

    private static final Pattern COORDINATES =
            Pattern.compile("The light with ID (\\d+) goes at coordinates (-?\\d+),(-?\\d+)\\.");

    // "The light with ID 1 goes at coordinates 47,30." puts node 1 at x = 47, y = 30.
    void parseCoordinatesLine(String line) {
        if (line.isBlank()) return;
        Matcher m = COORDINATES.matcher(line.trim());
        if (!m.matches()) throw new IllegalArgumentException("Unexpected coordinates line: " + line);
        knownCoordinates.put(Integer.parseInt(m.group(1)),
                new Loc(Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))));
    }

    // Reads the connections file as usual, then the coordinates file if there is one.
    @Override
    public void parse() {
        super.parse();
        if (coordinatesFile == null) return;
        try {
            Files.readAllLines(Path.of(coordinatesFile)).forEach(this::parseCoordinatesLine);
        } catch (IOException e) {
            throw new UncheckedIOException("Can't read " + coordinatesFile, e);
        }
    }

    // Parse each node and its connections. Connections go both ways.
    @Override
    public void parseLine(String line) {
        String[] parts = line.split("-");
        Node<Integer> from = node(Integer.parseInt(parts[0].trim()));
        for (String to : parts[1].split(",")) {
            from.connect(node(Integer.parseInt(to.trim())));
        }
    }

    // The middle of the grid is the node whose farthest node is the smallest distance away. 
    // Returning a list in case of a tie (which shouldn't happen).
    List<Integer> middleNodes() {
        int best = Integer.MAX_VALUE - 1;
        List<Integer> middle = new ArrayList<>();
        for (Node<Integer> node : nodes.values()) {
            int farthest = node.farthestDistance(best);
            if (farthest < best) {
                best = farthest;
                middle.clear();
            }
            if (farthest == best) middle.add(node.getValue());
        }
        return middle;
    }

    List<Integer> middle = List.of();

    @Override
    public void process() {
        middle = middleNodes();
    }

    @Override
    public void results() {
        System.out.println("Nodes: " + nodes.size());
        if (middle.size() == 1) System.out.println("Middle node: " + middle.getFirst());
        else System.out.println("No single middle node, candidates: " + middle);
    }

    // Part 2: put all the nodes in a grid, then find the orientation that fits the known coordinates.
    // We start by selecting an orientation at random, by choosing a corner and putting it at (0,0) with its lower-ID neighbour to its right and the other below it. 

    Grid<Node<Integer>> grid;
    final Set<Node<Integer>> placed = new HashSet<>();

    void buildGrid() {
        int size = (int) Math.round(Math.sqrt(nodes.size()));
        grid = new Grid<>(size, size);
        placed.clear();

        Node<Integer> corner = nodes.values().stream()
                .filter(n -> n.getNeighbors().size() == 2)
                .findFirst()
                .orElseThrow();
        place(0, 0, corner);

        // Row 0 runs along the top edge: each cell is the unplaced neighbour of the cell to its left that's also
        // on an edge (fewer than 4 neighbours). From the corner both neighbours qualify, so the lower ID wins.
        for (int col = 1; col < size; col++) {
            place(0, col, chooseAnUnplacedNeighbor(grid.get(0, col - 1).value(), n -> n.getNeighbors().size() < 4));
        }

        // For Row 1 onward, every cell is the one unplaced neighbour of the cell above it. The cell above has at most four
        // neighbours: the cells to its left, right and above, all placed by now, and this one.
        for (int row = 1; row < size; row++) {
            for (int col = 0; col < size; col++) {
                place(row, col, chooseAnUnplacedNeighbor(grid.get(row - 1, col).value(), n -> true));
            }
        }
    }

    private void place(int row, int col, Node<Integer> node) {
        // Set the node in the grid, and add it to the set of placed nodes so we don't place it again.
        grid.set(row, col, node);
        placed.add(node);
    }

    // The lowest-ID neighbour of `from` that hasn't been placed yet and passes `filter`.
    private Node<Integer> chooseAnUnplacedNeighbor(Node<Integer> from, Predicate<Node<Integer>> filter) {
        return from.getNeighbors().stream()
                .filter(n -> !placed.contains(n))
                .filter(filter)
                .min(Comparator.comparing(Node::getValue))
                .orElseThrow();
    }

    static final int TARGET_ID = 2026;

    String orientation;
    Loc target;

    // Reads each node's position in this orientation, stores them in the positions Map. 
    // The first known node fixes the delta between those positions and the puzzle's coordinates.
    // The orientation fits if that same delta puts the other known nodes at their known coordinates too.
    private boolean fitsKnownCoordinates(String orientation, Grid<Node<Integer>> oriented) {
        Map<Integer, Loc> positions = new HashMap<>(); // The positions of the nodes in this orientation.

        for (int row = 0; row < oriented.height(); row++) {
            for (int col = 0; col < oriented.width(); col++) {
                positions.put(oriented.get(row, col).value().getValue(), new Loc(col, row));
            }
        }

        Map.Entry<Integer, Loc> first = knownCoordinates.entrySet().iterator().next();
        Loc delta = first.getValue().difference(positions.get(first.getKey()));

        for (Map.Entry<Integer, Loc> known : knownCoordinates.entrySet()) {
            if (!positions.get(known.getKey()).sum(delta).equals(known.getValue())) {
                System.out.println("Orientation " + orientation + " doesn't fit known coordinates: node "
                        + known.getKey() + " is at " + positions.get(known.getKey()).sum(delta)
                        + ", should be at " + known.getValue());
                return false;
            }
        }
        target = positions.get(TARGET_ID).sum(delta);
        return true;
    }

        @Override
    public void processPartTwo() {
        buildGrid();

        // Try all four rotations, and for each rotation try flipping it. 
        // The first orientation that fits the known coordinates is the one we want.
        
        Grid<Node<Integer>> rotated = grid;
        for (int rotations = 0; rotations < 4; rotations++) {
            String turn = "rotated " + (90 * rotations) + " degrees";
            if (fitsKnownCoordinates(turn, rotated)) {
                orientation = turn;
                return;
            }
            if (fitsKnownCoordinates(turn + ", then flipped", rotated.flip())) {
                orientation = turn + ", then flipped";
                return;
            }
            rotated = rotated.rotate();
        }
    }

    @Override
    public void resultsPartTwo() {
        System.out.println("Orientation: " + orientation);
        System.out.println("Node " + TARGET_ID + " is at " + target);
    }
}
