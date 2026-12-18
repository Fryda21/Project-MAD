package com.example.projectmad;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;

public class SeatsTest {

    @Test
    public void sortsSeatsByRowThenNumber() {
        assertEquals(Arrays.asList("A2", "A10", "C1", "F5"),
                Seats.sorted(Arrays.asList("F5", "A10", "C1", "A2")));
    }

    @Test
    public void labelJoinsSortedSeats() {
        assertEquals("E5, E6", Seats.label(Arrays.asList("E6", "E5")));
    }

    @Test
    public void premiereHasFewerSeats() {
        assertEquals(80, Seats.rowCount(0) * Seats.perRow(0));
        assertEquals(30, Seats.rowCount(Seats.PREMIERE) * Seats.perRow(Seats.PREMIERE));
        assertEquals(3, Seats.aisleAfter(Seats.PREMIERE));
    }

    @Test
    public void showKeyIsStableAndHasNoColon() {
        assertEquals("m01_0_1_20261222_1915", Seats.showKey("m01", 0, 1, "20261222", "19:15"));
    }
}
