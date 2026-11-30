package tn.isim.gestionnairetaches.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ProgressCalculatorTest {
    @Test
    public void threeOutOfFourIs75() { assertEquals(75, ProgressCalculator.percent(3, 4)); }

    @Test
    public void noTaskIsZero() { assertEquals(0, ProgressCalculator.percent(0, 0)); }

    @Test
    public void allDoneIs100() { assertEquals(100, ProgressCalculator.percent(5, 5)); }
}
