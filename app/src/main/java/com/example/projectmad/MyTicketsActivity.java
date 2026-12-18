package com.example.projectmad;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/** "My Orders" tab: the user's orders from Firestore, split into movie tickets / food and active / history. */
public class MyTicketsActivity extends AppCompatActivity {

    private final List<Booking> bookings = new ArrayList<>();
    private ListView listTickets;
    private View progress, emptyState;
    private TextView tvEmpty, tvEmptyTitle;
    private boolean showActive = true;
    private boolean showFood = false;
    private boolean loadFailed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_tickets);

        listTickets = findViewById(R.id.listTickets);
        progress = findViewById(R.id.progress);
        emptyState = findViewById(R.id.emptyState);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvEmptyTitle = findViewById(R.id.tvEmptyTitle);
        findViewById(R.id.btnBrowse).setOnClickListener(v -> {
            if (showFood) startActivity(new Intent(this, FoodOrderActivity.class));
            else finish();   // Home is underneath
        });
        NavBar.setup(this, R.id.nav_orders);
        setupChips(R.id.filterGroup, new String[]{"Active orders", "Order history"}, first -> showActive = first);
        setupChips(R.id.typeGroup, new String[]{"Movie tickets", "Food & drinks"}, first -> showFood = !first);

        listTickets.setOnItemClickListener((parent, view, position, id) -> {
            Booking selected = (Booking) parent.getItemAtPosition(position);
            Intent intent = new Intent(this, TicketSummaryActivity.class);
            intent.putExtra(TicketSummaryActivity.EXTRA_BOOKING, selected);
            intent.putExtra(TicketSummaryActivity.EXTRA_FROM_HISTORY, true);
            startActivity(intent);
        });
    }

    /** Two-choice chip row; onChange gets true when the first chip is picked. */
    private void setupChips(int groupId, String[] labels, java.util.function.Consumer<Boolean> onChange) {
        ChipGroup group = findViewById(groupId);
        for (int i = 0; i < labels.length; i++) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip, group, false);
            chip.setId(View.generateViewId());
            chip.setText(labels[i]);
            chip.setTag(i == 0);
            group.addView(chip);
            if (i == 0) chip.setChecked(true);
        }
        group.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) return;
            onChange.accept((Boolean) g.findViewById(ids.get(0)).getTag());
            showList();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTickets();
    }

    private void loadTickets() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        progress.setVisibility(View.VISIBLE);
        emptyState.setVisibility(View.GONE);

        // Only this user's tickets (matches the Firestore Rules)
        FirebaseFirestore.getInstance().collection("bookings")
                .whereEqualTo("userId", user.getUid())
                .get()
                .addOnCompleteListener(this, task -> {
                    progress.setVisibility(View.GONE);
                    bookings.clear();
                    loadFailed = !task.isSuccessful() || task.getResult() == null;
                    if (!loadFailed) {
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            Booking b = doc.toObject(Booking.class);
                            b.id = doc.getId();
                            bookings.add(b);
                        }
                        // Newest first (sorted on the phone so no composite index is needed)
                        bookings.sort((a, b) -> Long.compare(b.createdAt, a.createdAt));
                    }
                    showList();
                });
    }

    private void showList() {
        long now = System.currentTimeMillis();
        List<Booking> shown = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.isFood() == showFood && Booking.isActive(b, now) == showActive) shown.add(b);
        }
        listTickets.setAdapter(new BookingAdapter(this, shown));
        emptyState.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
        if (loadFailed) {
            tvEmptyTitle.setText("Could not load orders");
            tvEmpty.setText("Check your internet connection and try again.");
        } else if (showFood) {
            tvEmptyTitle.setText(showActive ? "No snacks to pick up" : "No food orders yet");
            tvEmpty.setText("Order popcorn and drinks without buying a ticket.");
        } else if (showActive) {
            tvEmptyTitle.setText("No active orders");
            tvEmpty.setText("Tickets for upcoming shows will appear here.");
        } else {
            tvEmptyTitle.setText("No order history yet");
            tvEmpty.setText("Tickets for shows you have watched will appear here.");
        }
        ((TextView) findViewById(R.id.btnBrowse)).setText(showFood ? "ORDER SNACKS" : "SEE WHAT'S PLAYING");
    }
}
