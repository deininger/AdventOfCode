package aoc.year26;

import aoc.util.PuzzleApp;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day11Orig extends PuzzleApp {
    private final String inputFile;

    public static void main(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: Day11Orig [input-file]");
        }

        System.out.println("Day 11: Sprawling Warehouse");
        PuzzleApp app = args.length == 1 ? new Day11Orig(args[0]) : new Day11Orig();
        app.run();
    }

    public Day11Orig() {
        this("data/year26/day11");
    }
    
    public Day11Orig(String inputFile) {
        this.inputFile = inputFile;
    }

    @Override
    public String filename() {
        return inputFile;
    }

    // One line of the program: acc = acc + N, or acc = N - acc, optionally followed by "if acc < M" or "if acc > M".
    record Instruction(long n, boolean subtract, char comparison, long limit) {
        private static final Pattern PATTERN = Pattern.compile(
                "acc = (?:acc \\+ (-?\\d+)|(-?\\d+) - acc)(?: if acc ([<>]) (-?\\d+))?");

        static Instruction parse(String line) {
            Matcher m = PATTERN.matcher(line.trim());
            if (!m.matches()) {
                throw new IllegalArgumentException("Unrecognized instruction '" + line + "'");
            }
            // Exactly one of the first two groups is set, depending on which form the line uses.
            String addend = m.group(1);            // N in "acc = acc + N"
            String minuend = m.group(2);           // N in "acc = N - acc"
            // The last two are set only when the line ends with a condition.
            String comparisonOperator = m.group(3); // "<" or ">" in "if acc < M"
            String comparisonLimit = m.group(4);    // M in "if acc < M"

            boolean subtract = minuend != null;
            long n = Long.parseLong(subtract ? minuend : addend);
            char comparison = comparisonOperator == null ? ' ' : comparisonOperator.charAt(0);
            long limit = comparisonLimit == null ? 0 : Long.parseLong(comparisonLimit);
            return new Instruction(n, subtract, comparison, limit);
        }

        boolean applies(long acc) {
            return switch (comparison) {
                case '<' -> acc < limit;
                case '>' -> acc > limit;
                default -> true;
            };
        }

        long execute(long acc) {
            if (!applies(acc)) return acc;
            return subtract ? n - acc : acc + n;
        }

        // Returns the acc value that would have produced the given result, assuming the instruction ran. 
        long executeInReverse(long result) {
            return subtract ? n - result : result - n;
        }

        // Figure out which 2 acc vaules could have produced the given result.
        // There are 2 becaues the instruction may or may not have run, depending on the condition.
        List<Long> predecessors(long result) {
            List<Long> predecessors = new ArrayList<>(2);
            long before = executeInReverse(result);
            if (applies(before)) predecessors.add(before); // Keep this predecessor because it would have run and produced the result.
            if (!applies(result)) predecessors.add(result); // Keep the result itself because the instruction would not have run and left it unchanged.
            return predecessors;
        }
    }

    final List<Instruction> program = new ArrayList<>();

    @Override
    public void parseLine(String line) {
        if (line.isBlank()) return;
        program.add(Instruction.parse(line));
    }

    static long run(List<Instruction> program, long acc) {
        for (Instruction instruction : program) {
            acc = instruction.execute(acc);
        }
        return acc;
    }

    private long finalAcc;

    @Override
    public void process() {
        finalAcc = run(program, 2026);
    }

    @Override
    public void results() {
        System.out.println("Part 1: Final acc (starting from 2026): " + finalAcc);
    }

    // Every starting acc for which the program ends with the given value. Works backwards from the end of the
    // program, keeping the set of acc values that lead to the target from that point on.
    static Set<Long> startingValuesFor(List<Instruction> program, long target) {
        Set<Long> values = new TreeSet<>(Set.of(target));
        for (int i = program.size() - 1; i >= 0; i--) {
            Instruction instruction = program.get(i);
            Set<Long> earlier = new TreeSet<>();
            for (long value : values) {
                earlier.addAll(instruction.predecessors(value));
            }
            values = earlier;
        }
        return values;
    }

    private Set<Long> startingValues;

    @Override
    public void processPartTwo() {
        startingValues = startingValuesFor(program, 2026);
    }

    @Override
    public void resultsPartTwo() {
        System.out.println("Part 2: Starting values that end at 2026: " + startingValues.size());
        if (startingValues.size() <= 20) {
            System.out.println("  " + startingValues);
        }
    }
}
