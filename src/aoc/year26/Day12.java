package aoc.year26;

import aoc.util.CharacterGrid;
import aoc.util.Dijkstra;
import aoc.util.Dijkstra.Edge;
import aoc.util.Loc;
import aoc.util.PuzzleApp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day12 extends PuzzleApp {
    private final String inputFile;

    public static void main(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: Day12 [input-file]");
        }

        System.out.println("Day 12: Unfathomable Workshop");
        PuzzleApp app = args.length == 1 ? new Day12(args[0]) : new Day12();
        app.run();
    }

    public Day12() {
        this("data/year26/day12");
    }

    public Day12(String inputFile) {
        this.inputFile = inputFile;
    }

    @Override
    public String filename() {
        return inputFile;
    }

    // A room has two N by N layouts. In its recursive mode each cell names another room (possibly itself) that
    // takes that cell's place when the map is expanded. Its mundane mode is the room as it actually is: # walls
    // and . floor.
    record Room(char name, CharacterGrid recursive, CharacterGrid mundane) {
        int size() {
            return recursive.height();
        }
    }

    private static final Pattern ROOM_HEADER = Pattern.compile("Room \"(.)\":");

    // The rooms by name, in input order.
    final Map<Character, Room> rooms = new LinkedHashMap<>();

    // While parsing: the name of the room being read, its grids so far (recursive, then mundane), and the grid
    // currently receiving rows, or null between grids.
    private char currentName;
    private final List<CharacterGrid> currentGrids = new ArrayList<>();
    private CharacterGrid currentGrid;

    // Each room is a header line followed by its two grids, with blank lines between them.
    @Override
    public void parseLine(String line) {
        Matcher header = ROOM_HEADER.matcher(line);
        if (header.matches()) {
            finishRoom();
            currentName = header.group(1).charAt(0);
            return;
        }
        if (line.isBlank()) {
            currentGrid = null;
            return;
        }
        if (currentGrid == null) {
            currentGrid = new CharacterGrid();
            currentGrids.add(currentGrid);
        }
        currentGrid.addRow(line);
    }

    // The last room has no header after it to finish it, so finish it once the whole file is read, then check that
    // every recursive cell names a room that exists.
    @Override
    public void parse() {
        super.parse();
        finishRoom();
        for (Room room : rooms.values()) {
            for (String row : room.recursive().rows()) {
                for (char c : row.toCharArray()) {
                    if (!rooms.containsKey(c)) {
                        throw new IllegalStateException("Room '" + room.name() + "' refers to unknown room '" + c + "'");
                    }
                }
            }
        }
    }

    // Builds the room whose grids have just been read, if there is one, checking that both grids are N by N.
    private void finishRoom() {
        currentGrid = null;
        if (currentGrids.isEmpty()) return;
        if (currentGrids.size() != 2) {
            throw new IllegalStateException("Room '" + currentName + "' has " + currentGrids.size() + " grids, not 2");
        }
        Room room = new Room(currentName, currentGrids.get(0), currentGrids.get(1));
        int n = room.size();
        for (CharacterGrid grid : currentGrids) {
            if (grid.height() != n || grid.width() != n) {
                throw new IllegalStateException("Room '" + currentName + "' has a " + grid.height() + "x"
                        + grid.width() + " grid; expected " + n + "x" + n);
            }
        }
        if (rooms.put(currentName, room) != null) {
            throw new IllegalStateException("Room '" + currentName + "' appears twice");
        }
        currentGrids.clear();
    }

    static final int PART_ONE_EXPANSIONS = 8;
    private long partOne;

    // The top-level room: the whole map starts out as this one room.
    static final char START = 'T';

    // Every mundane room is walled in except for one door in the middle of each side, so the expanded map is a
    // grid of mundane rooms, each joined to its neighbours through the doors they face. A room expanded to level L
    // is an N^L by N^L block of mundane rooms, with N^L doors along each side, numbered from the top (for W and E)
    // or from the left (for N and S).
    enum Side {
        N(-1, 0), E(0, 1), S(1, 0), W(0, -1);

        final int dr, dc;

        Side(int dr, int dc) {
            this.dr = dr;
            this.dc = dc;
        }

        Side opposite() {
            return values()[(ordinal() + 2) % 4];
        }
    }

    // A door on the outside of a room, on one of its four sides, numbered from the top or left.
    record Door(Side side, long index) {
        // Short form for logging, side then index: E0, W2, N13.
        @Override
        public String toString() {
            return side.toString() + index;
        }
    }

    // The shortest distances between the doors on the outside of an expanded room. Only doors that connect to at
    // least one other door are kept: a path can't use a door it can't leave by, as paths start and end on the map's
    // edges, which are doors too. That keeps these small: in both inputs no room ever has more than 4 live doors,
    // however deep it is expanded.
    record DoorDistances(Map<Door, Map<Door, Long>> distances) {
        boolean has(Door door) {
            return distances.containsKey(door);
        }
    }

    // The door distances of every room at every level from 0 up to the given top level: entry L of the list maps
    // each room's name to its door distances at level L. Level 0 is the mundane rooms; each level after that is
    // built from the one below it. A room at level L is N^L mundane rooms across, with N^L doors along each side.
    List<Map<Character, DoorDistances>> doorDistancesByLevel(int topLevel) {
        List<Map<Character, DoorDistances>> levels = new ArrayList<>();

        // Start by building the mundane door distances of each room:
        Map<Character, DoorDistances> mundane = new HashMap<>();
        for (Room room : rooms.values()) {
            mundane.put(room.name(), mundaneDoorDistances(room));
        }
        levels.add(mundane);

        // Now use the door distances of each level to calculate those of the level above it:
        long doorsPerBlockSide = 1; // We know each mundane room has exactly one door per side.
        for (int level = 1; level <= topLevel; level++) {
            Map<Character, DoorDistances> below = levels.get(level - 1);
            Map<Character, DoorDistances> current = new HashMap<>();
            // Figure out the door distances for every room, using the door distances of the rooms it contains.
            for (Room room : rooms.values()) {
                current.put(room.name(), combine(room, below, doorsPerBlockSide));
            }
            levels.add(current);
            // Each level multiplies the number of doors along each side by N, the size of the rooms.
            doorsPerBlockSide *= rooms.get(START).size();
        }
        return levels;
    }

    // The length of the shortest path from the left edge of the map to its right edge, after the given number of
    // recursive expansions, or -1 if there is none. The map is the top-level room at level expansions + 1: even with
    // no expansions, its recursive grid places one level of rooms.
    long shortestCrossing(int expansions) {
        List<Map<Character, DoorDistances>> levels = doorDistancesByLevel(expansions + 1);

        System.out.println(" Doors at each level:");
        for (int level = 0; level < levels.size(); level++) {
            System.out.println("  Level " + level + ":");
            for (var room : levels.get(level).entrySet()) {
                System.out.println("   Room '" + room.getKey() + "': " + room.getValue().distances().keySet());
            }
        }

        // Now find the best path from the left (W) side to the right (E) side of the full map:
        long best = -1;
        for (var from : levels.getLast().get(START).distances().entrySet()) {
            if (from.getKey().side() != Side.W) continue;
            for (var to : from.getValue().entrySet()) {
                if (to.getKey().side() == Side.E && (best < 0 || to.getValue() < best)) {
                    best = to.getValue();
                }
            }
        }
        return best;
    }

    // The door distances of a mundane room, by breadth-first search from each of its four doors.
    static DoorDistances mundaneDoorDistances(Room room) {
        CharacterGrid grid = room.mundane();
        int n = room.size(), mid = n / 2;
        Map<Side, Loc> doors = Map.of(
                Side.N, new Loc(mid, 0), Side.E, new Loc(n - 1, mid),
                Side.S, new Loc(mid, n - 1), Side.W, new Loc(0, mid));
        Map<Door, Map<Door, Long>> distances = new HashMap<>();
        for (var from : doors.entrySet()) {
            int[][] steps = grid.stepsFrom(from.getValue(), '.');
            Map<Door, Long> row = new HashMap<>();
            for (var to : doors.entrySet()) {
                int d = steps[to.getValue().y()][to.getValue().x()];
                if (to.getKey() != from.getKey() && d >= 0) {
                    row.put(new Door(to.getKey(), 0), (long) d);
                }
            }
            if (!row.isEmpty()) distances.put(new Door(from.getKey(), 0), row);
        }
        System.out.println("Room '" + room.name() + "' mundane door distances: " + distances);
        return new DoorDistances(distances);
    }

    // A door of one of the blocks inside a room being combined.
    private record Node(int row, int col, Door door) {}

    // The door distances of a room expanded one level deeper than the given ones. The room becomes an N by N
    // arrangement of blocks, one per cell of its recursive grid, each with the door distances of the room named
    // there. Within a block the given distances apply; between neighbouring blocks, facing doors with the same
    // index are one step apart. Dijkstra from each live door on the outside then gives the distances between them.
    static DoorDistances combine(Room room, Map<Character, DoorDistances> blocks, long doorsPerBlockSide) {
        int n = room.size();
        CharacterGrid layout = room.recursive();

        // Find all the outside doors of the expanded room, and the edges between them:
        Map<Node, List<Edge<Node>>> edges = new HashMap<>();
        List<Node> outside = new ArrayList<>();
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                for (var from : blocks.get(layout.at(r, c)).distances().entrySet()) {
                    Door door = from.getKey();
                    Node node = new Node(r, c, door);
                    List<Edge<Node>> out = edges.computeIfAbsent(node, k -> new ArrayList<>());
                    for (var to : from.getValue().entrySet()) {
                        out.add(new Edge<>(new Node(r, c, to.getKey()), to.getValue()));
                    }
                    int nr = r + door.side().dr, nc = c + door.side().dc;
                    if (layout.contains(nr, nc)) {
                        Door facing = new Door(door.side().opposite(), door.index());
                        if (blocks.get(layout.at(nr, nc)).has(facing)) {
                            out.add(new Edge<>(new Node(nr, nc, facing), 1));
                        }
                    } else {
                        outside.add(node);
                    }
                }
            }
        }

        // Use Dijkstra from each outside door to find the shortest distances to all the others:
        Map<Door, Map<Door, Long>> distances = new HashMap<>();
        for (Node start : outside) {
            Map<Node, Long> dist = Dijkstra.distances(start, node -> edges.getOrDefault(node, List.of()));
            Map<Door, Long> row = new HashMap<>();
            for (Node end : outside) {
                Long d = dist.get(end);
                if (end != start && d != null) row.put(outerDoor(end, doorsPerBlockSide), d);
            }
            if (!row.isEmpty()) distances.put(outerDoor(start, doorsPerBlockSide), row);
        }
        return new DoorDistances(distances);
    }

    // A block's door on the outside of the room, renumbered along the room's whole side.
    private static Door outerDoor(Node node, long doorsPerBlockSide) {
        Side side = node.door().side();
        int position = side == Side.W || side == Side.E ? node.row() : node.col();
        return new Door(side, position * doorsPerBlockSide + node.door().index());
    }

    @Override
    public void process() {
        partOne = shortestCrossing(PART_ONE_EXPANSIONS);
    }

    @Override
    public void results() {
        System.out.println("Part 1: shortest path across the map after " + PART_ONE_EXPANSIONS + " expansions: "
                + partOne);
    }

    @Override
    public void processPartTwo() {
    }

    @Override
    public void resultsPartTwo() {
    }
}
