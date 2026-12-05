package aoc.year26;

import aoc.util.PuzzleApp;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Day05 extends PuzzleApp {
    private final String inputFile;

    public static void main(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: Day05 [input-file]");
        }

        System.out.println("Day 5: Rhythmic Factory");
        PuzzleApp app = args.length == 1 ? new Day05(args[0]) : new Day05();
        app.run();
    }

    public Day05() {
        this("data/year26/day05");
    }

    public Day05(String inputFile) {
        this.inputFile = inputFile;
    }

    @Override
    public String filename() {
        return inputFile;
    }

    // Each operator matches the text between a button's brackets; capture groups are its operands.
    enum Operator {
        APPEND("(\\d+)"),           // [A]
        MULTIPLY("\\*(\\d+)"),      // [*A]
        DIVIDE("/(\\d+)"),          // [/A]
        REPLACE("(\\d+)->(\\d+)"),  // [A->B]
        OCT("oct"),                 // [oct]
        BACKSPACE("bksp");          // [bksp]

        final Pattern pattern;

        Operator(String regex) {
            this.pattern = Pattern.compile("\\[" + regex + "]");
        }
    }

    record Button(Operator operator, List<String> operands) {
        static Button parse(String label) {
            for (Operator operator : Operator.values()) {
                Matcher m = operator.pattern.matcher(label);
                if (m.matches()) {
                    List<String> operands = new ArrayList<>();
                    for (int g = 1; g <= m.groupCount(); g++) operands.add(m.group(g));
                    return new Button(operator, operands);
                }
            }
            throw new IllegalArgumentException("Unknown button: " + label);
        }

        static final long MAX_SCREEN = 9999;  // the screen shows at most 4 digits

        // Returns the screen value after pressing this button.
        long press(long screen) {
            long result = switch (operator) {
                case APPEND -> Long.parseLong(screen == 0 ? operands.getFirst() : screen + operands.getFirst());
                case MULTIPLY -> Math.multiplyExact(screen, Long.parseLong(operands.getFirst()));
                case DIVIDE -> screen / Long.parseLong(operands.getFirst());  // integer division drops the remainder
                case REPLACE -> Long.parseLong(String.valueOf(screen).replace(operands.get(0), operands.get(1)));
                case OCT -> Long.parseLong(Long.toOctalString(screen));  // the octal digits, read back as decimal
                case BACKSPACE -> screen / 10;  // drops the rightmost digit; a single digit becomes 0
            };
            return result > MAX_SCREEN ? screen : result;
        }

        @Override
        public String toString() {
            return switch (operator) {
                case APPEND -> "[" + operands.getFirst() + "]";
                case MULTIPLY -> "[*" + operands.getFirst() + "]";
                case DIVIDE -> "[/" + operands.getFirst() + "]";
                case REPLACE -> "[" + operands.get(0) + "->" + operands.get(1) + "]";
                case OCT -> "[oct]";
                case BACKSPACE -> "[bksp]";
            };
        }
    }

    final List<Button> buttons = new ArrayList<>();

    @Override
    public void parseLine(String line) {
        for (String label : line.trim().split("\\s+")) {
            buttons.add(Button.parse(label));
        }
    }

    // Starting from 0, explore all reachable screen values by pressing buttons up to maxPresses times.
    // Each iteration of the outer loop explores one more press, and the inner loops explore all buttons from all reachable values.
    // Found values are stored in a map from the value to the sequence of buttons that produced it.
    // Frontier is the list of new (not already in found) values found in the previous iteration, which are the only ones that can produce new values.
    // Frontier will eventually be empty, which will happen when no new values were produced in an iteration.
    Map<Long, List<Button>> explore(int maxPresses) {
        Map<Long, List<Button>> found = new TreeMap<>();
        found.put(0L, List.of());
        List<Long> frontier = List.of(0L);
        System.out.println("Frontier after 0 presses: " + frontier.size());
        for (int presses = 1; presses <= maxPresses && !frontier.isEmpty(); presses++) {
            List<Long> next = new ArrayList<>();
            for (long screen : frontier) {
                for (Button button : buttons) {
                    long result = button.press(screen);
                    if (found.containsKey(result)) continue;
                    List<Button> pressed = new ArrayList<>(found.get(screen));
                    pressed.add(button);
                    found.put(result, pressed);
                    next.add(result);
                }
            }
            frontier = next;
            System.out.println("Frontier after " + presses + " presses: " + frontier.size());
        }
        return found;
    }

    static final int MAX_PRESSES = 3;

    Map<Long, List<Button>> reachable = Map.of();

    @Override
    public void process() {
        reachable = explore(MAX_PRESSES);
    }

    static long sum(Map<Long, List<Button>> numbers) {
        return numbers.keySet().stream().mapToLong(Long::longValue).sum();
    }

    static String describe(long number, List<Button> pressed) {
        String sequence = pressed.isEmpty() ? "(no buttons pushed)"
                : pressed.stream().map(Button::toString).collect(Collectors.joining());
        return number + ": " + sequence;
    }

    @Override
    public void results() {
        reachable.forEach((number, pressed) -> System.out.println(describe(number, pressed)));
        System.out.println("Reachable numbers: " + reachable.size());
        System.out.println("Sum of reachable numbers: " + sum(reachable));
    }

    Map<Long, List<Button>> allReachable = Map.of();

    @Override
    public void processPartTwo() {
        allReachable = explore((int) Button.MAX_SCREEN); // we never need more than 9999 presses, because the screen shows at most 4 digits
    }

    @Override
    public void resultsPartTwo() {
        System.out.println("Part 2: All reachable numbers: " + allReachable.size());
        System.out.println("Part 2: Sum of all reachable numbers: " + sum(allReachable));
    }
}
