package com.example.projectmad;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Calendar;

public class CinemasTest {
    @Test
    public void everyCityHasCinemas() {
        for (String city : Cinemas.CITIES) assertTrue(city, Cinemas.inCity(city).size() >= 2);
        assertEquals("Grand Cineplex Jakarta", Cinemas.name(Cinemas.inCity("Jakarta").get(0)));
    }

    @Test
    public void pastShowtimesOnlyToday() {
        Calendar now = Calendar.getInstance();
        now.set(Calendar.HOUR_OF_DAY, 16);
        now.set(Calendar.MINUTE, 0);
        assertTrue(Cinemas.isPast(0, "15:00", now));
        assertFalse(Cinemas.isPast(0, "17:45", now));
        assertFalse(Cinemas.isPast(1, "12:30", now));
    }
}
