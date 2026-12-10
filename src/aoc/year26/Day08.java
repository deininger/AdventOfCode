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

    // One growth step: the step letters starting from the step-th letter, reversed and added to the end.
    // Letters are counted from 1 in the puzzle, but positions from 0 in Java, hence the -1.
    static void grow(StringBuilder text, int step) {
        String piece = text.substring(step - 1, step - 1 + step);
        text.append(new StringBuilder(piece).reverse());
    }

    // Grows the seed one step at a time until it reaches the given length.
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
            index = 2 * step - 2 - j;
        }
        return seed.charAt((int) index);
    }

    // The step whose added piece contains this index: the smallest k with seedLength + k(k+1)/2 > index.
    static long stepThatAdded(int seedLength, long index) {
        long k = (long) Math.sqrt(2.0 * (index - seedLength)); // close; double isn't exact, so adjust
        while (k > 0 && seedLength + (k - 1) * k / 2 > index) k--;
        while (seedLength + k * (k + 1) / 2 <= index) k++;
        return k;
    }

    static String passwordAt(String seed, long start, int length) {
        StringBuilder password = new StringBuilder();
        for (long i = start - 1; i < start - 1 + length; i++) { // the puzzle counts letters from 1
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
