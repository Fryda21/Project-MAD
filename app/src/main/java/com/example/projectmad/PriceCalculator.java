package com.example.projectmad;

import java.text.NumberFormat;
import java.util.Locale;

/** All ticket price rules live here so they can be unit-tested without an emulator. */
public final class PriceCalculator {
    public static final String[] STUDIOS = {"Regular 2D", "IMAX", "Premiere"};
    public static final int[] STUDIO_PRICES = {40000, 75000, 120000};
    /** Snack menu: add-ons on the booking form, and the Snacks page (food without a ticket). */
    public static final String[] MENU = {"Popcorn & Soda Combo", "French Fries & Soda", "Nachos & Cheese", "Hot Dog & Iced Tea"};
    public static final int[] MENU_PRICES = {45000, 30000, 35000, 40000};
    /** Menu photos from Wikimedia Commons (credits in README), loaded with Glide like the posters. */
    public static final String[] MENU_PHOTOS = {
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c7/Bowl_of_Popcorn_%28Unsplash%29.jpg/330px-Bowl_of_Popcorn_%28Unsplash%29.jpg",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/83/French_Fries.JPG/330px-French_Fries.JPG",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c3/Nachos-cheese_%28cropped%29.jpg/330px-Nachos-cheese_%28cropped%29.jpg",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/fb/Hotdog_-_Evan_Swigart.jpg/330px-Hotdog_-_Evan_Swigart.jpg"};
    public static final int MIN_TICKETS = 1;
    public static final int MAX_TICKETS = 10;

    private PriceCalculator() {}

    /** Total = studio price x number of tickets + each checked add-on (charged once per order). */
    public static long total(int studioIndex, int quantity, boolean[] addons) {
        if (studioIndex < 0 || studioIndex >= STUDIO_PRICES.length) {
            throw new IllegalArgumentException("Unknown studio: " + studioIndex);
        }
        if (quantity < MIN_TICKETS || quantity > MAX_TICKETS) {
            throw new IllegalArgumentException("Number of tickets must be 1-10: " + quantity);
        }
        long sum = (long) STUDIO_PRICES[studioIndex] * quantity;
        for (int i = 0; i < addons.length; i++) if (addons[i]) sum += MENU_PRICES[i];
        return sum;
    }

    /** Snacks-only order: sum of price x quantity for each menu item. */
    public static long foodTotal(int[] quantities) {
        long sum = 0;
        for (int i = 0; i < quantities.length; i++) {
            if (quantities[i] < 0) throw new IllegalArgumentException("Negative quantity");
            sum += (long) MENU_PRICES[i] * quantities[i];
        }
        return sum;
    }

    /** 125000 -> "Rp125.000" */
    public static String rupiah(long amount) {
        NumberFormat format = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
        return "Rp" + format.format(amount);
    }
}
