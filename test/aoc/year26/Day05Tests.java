package aoc.year26;

import aoc.year26.Day05.Button;
import aoc.year26.Day05.Operator;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day05Tests {
    @Test
    void parsesTheSixButtonsInSmallInput() {
        Day05 day = new Day05("data/year26/day05-small");
        day.parse();

        assertEquals(List.of(
                new Button(Operator.APPEND, List.of("9")),
                new Button(Operator.MULTIPLY, List.of("9")),
                new Button(Operator.DIVIDE, List.of("2")),
                new Button(Operator.REPLACE, List.of("1", "9")),
                new Button(Operator.OCT, List.of()),
                new Button(Operator.BACKSPACE, List.of())
        ), day.buttons);
    }

    @Test
    void appendButtonAddsItsDigitsToTheScreen() {
        Button append9 = Button.parse("[9]");

        assertEquals(9, append9.press(0));
        assertEquals(99, append9.press(9));
        assertEquals(1239, append9.press(123));
        assertEquals(1042, Button.parse("[42]").press(10));
    }

    @Test
    void multiplyButtonMultipliesTheScreen() {
        Button times9 = Button.parse("[*9]");

        assertEquals(0, times9.press(0));
        assertEquals(1107, times9.press(123));
    }

    @Test
    void divideButtonDropsTheRemainder() {
        Button half = Button.parse("[/2]");

        assertEquals(61, half.press(123));
        assertEquals(62, half.press(124));
        assertEquals(0, half.press(1));
    }

    @Test
    void replaceButtonReplacesEveryMatchingDigit() {
        Button oneToNine = Button.parse("[1->9]");

        assertEquals(929, oneToNine.press(121));
        assertEquals(234, oneToNine.press(234));
        // Replacing a leading digit with 0 drops it, since the screen holds a number
        assertEquals(2, Button.parse("[1->0]").press(12));
    }

    @Test
    void octButtonShowsTheScreenInOctal() {
        Button oct = Button.parse("[oct]");

        assertEquals(173, oct.press(123));
        assertEquals(255, oct.press(173));
        assertEquals(0, oct.press(0));
        assertEquals(10, oct.press(8));
    }

    @Test
    void backspaceButtonRemovesTheRightmostDigit() {
        Button bksp = Button.parse("[bksp]");

        assertEquals(12, bksp.press(123));
        assertEquals(0, bksp.press(7));
        assertEquals(0, bksp.press(0));
    }

    @Test
    void findsEveryNumberWithinThreePressesOfSmallInput() {
        Day05 day = new Day05("data/year26/day05-small");
        day.parse();

        day.process();

        String expected = """
                0: (no buttons pushed)
                1: [9][oct][bksp]
                2: [9][/2][/2]
                4: [9][/2]
                5: [9][oct][/2]
                8: [9][*9][bksp]
                9: [9]
                11: [9][oct]
                13: [9][oct][oct]
                36: [9][/2][*9]
                40: [9][*9][/2]
                49: [9][9][/2]
                81: [9][*9]
                89: [9][*9][1->9]
                99: [9][9]
                119: [9][oct][9]
                121: [9][*9][oct]
                143: [9][9][oct]
                729: [9][*9][*9]
                819: [9][*9][9]
                891: [9][9][*9]
                999: [9][9][9]
                """;
        String actual = day.reachable.entrySet().stream()
                .map(e -> Day05.describe(e.getKey(), e.getValue()) + "\n")
                .collect(Collectors.joining());
        assertEquals(expected, actual);
        assertEquals(4268, Day05.sum(day.reachable));
    }

    @Test
    void pressesNeedingMoreThanFourDigitsDoNothing() {
        assertEquals(9999, Button.parse("[9]").press(9999));   // 99999 has 5 digits
        assertEquals(1234, Button.parse("[*9]").press(1234));  // 11106 has 5 digits
        assertEquals(9999, Button.parse("[*9]").press(1111));  // exactly 4 digits is fine
        assertEquals(108, Button.parse("[*9]").press(12));    // well under the limit
    }

    @Test
    void findsEveryReachableNumberWithNoPressLimit() {
        Day05 day = new Day05("data/year26/day05-small");
        day.parse();

        day.processPartTwo();

        assertEquals(8040, day.allReachable.size());
        assertEquals(35332647, Day05.sum(day.allReachable));
    }
}
