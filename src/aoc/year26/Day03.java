package aoc.year26;

import aoc.util.CharacterGrid;
import aoc.util.Loc;
import aoc.util.PuzzleApp;

import java.util.Set;

public class Day03 extends PuzzleApp {
    private final String inputFile;

    public static void main(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: Day03 [input-file]");
        }

        System.out.println("Day 3: Foggy Forest");
        PuzzleApp app = args.length == 1 ? new Day03(args[0]) : new Day03();
        app.run();
    }

    public Day03() {
        this("data/year26/day03");
    }

    public Day03(String inputFile) {
        this.inputFile = inputFile;
    }

    @Override
    public String filename() {
        return inputFile;
    }

    final CharacterGrid forest = new CharacterGrid();

    @Override
    public void parseLine(String line) {
        forest.addRow(line);
    }

    // Given two trees p and q, take p -> q as one side of a square and turn it 90 degrees: (dx, dy) becomes
    // (-dy, dx). Adding the turned side to p and q gives the other two corners; it's a square if both are trees.
    private boolean isSquare(Set<Loc> trees, Loc p, Loc q) {
        Loc side = q.difference(p);
        Loc turned = new Loc(-side.y(), side.x());
        return trees.contains(p.sum(turned)) && trees.contains(q.sum(turned));
    }

    long squareCount = 0;

    // Part 1: an unrotated square is found from its top-left tree, paired with each tree further along the
    // same row. The turned side then points straight down to the bottom corners.
    long countSquares() {
        Set<Loc> trees = forest.locateAll('#');
        long count = 0;
        for (Loc p : trees) {
            for (Loc q : trees) {
                Loc side = q.difference(p);
                if (side.y() == 0 && side.x() > 0 && isSquare(trees, p, q)) count++;
            }
        }
        return count;
    }

    @Override
    public void process() {
        squareCount = countSquares();
    }

    @Override
    public void results() {
        System.out.println("Squares: " + squareCount);
    }

    long allSquareCount = 0;

    // Part 2: rotated squares count too, so any pair of trees can be a side. Going around a square, its four
    // sides are the same step turned 0, 90, 180 and 270 degrees, and exactly one of those has dx > 0 and
    // dy >= 0. Only that one is tried, so each square is counted once. dy == 0 is the part 1 case.
    long countAllSquares() {
        Set<Loc> trees = forest.locateAll('#');
        long count = 0;
        for (Loc p : trees) {
            for (Loc q : trees) {
                Loc side = q.difference(p);
                if (side.y() >= 0 && side.x() > 0 && isSquare(trees, p, q)) count++;
            }
        }
        return count;
    }

    @Override
    public void processPartTwo() {
        allSquareCount = countAllSquares();
    }

    @Override
    public void resultsPartTwo() {
        System.out.println("All squares: " + allSquareCount);
    }
}
