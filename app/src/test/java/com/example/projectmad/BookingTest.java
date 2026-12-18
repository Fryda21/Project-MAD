package com.example.projectmad;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class BookingTest {
    private static Booking show(String date, String time) {
        Booking b = new Booking();
        b.showDate = date;
        b.showTime = time;
        return b;
    }

    private static long at(String text) throws Exception {
        return new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.US).parse(text).getTime();
    }

    @Test
    public void showStillRunningIsActive() throws Exception {
        assertTrue(Booking.isActive(show("Fri, 18 Dec 2026", "19:15"), at("18 Dec 2026 21:00")));
    }

    @Test
    public void finishedShowGoesToHistory() throws Exception {
        assertFalse(Booking.isActive(show("Fri, 18 Dec 2026", "12:30"), at("18 Dec 2026 16:00")));
    }

    @Test
    public void foodOrderActiveForThreeHoursAfterPaying() throws Exception {
        Booking food = new Booking();
        food.type = "food";
        food.showDate = "Fri, 18 Dec 2026";   // snacks-only orders use the time they were paid
        food.showTime = "11:00";
        assertTrue(Booking.isActive(food, at("18 Dec 2026 13:59")));
        assertFalse(Booking.isActive(food, at("18 Dec 2026 14:01")));
    }

    @Test
    public void unreadableDateStaysActive() throws Exception {
        assertTrue(Booking.isActive(show(null, null), at("18 Dec 2026 16:00")));
    }
}
