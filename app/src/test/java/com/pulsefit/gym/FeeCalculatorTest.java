package com.pulsefit.gym;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class FeeCalculatorTest {

    @Test
    public void oneMonthHasNoDiscount() {
        assertEquals(15_000, FeeCalculator.total("Basic", 1, false, false));
    }

    @Test
    public void discountStartsAtEachBoundary() {
        assertEquals(0, FeeCalculator.discountPercent(2));
        assertEquals(5, FeeCalculator.discountPercent(3));
        assertEquals(5, FeeCalculator.discountPercent(5));
        assertEquals(10, FeeCalculator.discountPercent(6));
        assertEquals(10, FeeCalculator.discountPercent(11));
        assertEquals(15, FeeCalculator.discountPercent(12));
    }

    @Test
    public void extrasAreChargedEveryMonth() {
        assertEquals(259_200, FeeCalculator.total("Standard", 6, true, true));
    }

    @Test
    public void premiumYearGetsFifteenPercentOff() {
        assertEquals(408_000, FeeCalculator.total("Premium", 12, false, false));
    }

    @Test
    public void monthsOutsideRangeAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> FeeCalculator.total("Basic", 0, false, false));
        assertThrows(IllegalArgumentException.class,
                () -> FeeCalculator.total("Basic", 25, false, false));
    }

    @Test
    public void moneyShowsThreeDecimals() {
        assertEquals("OMR 259.200", FeeCalculator.format(259_200));
        assertEquals("OMR 0.005", FeeCalculator.format(5));
    }
}
