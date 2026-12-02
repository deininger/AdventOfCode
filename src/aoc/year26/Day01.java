package aoc.year26;

import aoc.util.PuzzleApp;

import java.math.BigInteger;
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

        System.out.println("Day 1");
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

    final List<Integer> numbers = new ArrayList<>();
    List<Map.Entry<Integer, Long>> topFiveNumbers = List.of();
    List<Integer> mostCommonNumbers = List.of();
    List<Integer> tiedAtTopThreeCutoff = List.of();
    int topThreeTieRank;
    BigInteger productOfMostCommonNumbers;
    List<Map.Entry<Integer, Long>> leastCommonNumbersWithCounts = List.of();
    List<Integer> leastCommonNumbers = List.of();
    List<Integer> tiedAtBottomThreeCutoff = List.of();
    int bottomThreeTieRank;
    BigInteger productOfLeastCommonNumbers;

    @Override
    public void parseLine(String line) {
        numbers.add(Integer.parseInt(line));
    }

    private List<Map.Entry<Integer, Long>> rankedNumbers(boolean leastFrequentFirst) {
        Map<Integer, Long> frequencies = numbers.stream()
                .collect(Collectors.groupingBy(number -> number, Collectors.counting()));
        Comparator<Map.Entry<Integer, Long>> frequencyOrder = Map.Entry.comparingByValue();
        if (!leastFrequentFirst) {
            frequencyOrder = frequencyOrder.reversed();
        }

        return frequencies.entrySet().stream()
                .sorted(frequencyOrder.thenComparing(Map.Entry.comparingByKey()))
                .toList();
    }

    private TieAtCutoff tieAtThirdPosition(List<Map.Entry<Integer, Long>> rankedNumbers, boolean leastFrequentFirst) {
        if (rankedNumbers.size() < 3) {
            return new TieAtCutoff(List.of(), 0);
        }

        long cutoffFrequency = rankedNumbers.get(2).getValue();
        List<Integer> tiedNumbers = rankedNumbers.stream()
                .filter(entry -> entry.getValue() == cutoffFrequency)
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
        if (tiedNumbers.size() < 2) {
            return new TieAtCutoff(List.of(), 0);
        }

        long numberOfBetterRanks = rankedNumbers.stream()
                .filter(entry -> leastFrequentFirst
                        ? entry.getValue() < cutoffFrequency
                        : entry.getValue() > cutoffFrequency)
                .count();
        return new TieAtCutoff(tiedNumbers, (int) numberOfBetterRanks + 1);
    }

    @Override
    public void process() {
        List<Map.Entry<Integer, Long>> rankedNumbers = rankedNumbers(false);

        topFiveNumbers = rankedNumbers.stream()
                .limit(5)
                .toList();
        mostCommonNumbers = rankedNumbers.stream()
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();
        productOfMostCommonNumbers = mostCommonNumbers.size() == 3
                ? mostCommonNumbers.stream()
                        .map(BigInteger::valueOf)
                        .reduce(BigInteger.ONE, BigInteger::multiply)
                : null;

        TieAtCutoff tie = tieAtThirdPosition(rankedNumbers, false);
        tiedAtTopThreeCutoff = tie.numbers();
        topThreeTieRank = tie.rank();
    }

    private record TieAtCutoff(List<Integer> numbers, int rank) {}

    private String ordinal(int rank) {
        int lastTwoDigits = rank % 100;
        String suffix = lastTwoDigits >= 11 && lastTwoDigits <= 13
                ? "th"
                : switch (rank % 10) {
                    case 1 -> "st";
                    case 2 -> "nd";
                    case 3 -> "rd";
                    default -> "th";
                };
        return rank + suffix;
    }

    @Override
    public void results() {
        System.out.println("Five most common integers:");
        topFiveNumbers.forEach(entry ->
                System.out.println(entry.getKey() + ": " + entry.getValue() + " occurrences"));
        if (tiedAtTopThreeCutoff.size() > 1) {
            System.out.println("Alert: tie for " + ordinal(topThreeTieRank) + " place between " + tiedAtTopThreeCutoff);
        }
        if (productOfMostCommonNumbers != null) {
            System.out.println("Product of the three values: " + productOfMostCommonNumbers);
        } else {
            System.out.println("Cannot calculate the product: fewer than three distinct integers were found.");
        }
    }

    @Override
    public void processPartTwo() {
        List<Map.Entry<Integer, Long>> rankedNumbers = rankedNumbers(true);
        leastCommonNumbersWithCounts = rankedNumbers.stream()
                .limit(3)
                .toList();
        leastCommonNumbers = leastCommonNumbersWithCounts.stream()
                .map(Map.Entry::getKey)
                .toList();
        productOfLeastCommonNumbers = leastCommonNumbers.size() == 3
                ? leastCommonNumbers.stream()
                        .map(BigInteger::valueOf)
                        .reduce(BigInteger.ONE, BigInteger::multiply)
                : null;

        TieAtCutoff tie = tieAtThirdPosition(rankedNumbers, true);
        tiedAtBottomThreeCutoff = tie.numbers();
        bottomThreeTieRank = tie.rank();
    }

    @Override
    public void resultsPartTwo() {
        System.out.println("Three least common integers:");
        leastCommonNumbersWithCounts.forEach(entry ->
                System.out.println(entry.getKey() + ": " + entry.getValue() + " occurrences"));
        if (tiedAtBottomThreeCutoff.size() > 1) {
            System.out.println("Alert: tie at " + ordinal(bottomThreeTieRank)
                    + " least-frequent rank between " + tiedAtBottomThreeCutoff);
        }
        if (productOfLeastCommonNumbers != null) {
            System.out.println("Product of the three values: " + productOfLeastCommonNumbers);
        } else {
            System.out.println("Cannot calculate the product: fewer than three distinct integers were found.");
        }
    }
}
