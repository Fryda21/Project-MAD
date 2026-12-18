package com.example.projectmad;

import android.app.Activity;
import android.content.Intent;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Bottom navigation shared by the three tab screens (Home, My Orders, Profile).
 * Each tab is its own Activity, opened with an explicit Intent. Home stays at the bottom
 * of the back stack, so Back from any other tab returns to Home.
 */
public final class NavBar {
    private NavBar() {}

    public static void setup(Activity activity, int selectedId) {
        BottomNavigationView nav = activity.findViewById(R.id.bottomNav);
        nav.setSelectedItemId(selectedId);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedId) return true;
            if (id == R.id.nav_home) {
                activity.finish();                       // Home is underneath
            } else {
                Class<?> target = id == R.id.nav_orders ? MyTicketsActivity.class : ProfileActivity.class;
                Intent intent = new Intent(activity, target);
                intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                activity.startActivity(intent);
                if (!(activity instanceof MainActivity)) activity.finish();   // keep one tab above Home
            }
            activity.overridePendingTransition(0, 0);
            return false;   // the new screen shows its own selected tab
        });
    }
}
