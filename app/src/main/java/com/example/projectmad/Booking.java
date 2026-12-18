package com.example.projectmad;

import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

/** One transaction in the Firestore collection "bookings". */
public class Booking implements Serializable {
    @Exclude public String id;
    /** null or "ticket" = movie ticket, "food" = snacks-only order (no movie, no seats). */
    public String type;
    public String userId;
    public String customerName;
    public String movieId;
    public String movieTitle;
    public String movieColor;
    public String posterUrl;
    public String cinema;
    public String studio;
    public String showDate;
    public String showTime;
    public int quantity;
    public String seats;          // e.g. "F5, F6"
    public String showKey;        // showtimes/{showKey} document that holds the taken seats
    public String addons;
    public String paymentMethod;
    public long totalPrice;
    public String bookingCode;
    public long createdAt;

    public Booking() {}

    @Exclude
    public boolean isFood() {
        return "food".equals(type);
    }

    /** Active = the show (or snack pick-up time) was less than 3 hours ago. Unknown dates count as active. */
    public static boolean isActive(Booking b, long now) {
        try {
            java.util.Date start = new java.text.SimpleDateFormat("EEE, dd MMM yyyy HH:mm", java.util.Locale.US)
                    .parse(b.showDate + " " + b.showTime);
            return start == null || start.getTime() + 3 * 60 * 60 * 1000L > now;
        } catch (java.text.ParseException | NullPointerException e) {
            return true;
        }
    }
}
