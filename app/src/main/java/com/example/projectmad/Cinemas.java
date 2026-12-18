package com.example.projectmad;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/** Cinema locations and showtimes. A cinema's index in ALL is used in the seat map key. */
public final class Cinemas {
    private Cinemas() {}

    public static final String[] CITIES = {"Jakarta", "Bandung", "Surabaya", "Yogyakarta"};

    /** {name, city}. Only append new rows: the index is stored in bookings. */
    public static final String[][] ALL = {
            {"Grand Cineplex Jakarta", "Jakarta"},
            {"Plaza Cinema Senayan", "Jakarta"},
            {"Kelapa Gading Movieland", "Jakarta"},
            {"Bandung Cinema Square", "Bandung"},
            {"Dago Cineplex", "Bandung"},
            {"Surabaya Grand Cinema", "Surabaya"},
            {"Tunjungan Movieland", "Surabaya"},
            {"Malioboro Cinema", "Yogyakarta"},
            {"Jogja City Cineplex", "Yogyakarta"},
    };

    public static final String[] SHOWTIMES = {"12:30", "15:00", "17:45", "19:15", "21:30"};

    /** Indexes (into ALL) of the cinemas in a city. */
    public static List<Integer> inCity(String city) {
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < ALL.length; i++) {
            if (ALL[i][1].equals(city)) result.add(i);
        }
        return result;
    }

    public static String name(int index) {
        return ALL[index][0];
    }

    /** True if a showtime today has already started (it can no longer be booked). */
    public static boolean isPast(int dayOffset, String time, Calendar now) {
        if (dayOffset > 0) return false;
        String[] hm = time.split(":");
        int minutes = Integer.parseInt(hm[0]) * 60 + Integer.parseInt(hm[1]);
        return minutes <= now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
    }
}
