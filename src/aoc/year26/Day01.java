package aoc.year26;

import aoc.util.PuzzleApp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Day01 extends PuzzleApp {
    private final String inputFile;

    public static void main(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: Day01 [input-file]");
        }

        System.out.println("Day 1: Dusty Shed");
        PuzzleApp app = args.length == 1 ? new Day01(args[0]) : new Day01();
        app.run();
    }

    public Day01() {
        this("data/year26/day01");
    }

    public Day01(String inputFile) {
        this.inputFile = inputFile;
    }

    @Override
    public String filename() {
        return inputFile;
    }

    final List<Long> numbers = new ArrayList<>();
    List<Long> mostCommonNumbers = List.of();
    long productOfMostCommonNumbers;
    List<Long> leastCommonNumbers = List.of();
    long productOfLeastCommonNumbers;

    @Override
    public void parseLine(String line) {
        numbers.add(Long.parseLong(line));
    }

    private List<Long> firstThreeByFrequency(boolean leastFrequentFirst) {
        Map<Long, Long> frequencies = numbers.stream()
                .collect(Collectors.groupingBy(number -> number, Collectors.counting()));
        Comparator<Map.Entry<Long, Long>> frequencyOrder = Map.Entry.comparingByValue();
        if (!leastFrequentFirst) {
            frequencyOrder = frequencyOrder.reversed();
        }

        return frequencies.entrySet().stream()
                .sorted(frequencyOrder.thenComparing(Map.Entry.comparingByKey()))
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();
    }

    private long product(List<Long> values) {
        return values.stream().reduce(1L, (a, b) -> a * b);
    }

    @Override
    public void process() {
        mostCommonNumbers = firstThreeByFrequency(false);
        productOfMostCommonNumbers = product(mostCommonNumbers);
    }

    @Override
    public void results() {
        System.out.println("Three most common integers: " + mostCommonNumbers);
        System.out.println("Product of the three values: " + productOfMostCommonNumbers);
    }

    @Override
    public void processPartTwo() {
        leastCommonNumbers = firstThreeByFrequency(true);
        productOfLeastCommonNumbers = product(leastCommonNumbers);
    }

    @Override
    public void resultsPartTwo() {
        System.out.println("Three least common integers: " + leastCommonNumbers);
        System.out.println("Product of the three values: " + productOfLeastCommonNumbers);
    }
}
