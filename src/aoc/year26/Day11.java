package aoc.year26;

import aoc.util.CountedRange;
import aoc.util.PuzzleApp;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day11 extends PuzzleApp {
    private final String inputFile;

    public static void main(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: Day11 [input-file]");
        }

        System.out.println("Day 11: Sprawling Warehouse");
        PuzzleApp app = args.length == 1 ? new Day11(args[0]) : new Day11();
        app.run();
    }

    public Day11() {
        this("data/year26/day11");
    }

    public Day11(String inputFile) {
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

        // Runs this instruction on every value in a range at once. Returns the ranges the values end up in, each
        // carrying the same count: at most two, the part that meets the condition (moved, or flipped and moved) and
        // the part that doesn't (left where it is).
        List<CountedRange> execute(CountedRange range) {
            long metLo = range.lo(), metHi = range.hi();
            CountedRange unmet = null;
            if (comparison == '<') {
                metHi = Math.min(range.hi(), limit - 1);
                unmet = new CountedRange(Math.max(range.lo(), limit), range.hi(), range.count());
            } else if (comparison == '>') {
                metLo = Math.max(range.lo(), limit + 1);
                unmet = new CountedRange(range.lo(), Math.min(range.hi(), limit), range.count());
            }

            List<CountedRange> result = new ArrayList<>(2);
            if (metLo <= metHi) {
                result.add(subtract
                        ? new CountedRange(n - metHi, n - metLo, range.count())
                        : new CountedRange(metLo + n, metHi + n, range.count()));
            }
            if (unmet != null && !unmet.isEmpty()) {
                result.add(unmet);
            }
            return result;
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

    // The furthest from zero a starting value can be and still end at the target. Each instruction (acc + N or
    // N - acc) changes |acc| by at most |N|, so a start x ends with |acc| >= |x| - (sum of all |N|). Reaching the
    // target needs that to be <= |target|. The condition limits don't count: they never change acc.
    static long startBound(List<Instruction> program, long target) {
        long sum = Math.abs(target);
        for (Instruction instruction : program) {
            sum = Math.addExact(sum, Math.abs(instruction.n()));
        }
        return sum;
    }

    // The result of running the program on ranges: for every acc value it can end at, how many starts got there, and
    // the most ranges needed at any point along the way.
    record RangeRun(List<CountedRange> ranges, int peakRanges) {
        long countEndingAt(long target) {
            return ranges.stream()
                    .filter(range -> range.contains(target))
                    .mapToLong(CountedRange::count)
                    .sum();
        }
    }

    // Runs the program on every starting value that could end at the target, all at once. Rather than following each
    // start separately, tracks for every acc value how many starts have reached it so far, as a list of ranges with
    // constant counts.
    static RangeRun runOnRanges(List<Instruction> program, long target) {
        long bound = startBound(program, target);
        List<CountedRange> ranges = List.of(new CountedRange(-bound, bound, 1));
        int peakRanges = ranges.size();
        for (Instruction instruction : program) {
            List<CountedRange> pieces = new ArrayList<>();
            for (CountedRange range : ranges) {
                pieces.addAll(instruction.execute(range));
            }
            ranges = CountedRange.combine(pieces);
            peakRanges = Math.max(peakRanges, ranges.size());
        }
        return new RangeRun(ranges, peakRanges);
    }

    // How many starting acc values the program turns into the target.
    static long countStartingValues(List<Instruction> program, long target) {
        return runOnRanges(program, target).countEndingAt(target);
    }

    private RangeRun rangeRun;

    @Override
    public void processPartTwo() {
        rangeRun = runOnRanges(program, 2026);
    }

    @Override
    public void resultsPartTwo() {
        System.out.println("Part 2: Starting values that end at 2026: " + rangeRun.countEndingAt(2026));
        System.out.println("  Ranges at the end: " + rangeRun.ranges().size()
                + " (most at any point: " + rangeRun.peakRanges() + ")");
    }
}
