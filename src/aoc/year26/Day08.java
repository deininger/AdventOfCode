package aoc.year26;

import aoc.util.PuzzleApp;

public class Day08 extends PuzzleApp {
    private final String inputFile;

    public static void main(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: Day08 [input-file]");
        }

        System.out.println("Day 8: Word Pass");
        PuzzleApp app = args.length == 1 ? new Day08(args[0]) : new Day08();
        app.run();
    }

    public Day08() {
        this("data/year26/day08");
    }

    public Day08(String inputFile) {
        this.inputFile = inputFile;
    }

    @Override
    public String filename() {
        return inputFile;
    }

    String seed;
    int start;
    int length;

    // Each line is "Label: value".
    @Override
    public void parseLine(String line) {
        String[] parts = line.split(": ", 2);
        switch (parts[0]) {
            case "Seed" -> seed = parts[1];
            case "Password start" -> start = Integer.parseInt(parts[1]);
            case "Password length" -> length = Integer.parseInt(parts[1]);
            default -> throw new IllegalArgumentException("Unexpected line: " + line);
        }
    }

    // The step letters starting from the step-th letter, reversed and added to the end.
    static void grow(StringBuilder text, int step) {
        String piece = text.substring(step - 1, step - 1 + step);
        text.append(new StringBuilder(piece).reverse());
    }

    // Grows the seed one step at a time until it reaches the given length, or more.
    static String growTo(String seed, int minLength) {
        StringBuilder text = new StringBuilder(seed);
        for (int step = 1; text.length() < minLength; step++) {
            grow(text, step);
        }
        return text.toString();
    }

    // The letter at the given index (counting from 0) of the fully grown string, without building it.
    // Step k appends letters k-1 .. 2k-2 reversed, so the j-th letter it adds is a copy of letter 2k-2-j.
    // Follow those copies back until the index lands in the seed.
    static char letterAt(String seed, long index) {
        int seedLength = seed.length();
        while (index >= seedLength) {
            long step = stepThatAdded(seedLength, index);
            long pieceStart = seedLength + (step - 1) * step / 2; // length before this step
            long j = index - pieceStart;
            index = 2 * step - 2 - j; // tracking the piece back to the letter it copied from the previous step.
            // We will stay in the loop until we've stepped back to the seed, which is guaranteed to happen because each step adds letters that are copies of earlier letters.
        }
        return seed.charAt((int) index);
    }

    // The step whose added piece contains this index: the smallest k with seedLength + k(k+1)/2 > index.
    // The amount of letters added at step k is k, and the total length after step k is:
    // seedLength + 1 + 2 + ... + k = seedLength + k(k+1)/2.
    static long stepThatAdded(int seedLength, long index) {
        long k = 0; // We could make an educated guess based on the quadratic formula, but this is fast enough.
        while (seedLength + k * (k + 1) / 2 <= index) k++; // increase until the piece is big enough
        return k;
    }

    // The Part 2 approach: don't build the string, figure out the letters algorithmically.
    static String passwordAt(String seed, long start, int length) {
        StringBuilder password = new StringBuilder();
        for (long i = start - 1; i < start - 1 + length; i++) {
            password.append(letterAt(seed, i));
        }
        return password.toString();
    }

    String password;

    @Override
    public void process() {
        int from = start - 1; // the puzzle counts letters from 1
        String text = growTo(seed, from + length);
        password = text.substring(from, from + length);
    }

    @Override
    public void results() {
        System.out.println("Seed: " + seed + ", start: " + start + ", length: " + length);
        System.out.println("Password: " + password);
    }

    static final long PART_TWO_SHIFT = 100_000_000_000_000L;

    String passwordTwo;

    @Override
    public void processPartTwo() {
        passwordTwo = passwordAt(seed, start + PART_TWO_SHIFT, length);
    }

    @Override
    public void resultsPartTwo() {
        System.out.println("Password two: " + passwordTwo);
    }
}
