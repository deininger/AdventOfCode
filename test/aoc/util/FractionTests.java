package aoc.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FractionTests {
    @Test
    void keepsLowestTermsWithAPositiveDenominator() {
        assertEquals(new Fraction(1, 2), new Fraction(2, 4));
        assertEquals(new Fraction(-1, 2), new Fraction(1, -2));
        assertEquals(Fraction.ZERO, new Fraction(0, -5));
        assertEquals("-1/2", new Fraction(3, -6).toString());
        assertEquals("7", Fraction.of(7).toString());
    }

    @Test
    void doesArithmetic() {
        Fraction half = new Fraction(1, 2);
        Fraction third = new Fraction(1, 3);

        assertEquals(new Fraction(5, 6), half.plus(third));
        assertEquals(new Fraction(1, 6), half.minus(third));
        assertEquals(new Fraction(1, 6), half.times(third));
        assertEquals(new Fraction(3, 2), half.dividedBy(third));
        assertTrue(half.plus(half).isWhole());
    }

    @Test
    void refusesToDivideByZero() {
        assertThrows(ArithmeticException.class, () -> Fraction.ONE.dividedBy(Fraction.ZERO));
    }
}
