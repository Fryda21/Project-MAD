package com.example.projectmad;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PriceCalculatorTest {

    @Test
    public void regularTicketsOnly() {
        assertEquals(80000, PriceCalculator.total(0, 2, new boolean[4]));
    }

    @Test
    public void imaxWithBothAddonsChargesAddonsOncePerOrder() {
        // 3 x 75.000 + 45.000 + 30.000
        assertEquals(300000, PriceCalculator.total(1, 3, new boolean[]{true, true, false, false}));
    }

    @Test
    public void premiereMaxTickets() {
        assertEquals(1200000, PriceCalculator.total(2, 10, new boolean[4]));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsZeroTickets() {
        PriceCalculator.total(0, 0, new boolean[4]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMoreThanTenTickets() {
        PriceCalculator.total(0, 11, new boolean[4]);
    }

    @Test
    public void allFourAddonsAdded() {
        // 40.000 + 45.000 + 30.000 + 35.000 + 40.000
        assertEquals(190000, PriceCalculator.total(0, 1, new boolean[]{true, true, true, true}));
    }

    @Test
    public void foodOrderWithoutTicket() {
        // 2 x 45.000 + 1 x 35.000
        assertEquals(125000, PriceCalculator.foodTotal(new int[]{2, 0, 1, 0}));
    }

    @Test
    public void formatsRupiah() {
        assertEquals("Rp125.000", PriceCalculator.rupiah(125000));
    }
}
