package aoc.year26;

import aoc.util.CharacterGrid;
import aoc.util.Direction;
import aoc.util.Loc;
import aoc.util.PuzzleApp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Day09 extends PuzzleApp {
    private final String inputFile;

    public static void main(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: Day09 [input-file]");
        }

        System.out.println("Day 9: Peaceful Parlor");
        PuzzleApp app = args.length == 1 ? new Day09(args[0]) : new Day09();
        app.run();
    }

    public Day09() {
        this("data/year26/day09");
    }

    public Day09(String inputFile) {
        this.inputFile = inputFile;
    }

    @Override
    public String filename() {
        return inputFile;
    }

    // The circuit board, one character per tile:
    //   # obstruction, . damaged trace, | - straight traces, F 7 L J corner traces
    final CharacterGrid board = new CharacterGrid();

    @Override
    public void parseLine(String line) {
        board.addRow(line);
    }

    static final char OBSTRUCTION = '#';
    static final char DAMAGED = '.';

    // The two directions each trace connects to.
    static final Map<Character, Set<Direction>> CONNECTIONS = Map.of(
            '|', EnumSet.of(Direction.UP, Direction.DOWN),
            '-', EnumSet.of(Direction.LEFT, Direction.RIGHT),
            'F', EnumSet.of(Direction.DOWN, Direction.RIGHT),
            '7', EnumSet.of(Direction.DOWN, Direction.LEFT),
            'L', EnumSet.of(Direction.UP, Direction.RIGHT),
            'J', EnumSet.of(Direction.UP, Direction.LEFT));

    // The trace connecting exactly these two directions.
    static char traceFor(Set<Direction> directions) {
        return CONNECTIONS.entrySet().stream()
                .filter(e -> e.getValue().equals(directions))
                .map(Map.Entry::getKey)
                .findFirst().orElseThrow();
    }

    // Works out the trace for one damaged tile from its neighbours, or returns DAMAGED if they don't decide it yet.
    //   required: neighbours that are traces connecting back to this tile, so this tile must connect to them
    //   possible: required ones plus damaged neighbours, which might or might not connect
    //   anything else (off the board, an obstruction, a trace facing away) can't be connected to
    char deduce(Loc here) {
        Set<Direction> required = EnumSet.noneOf(Direction.class);
        Set<Direction> possible = EnumSet.noneOf(Direction.class);
        for (Direction d : Direction.values()) {
            Loc next = here.step(d);
            if (!board.contains(next)) continue;
            char neighbour = board.at(next);
            if (neighbour == DAMAGED) {
                possible.add(d);
            } else if (neighbour != OBSTRUCTION && CONNECTIONS.get(neighbour).contains(d.turnAround())) {
                required.add(d);
                possible.add(d);
            }
        }
        if (required.size() == 2) return traceFor(required); // Our neighbours already tell us exactly what we must be.
        if (possible.size() == 2) return traceFor(possible); // If we have only 2 possible directions, they must be the right ones.
        return DAMAGED;
    }

    // Repairs damaged tiles one pass at a time until a whole pass repairs nothing more. Returns the number repaired.
    int repair() {
        int repaired = 0;
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Loc here : board.locateAll(DAMAGED)) {
                char trace = deduce(here);
                if (trace != DAMAGED) {
                    board.set(here, trace);
                    repaired++;
                    changed = true;
                }
            }
        }
        return repaired;
    }

    // Microseconds to print each kind of trace. Obstructions and still-damaged tiles aren't printed.
    static final Map<Character, Integer> PRINT_TIME = Map.of(
            '|', 2,
            '-', 3,
            'F', 5,
            '7', 7,
            'L', 11,
            'J', 13);

    // A tile's base print time is multiplied by its position factor: 1, plus 1 per row below the top edge,
    // plus 1000 per column right of the left edge.
    static long positionFactor(int row, int column) {
        return 1 + row + 1000L * column;
    }

    // Total time to print every trace on the board.
    long printTime() {
        long total = 0;
        for (int r = 0; r < board.height(); r++) {
            for (int c = 0; c < board.width(); c++) {
                total += PRINT_TIME.getOrDefault(board.at(r, c), 0) * positionFactor(r, c);
            }
        }
        return total;
    }

    int repaired;
    long printTime;

    @Override
    public void process() {
        repaired = repair();
        printTime = printTime();
    }

    @Override
    public void results() {
        System.out.println("Repaired " + repaired + " tiles, " + board.locateAll(DAMAGED).size() + " still damaged:");
        System.out.println(board);
        System.out.println("Print time: " + printTime + " microseconds");
    }

    // True if the trace at this tile agrees with all four of its neighbours:
    //   An obstruction or edge of the board can't be connected to, so the trace must not point that way.
    //   A trace neighbour must agree, either this trace and its neighboor point to each other, or neither does.
    //   A damaged neighbour might or might not connect, so it doesn't affect the "fits" logic.
    boolean fits(Loc here) {
        Set<Direction> mine = CONNECTIONS.get(board.at(here));
        for (Direction d : Direction.values()) {
            Loc next = here.step(d);
            boolean pointsThere = mine.contains(d);
            if (!board.contains(next) || board.at(next) == OBSTRUCTION) {
                if (pointsThere) return false;
            } else if (board.at(next) != DAMAGED) {
                boolean pointsBack = CONNECTIONS.get(board.at(next)).contains(d.turnAround());
                if (pointsThere != pointsBack) return false;
            }
        }
        return true;
    }

    // True if the trace at this tile closes a loop: following the circuit from here leads back here without
    // running into a damaged tile. We need this loop logic to know if we've filled the whole board with a single circuit, 
    // or just made a loop that leaves some holes unfilled.
    boolean closesLoop(Loc here) {
        Direction heading = CONNECTIONS.get(board.at(here)).iterator().next(); // either way round works
        Loc current = here.step(heading);
        while (!current.equals(here)) {
            char tile = board.at(current);
            if (tile == DAMAGED) return false; // the path is still open
            Direction cameFrom = heading.turnAround();
            heading = CONNECTIONS.get(tile).stream().filter(d -> d != cameFrom).findFirst().orElseThrow();
            current = current.step(heading);
        }
        return true;
    }

    // The damaged tiles left after part 1
    List<Loc> holes;
    long placements;

    // Brute force! Tries each piece that fits in each hole, then recursively fills the holes after it. Returns true once the
    // whole board is one circuit; otherwise puts the damaged tile back and returns false, so the hole before this
    // one tries its next trace.
    boolean place(int index) {
        Loc here = holes.get(index);
        boolean last = index == holes.size() - 1;
        for (char trace : CONNECTIONS.keySet()) { // try each trace that could go here
            placements++;
            board.set(here, trace);
            if (!fits(here)) continue;
            if (closesLoop(here)) {
                if (last) return true; // the loop takes in every tile, we've solved it!
                continue;              // a loop with holes still to fill can't be the whole circuit
            }
            if (!last && place(index + 1)) return true; // see what our placement has done for the next hole
        }
        board.set(here, DAMAGED); // no solution found here, let recursion try a different trace in the previous hole
        return false;
    }

    long printTimeTwo;

    // Part 2 carries on from the board part 1 repaired.
    @Override
    public void processPartTwo() {
        holes = new ArrayList<>(board.locateAll(DAMAGED));
        holes.sort(Comparator.comparingInt(Loc::y).thenComparingInt(Loc::x));
        if (!holes.isEmpty() && !place(0)) throw new IllegalStateException("No single circuit fills the board");
        printTimeTwo = printTime();
    }

    @Override
    public void resultsPartTwo() {
        System.out.println("Filled " + holes.size() + " holes after trying " + placements + " traces:");
        System.out.println(board);
        System.out.println("Print time two: " + printTimeTwo + " microseconds");
    }
}
