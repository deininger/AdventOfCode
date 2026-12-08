package aoc.year26;

import aoc.util.Fraction;
import aoc.util.Loc;
import aoc.year26.Day07.At;
import aoc.year26.Day07.Between;
import aoc.year26.Day07.NamedClue;
import aoc.year26.Day07.Offset;

import java.util.Map;
import java.util.TreeMap;

// A linear equation: the sum of (coefficient x name) over its names equals the right-hand side. The x and y
// equations from one clue always have the same coefficients, so one Equation holds both: rightX is the
// right-hand side for the x coordinates and rightY for the y coordinates.
record Equation(Map<String, Fraction> coefficients, Fraction rightX, Fraction rightY) {
    // The equation a clue states, before anything is known about its names:
    //   N is at X,Y            N           = (X, Y)
    //   N is DX,DY from F      N - F       = (DX, DY)
    //   N is between A and B   2N - A - B  = (0, 0)
    static Equation of(NamedClue named) {
        Map<String, Fraction> coefficients = new TreeMap<>();
        String n = named.name();
        return switch (named.clue()) {
            case At(Loc at) -> {
                add(coefficients, n, 1);
                yield new Equation(coefficients, Fraction.of(at.x()), Fraction.of(at.y()));
            }
            case Offset(int dx, int dy, String from) -> {
                add(coefficients, n, 1);
                add(coefficients, from, -1);
                yield new Equation(coefficients, Fraction.of(dx), Fraction.of(dy));
            }
            case Between(String first, String second) -> {
                add(coefficients, n, 2);
                add(coefficients, first, -1);
                add(coefficients, second, -1);
                yield new Equation(coefficients, Fraction.ZERO, Fraction.ZERO);
            }
        };
    }

    // Adds to a name's coefficient, so a name that appears twice in a clue (like "N is between N and B")
    // ends up with one combined coefficient. A coefficient that cancels out to zero is dropped.
    private static void add(Map<String, Fraction> coefficients, String name, long amount) {
        Fraction total = coefficients.getOrDefault(name, Fraction.ZERO).plus(Fraction.of(amount));
        if (total.isZero()) coefficients.remove(name);
        else coefficients.put(name, total);
    }

    // The same equation with every solved name filled in: a solved name's term c x name becomes the number
    // c x location, which moves to the right-hand side. What's left only mentions unknown names.
    Equation substitute(Map<String, Loc> solved) {
        Map<String, Fraction> remaining = new TreeMap<>();
        Fraction x = rightX;
        Fraction y = rightY;
        for (Map.Entry<String, Fraction> term : coefficients.entrySet()) {
            Loc known = solved.get(term.getKey());
            if (known == null) {
                remaining.put(term.getKey(), term.getValue());
            } else {
                x = x.minus(term.getValue().times(Fraction.of(known.x())));
                y = y.minus(term.getValue().times(Fraction.of(known.y())));
            }
        }
        return new Equation(remaining, x, y);
    }

    // Both sides multiplied by the same number, which is still the same equation.
    Equation scaledBy(Fraction factor) {
        Map<String, Fraction> scaled = new TreeMap<>();
        coefficients.forEach((name, c) -> scaled.put(name, c.times(factor)));
        return new Equation(scaled, rightX.times(factor), rightY.times(factor));
    }

    // The same equation divided through by the pivot's coefficient, so the pivot's coefficient becomes 1.
    // It then reads "pivot = right-hand side minus the other terms", ready to be swapped in for the pivot
    // wherever it appears in another equation.
    Equation pivotOn(String pivot) {
        return scaledBy(Fraction.ONE.dividedBy(coefficients.get(pivot)));
    }

    // This equation with the pivot removed, using an equation already pivoted on it (pivot coefficient 1).
    // If the pivot's coefficient here is k, subtracting k x pivoted takes it to k - k x 1 = 0, and adjusts
    // every other term and both right-hand sides by the same multiple, so the result is still true.
    // An equation that doesn't mention the pivot is returned unchanged.
    Equation eliminate(String pivot, Equation pivoted) {
        Fraction k = coefficients.get(pivot);
        if (k == null) return this;
        Map<String, Fraction> result = new TreeMap<>(coefficients);
        pivoted.coefficients.forEach((name, c) -> {
            Fraction updated = result.getOrDefault(name, Fraction.ZERO).minus(k.times(c));
            if (updated.isZero()) result.remove(name);
            else result.put(name, updated);
        });
        return new Equation(result, rightX.minus(k.times(pivoted.rightX)), rightY.minus(k.times(pivoted.rightY)));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        coefficients.forEach((name, c) -> {
            boolean negative = c.compareTo(Fraction.ZERO) < 0;
            Fraction size = negative ? c.negate() : c;
            if (sb.isEmpty()) sb.append(negative ? "-" : "");
            else sb.append(negative ? " - " : " + ");
            if (!size.equals(Fraction.ONE)) sb.append(size);
            sb.append(name);
        });
        return (sb.isEmpty() ? "0" : sb) + " = (" + rightX + ", " + rightY + ")";
    }
}
