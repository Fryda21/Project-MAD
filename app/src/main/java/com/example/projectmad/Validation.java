package com.example.projectmad;

/** Input checks shared by the profile screens (plain Java, tested in ValidationTest). */
public final class Validation {
    private Validation() {}

    /** Indonesian mobile number: 08… or +628…, 10 to 13 digits in total. */
    public static boolean isValidPhone(String phone) {
        String p = phone.replace(" ", "").replace("-", "");
        if (p.startsWith("+62")) p = "0" + p.substring(3);
        return p.matches("08\\d{8,11}");
    }

    public static boolean isValidName(String name) {
        return name.trim().length() >= 3;
    }
}
