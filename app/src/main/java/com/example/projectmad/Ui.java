package com.example.projectmad;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.core.graphics.ColorUtils;

/** Small helpers shared by several Activities. */
public final class Ui {
    private Ui() {}

    private static final String PREFS = "cinema_ticket_prefs";
    private static final String KEY_REMEMBER = "remember_me";

    /** "Remember me" on the login screen: if off, the session is cleared on the next app start. */
    public static void setRememberMe(Context context, boolean remember) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_REMEMBER, remember).apply();
    }

    public static boolean isRememberMe(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_REMEMBER, true);
    }

    /** City chosen in the location pill on Home (used to list cinemas). */
    public static String getCity(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("city", Cinemas.CITIES[0]);
    }

    public static void setCity(Context context, String city) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("city", city).apply();
    }

    public static String text(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    /** Show loading and disable the button so it cannot be tapped twice. */
    public static void setLoading(View button, ProgressBar progress, boolean loading) {
        button.setEnabled(!loading);
        button.setAlpha(loading ? 0.5f : 1f);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    public static int parseColor(String hex) {
        try {
            return Color.parseColor(hex);
        } catch (RuntimeException e) {
            return Color.parseColor("#3A47D5");
        }
    }

    /** Gradient poster built from the movie colour (fallback when there is no poster photo). */
    public static void applyPoster(View view, String hex) {
        int base = parseColor(hex);
        int dark = ColorUtils.blendARGB(base, Color.parseColor("#0D0E15"), 0.75f);
        view.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{base, dark}));
    }
}
