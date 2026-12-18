package com.example.projectmad;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Studio seat layouts. Regular 2D and IMAX: rows A-H, 10 per row. Premiere: rows A-E, 6 per row. Aisle in the middle. */
public final class Seats {
    public static final String[] ROWS = {"A", "B", "C", "D", "E", "F", "G", "H"};
    public static final int PREMIERE = 2;   // index in PriceCalculator.STUDIOS

    private Seats() {}

    public static int rowCount(int studio) {
        return studio == PREMIERE ? 5 : ROWS.length;
    }

    public static int perRow(int studio) {
        return studio == PREMIERE ? 6 : 10;
    }

    public static int aisleAfter(int studio) {
        return perRow(studio) / 2;
    }

    /** Sorts seat codes naturally: A2 before A10, all of row A before row B. */
    public static List<String> sorted(List<String> seats) {
        List<String> copy = new ArrayList<>(seats);
        Collections.sort(copy, (a, b) -> {
            int row = a.substring(0, 1).compareTo(b.substring(0, 1));
            if (row != 0) return row;
            return Integer.compare(Integer.parseInt(a.substring(1)), Integer.parseInt(b.substring(1)));
        });
        return copy;
    }

    /** "F5, F6" */
    public static String label(List<String> seats) {
        StringBuilder sb = new StringBuilder();
        for (String seat : sorted(seats)) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(seat);
        }
        return sb.toString();
    }

    /** One Firestore document per show, e.g. "m01_0_1_20261222_1915", holding its taken seats. */
    public static String showKey(String movieId, int cinema, int studio, String dateKey, String time) {
        return movieId + "_" + cinema + "_" + studio + "_" + dateKey + "_" + time.replace(":", "");
    }
}
