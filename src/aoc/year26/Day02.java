package aoc.year26;

import aoc.util.PuzzleApp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Day02 extends PuzzleApp {
    private final String inputFile;

    public static void main(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: Day02 [input-file]");
        }

        System.out.println("Day 2: Fulminating Farmland");
        PuzzleApp app = args.length == 1 ? new Day02(args[0]) : new Day02();
        app.run();
    }

    private static final String waypoints = "roygbvroygbv";

    public Day02() {
        this("data/year26/day02");
    }

    public Day02(String inputFile) {
        this.inputFile = inputFile;
    }

    @Override
    public String filename() {
        return inputFile;
    }

    final List<String> programs = new ArrayList<>();
    final List<Long> distances = new ArrayList<>();

    @Override
    public void parseLine(String line) {
        programs.add(line);
    }

    private long walk(String program) {
        long totalDistance = 0;
        int position = 0; // every walk starts at "r"
        for (char next : program.toCharArray()) {
            int distance = waypoints.indexOf(next, position + 1) - position;
            totalDistance += distance;
            position = (position + distance) % 6;
        }
        return totalDistance;
    }

    @Override
    public void process() {
        programs.forEach(program -> distances.add(walk(program)));
    }

    @Override
    public void results() {
        for (int i = 0; i < programs.size(); i++) {
            System.out.println(programs.get(i) + ": " + distances.get(i));
        }
    }

    final List<String> longestPrograms = new ArrayList<>();
    final List<Long> longestDistances = new ArrayList<>();

    // Taking the longest step each time means repeating the current letter while any remain (distance 6),
    // then stepping back to the nearest earlier waypoint still present, so the walk visits the letters in
    // reverse waypoint order starting from "r".
    private static final String longestWalkOrder = "rvbgyo";

    private String rearrangeForLongestWalk(String program) {
        return program.chars()
                .mapToObj(Character::toString)
                .sorted(Comparator.comparingInt(longestWalkOrder::indexOf))
                .collect(Collectors.joining());
    }

    @Override
    public void processPartTwo() {
        programs.forEach(program -> {
            String longest = rearrangeForLongestWalk(program);
            longestPrograms.add(longest);
            longestDistances.add(walk(longest));
        });
    }

    @Override
    public void resultsPartTwo() {
        for (int i = 0; i < programs.size(); i++) {
            System.out.println(programs.get(i) + " -> " + longestPrograms.get(i) + ": " + longestDistances.get(i));
        }
    }
}
