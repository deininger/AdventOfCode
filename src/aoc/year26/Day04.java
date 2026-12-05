package aoc.year26;

import aoc.util.PuzzleApp;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Day04 extends PuzzleApp {
    private final String inputFile;

    public static void main(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: Day04 [input-file]");
        }

        System.out.println("Day 4: Perilous Pier");
        PuzzleApp app = args.length == 1 ? new Day04(args[0]) : new Day04();
        app.run();
    }

    public Day04() {
        this("data/year26/day04");
    }

    public Day04(String inputFile) {
        this.inputFile = inputFile;
    }

    @Override
    public String filename() {
        return inputFile;
    }

    final List<String> lines = new ArrayList<>();

    @Override
    public void parseLine(String line) {
        lines.add(line);
    }

    // A sequence of length p repeated reproduces the line if every position i matches position i % p of the
    // sequence. So p works when, within each group of positions sharing the same i % p, all the known colors
    // agree; '?' matches anything. The line itself always works, so the answer is at most its length.
    long calculate(String line) {
        for (int p = 1; p < line.length(); p++) {
            if (repeatsWith(line, p)) return p;
        }
        return line.length();
    }

    private boolean repeatsWith(String line, int p) {
        char[] sequence = new char[p];
        Arrays.fill(sequence, '?');
        for (int i = 0; i < line.length(); i++) {
            char color = line.charAt(i);
            if (color == '?') continue;
            if (sequence[i % p] == '?') sequence[i % p] = color;
            else if (sequence[i % p] != color) return false;
        }
        return true;
    }

    long total = 0;

    @Override
    public void process() {
        total = lines.stream().mapToLong(this::calculate).sum();
    }

    @Override
    public void results() {
        System.out.println("Total: " + total);
    }

    long wholeFileLength = 0;

    // Part 2: the whole file is one long line.
    @Override
    public void processPartTwo() {
        wholeFileLength = calculate(String.join("", lines));
    }

    @Override
    public void resultsPartTwo() {
        System.out.println("Whole file: " + wholeFileLength);
    }
}
