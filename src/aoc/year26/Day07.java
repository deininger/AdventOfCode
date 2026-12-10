package aoc.year26;

import aoc.util.Loc;
import aoc.util.PuzzleApp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day07 extends PuzzleApp {
    private final String inputFile;

    public static void main(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: Day07 [input-file]");
        }

        System.out.println("Day 7: Lava Flows");
        PuzzleApp app = args.length == 1 ? new Day07(args[0]) : new Day07();
        app.run();
    }

    public Day07() {
        this("data/year26/day07");
    }

    public Day07(String inputFile) {
        this.inputFile = inputFile;
    }

    @Override
    public String filename() {
        return inputFile;
    }

    // The three kinds of clue, each telling us where one name is. Claude taught me this new record syntax!
    sealed interface Clue permits At, Offset, Between {}

    record At(Loc location) implements Clue {}                     // [name] is at X,Y

    record Offset(int dx, int dy, String from) implements Clue {}  // [name] is DX,DY from [name]

    record Between(String first, String second) implements Clue {} // [name] is between [name] and [name]

    private static final Pattern AT = Pattern.compile("(\\S+) is at (-?\\d+),(-?\\d+)");
    private static final Pattern OFFSET = Pattern.compile("(\\S+) is ([+-]?\\d+),([+-]?\\d+) from (\\S+)");
    private static final Pattern BETWEEN = Pattern.compile("(\\S+) is between (\\S+) and (\\S+)");

    // Clues keyed by name. 
    // A name can have several clues, we're expecting that they either all point to the same location or that some of them are unresolvable.
    final Map<String, List<Clue>> clues = new HashMap<>();

    private void addClue(String name, Clue clue) {
        clues.computeIfAbsent(name, k -> new ArrayList<>()).add(clue);
    }

    @Override
    public void parseLine(String line) {
        Matcher m;
        if ((m = AT.matcher(line)).matches()) {
            addClue(m.group(1), new At(new Loc(Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)))));
        } else if ((m = OFFSET.matcher(line)).matches()) {
            addClue(m.group(1), new Offset(Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)), m.group(4)));
        } else if ((m = BETWEEN.matcher(line)).matches()) {
            addClue(m.group(1), new Between(m.group(2), m.group(3)));
        } else {
            throw new IllegalArgumentException("Unexpected line: " + line);
        }
    }

    // Names located so far.
    final Map<String, Loc> located = new HashMap<>();

    // Names currently being worked out.
    private final Set<String> inProgress = new HashSet<>();
 
    // Works backward from a name through the clues it depends on, remembering each name's location so it's
    // only worked out once.
   Loc locate(String name) {
        Loc known = located.get(name);
        if (known != null) return known;
        if (inProgress.contains(name)) return null; // circular dependency, can't locate this name
        inProgress.add(name);

        try {
            for (Clue clue : clues.getOrDefault(name, List.of())) {
                Loc location = apply(clue);
                if (location != null) {
                    located.put(name, location);
                    return location;
                }
            }
            return null; // no clue could be resolved
        } finally {
            inProgress.remove(name);
        }
    }

    // The location one clue gives, or null if a name it depends on can't be located.
    private Loc apply(Clue clue) {
        return switch (clue) {
            case At(Loc at) -> at; // [name] is at X,Y
            case Offset(int dx, int dy, String from) -> { // [name] is DX,DY from [name]
                Loc base = locate(from);
                yield base == null ? null : base.sum(new Loc(dx, dy));
            }
            case Between(String first, String second) -> { // [name] is between [name] and [name]
                Loc a = locate(first);
                Loc b = locate(second);
                yield (a == null || b == null) ? null : a.midpoint(b);
            }
        };
    }

    static final String TARGET = "SHOVEL";

    Loc shovel;

    @Override
    public void process() {
        shovel = locate(TARGET);
    }

    @Override
    public void results() {
        int clueCount = clues.values().stream().mapToInt(List::size).sum();
        System.out.println("Clues: " + clueCount + " for " + clues.size() + " names, names located: " + located.size());
        System.out.println(TARGET + " is at " + shovel);
    }

     // Every name located so far by solveAll().
    final Map<String, Loc> solved = new HashMap<>();

    // Records a name's location, returning true if it wasn't already known.
    private boolean learn(String name, Loc location) {
        return solved.putIfAbsent(name, location) == null;
    }

    // Passes over every clue again and again, using each one to work out any single name in it that isn't known
    // yet from the others, until a whole pass learns nothing new. Clues work in either direction:
    //   N is D from F:        N = F + D, or F = N - D
    //   N is between A and B: N = midpoint of A and B, or B = N + (N - A) (A reflected through N), or the same for A
    void solveAll() {
        boolean learned = true;
        while (learned) {
            learned = false;
            for (Map.Entry<String, List<Clue>> entry : clues.entrySet()) {
                String name = entry.getKey();
                for (Clue clue : entry.getValue()) {
                    learned |= solveClue(name, clue);
                }
            }
        }
    }

    // Learns whatever this one clue allows from the names known so far. Returns true if it learned anything.
    private boolean solveClue(String name, Clue clue) {
        Loc here = solved.get(name);
        return switch (clue) {
            case At(Loc at) -> learn(name, at);
            case Offset(int dx, int dy, String from) -> {
                Loc offset = new Loc(dx, dy);
                Loc base = solved.get(from);
                boolean learned = base != null && learn(name, base.sum(offset));
                if (here != null) learned |= learn(from, here.difference(offset));
                yield learned;
            }
            case Between(String first, String second) -> {
                Loc a = solved.get(first);
                Loc b = solved.get(second);
                boolean learned = false;
                if (a != null && b != null) learned |= learn(name, a.midpoint(b));
                if (here != null && a != null) learned |= learn(second, here.sum(here.difference(a)));
                if (here != null && b != null) learned |= learn(first, here.sum(here.difference(b)));
                yield learned;
            }
        };
    }

    // Part 2: the barrel is buried under a giant X, which turns out to be the name X.
    static final String TARGET_TWO = "X";

    // One clue together with the name it's about (the name before "is").
    record NamedClue(String name, Clue clue) {
        // Every name this clue mentions, starting with the one it's about.
        List<String> names() {
            return switch (clue) {
                case At at -> List.of(name);
                case Offset(int dx, int dy, String from) -> List.of(name, from);
                case Between(String first, String second) -> List.of(name, first, second);
            };
        }
    }

    // The clues solveAll() couldn't use up: each still mentions at least one name that isn't solved. In fact
    // each one mentions at least two, otherwise solveAll() would have worked out the last one.
    List<NamedClue> unsolvedClues() {
        List<NamedClue> remaining = new ArrayList<>();
        clues.forEach((name, list) -> list.forEach(clue -> {
            NamedClue named = new NamedClue(name, clue);
            if (!solved.keySet().containsAll(named.names())) remaining.add(named);
        }));
        return remaining;
    }

    // The clues solveAll() couldn't use up, as equations over the names that are still unknown.
    List<Equation> unsolvedEquations() {
        return unsolvedClues().stream().map(named -> Equation.of(named).substitute(solved)).toList();
    }

    // Gaussian elimination over the given equations. Returns every name they pin down, with its location.
    //
    // `pivoted` holds one equation per pivot name, each with that pivot's coefficient 1. They're kept free of
    // each other's pivots: no pivot name appears in any equation but its own. For each new equation:
    //   1. Remove every existing pivot from it. Because the pivoted equations don't mention each other's pivots,
    //      this never brings a pivot back in, so one pass is enough.
    //   2. If no names are left, the equation only repeated what the earlier ones said; skip it.
    //   3. Otherwise pivot it on its first name, remove that name from all the existing pivoted equations, and
    //      add it to them.
    // At the end, a pivoted equation that has nothing but its pivot left reads "name = (x, y)": that name is solved.
    static final int SHOW_IN_FULL = 3;  // how many equations eliminateAll() prints step by step

    static Map<String, Loc> eliminateAll(List<Equation> equations) {
        Map<String, Equation> pivoted = new LinkedHashMap<>();
        int count = 0;
        int redundant = 0;
        System.out.println("Eliminating " + equations.size() + " equations");
        for (Equation equation : equations) {
            count++;
            boolean show = count <= SHOW_IN_FULL;
            if (show) System.out.println("  Equation " + count + ": " + equation);

            for (Map.Entry<String, Equation> existing : pivoted.entrySet()) {
                equation = equation.eliminate(existing.getKey(), existing.getValue());
            }
            if (show) System.out.println("    with earlier pivots removed: " + equation);
            if (equation.coefficients().isEmpty()) {
                redundant++;
                if (show) System.out.println("    nothing left, so it only repeated earlier equations");
            } else {
                String pivot = equation.coefficients().keySet().iterator().next();
                Equation newPivot = equation.pivotOn(pivot);
                if (show) System.out.println("    pivot on " + pivot + ": " + newPivot);
                pivoted.replaceAll((name, other) -> other.eliminate(pivot, newPivot));
                pivoted.put(pivot, newPivot);
            }

            if (count % 100 == 0 || count == equations.size()) {
                long solvedSoFar = pivoted.values().stream().filter(e -> e.coefficients().size() == 1).count();
                System.out.println("  After " + count + " equations: " + pivoted.size() + " pivots, " + redundant
                        + " redundant, " + solvedSoFar + " names solved");
            }
        }

        Map<String, Loc> found = new TreeMap<>();
        pivoted.forEach((name, equation) -> {
            if (equation.coefficients().size() == 1) {
                found.put(name, new Loc((int) equation.rightX().longValueExact(), (int) equation.rightY().longValueExact()));
            }
        });
        return found;
    }

    // Every name mentioned anywhere in the input, including names that never get a clue of their own.
    Set<String> allNames() {
        Set<String> names = new HashSet<>();
        clues.forEach((name, list) -> list.forEach(clue -> names.addAll(new NamedClue(name, clue).names())));
        return names;
    }

    Loc barrel;

    @Override
    public void processPartTwo() {
        solveAll();
        solved.putAll(eliminateAll(unsolvedEquations()));
        barrel = solved.get(TARGET_TWO);
    }

    @Override
    public void resultsPartTwo() {
        System.out.println("Names solved: " + solved.size());
        System.out.println("Names unsolved: " + (allNames().size() - solved.size()));
        System.out.println(TARGET_TWO + " is at " + barrel);
    }
}
