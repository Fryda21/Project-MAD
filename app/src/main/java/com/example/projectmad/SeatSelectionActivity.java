package com.example.projectmad;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * Seat map for one show. Taken seats come from Firestore "showtimes/{showKey}".
 * Returns the chosen seats to BookingFormActivity with setResult().
 */
public class SeatSelectionActivity extends AppCompatActivity {

    public static final String EXTRA_SHOW_KEY = "showKey";
    public static final String EXTRA_QUANTITY = "quantity";
    public static final String EXTRA_SUBTITLE = "subtitle";
    public static final String EXTRA_SEATS = "seats";
    public static final String EXTRA_STUDIO = "studio";

    private final ArrayList<String> selected = new ArrayList<>();
    private int quantity;
    private TextView tvHint, tvSelected;
    private MaterialButton btnConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seat_selection);

        Intent intent = getIntent();
        String showKey = intent.getStringExtra(EXTRA_SHOW_KEY);
        quantity = intent.getIntExtra(EXTRA_QUANTITY, 1);
        ArrayList<String> preselected = intent.getStringArrayListExtra(EXTRA_SEATS);
        if (preselected != null && preselected.size() == quantity) selected.addAll(preselected);
        if (showKey == null) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvSubtitle)).setText(intent.getStringExtra(EXTRA_SUBTITLE));
        findViewById(R.id.legendSelected).setSelected(true);
        findViewById(R.id.legendTaken).setEnabled(false);
        tvHint = findViewById(R.id.tvHint);
        tvSelected = findViewById(R.id.tvSelected);
        btnConfirm = findViewById(R.id.btnConfirm);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnClear).setOnClickListener(v -> clearPicks());
        btnConfirm.setOnClickListener(v -> {
            Intent result = new Intent();
            result.putStringArrayListExtra(EXTRA_SEATS, new ArrayList<>(Seats.sorted(selected)));
            setResult(RESULT_OK, result);
            finish();
        });
        updateBottomBar();

        FirebaseFirestore.getInstance().collection("showtimes").document(showKey).get()
                .addOnCompleteListener(this, task -> {
                    findViewById(R.id.progress).setVisibility(View.GONE);
                    List<String> taken = new ArrayList<>();
                    if (task.isSuccessful() && task.getResult() != null) {
                        Object value = task.getResult().get("takenSeats");
                        if (value instanceof List) {
                            for (Object seat : (List<?>) value) taken.add(String.valueOf(seat));
                        }
                    } else {
                        Toast.makeText(this, "Could not load taken seats, check your connection", Toast.LENGTH_LONG).show();
                    }
                    selected.removeAll(taken);
                    buildGrid(taken);
                    updateBottomBar();
                });
    }

    private void buildGrid(List<String> taken) {
        LinearLayout grid = findViewById(R.id.seatGrid);
        float d = getResources().getDisplayMetrics().density;
        int studio = getIntent().getIntExtra(EXTRA_STUDIO, 0);
        int seatSize = (int) ((studio == Seats.PREMIERE ? 40 : 28) * d);   // Premiere: fewer, wider seats
        int gap = (int) (2 * d);

        for (int r = 0; r < Seats.rowCount(studio); r++) {
            String row = Seats.ROWS[r];
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.addView(rowLabel(row, seatSize));
            for (int n = 1; n <= Seats.perRow(studio); n++) {
                String code = row + n;
                TextView seat = new TextView(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(seatSize, seatSize);
                lp.setMargins(gap, gap, gap, gap);
                if (n == Seats.aisleAfter(studio) + 1) lp.leftMargin = gap + seatSize / 2;   // aisle
                seat.setLayoutParams(lp);
                seat.setGravity(Gravity.CENTER);
                seat.setText(code);
                seat.setTextSize(studio == Seats.PREMIERE ? 11 : 8);
                seat.setBackgroundResource(R.drawable.bg_seat);
                seat.setTextColor(ContextCompat.getColorStateList(this, R.color.seat_text));
                seat.setContentDescription("Seat " + code);
                seat.setEnabled(!taken.contains(code));
                seat.setSelected(selected.contains(code));
                seat.setOnClickListener(v -> toggle(seat, code));
                line.addView(seat);
            }
            line.addView(rowLabel(row, seatSize));
            grid.addView(line);
        }
    }

    private TextView rowLabel(String row, int size) {
        TextView label = new TextView(this);
        label.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        label.setGravity(Gravity.CENTER);
        label.setText(row);
        label.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        return label;
    }

    private void toggle(TextView seat, String code) {
        if (selected.remove(code)) {
            seat.setSelected(false);
        } else if (selected.size() >= quantity) {
            Toast.makeText(this, "You can only choose " + quantity + " seat(s). Tap a selected seat to change it.",
                    Toast.LENGTH_SHORT).show();
            return;
        } else {
            selected.add(code);
            seat.setSelected(true);
        }
        updateBottomBar();
    }

    /** Unselect every seat on the map. */
    private void clearPicks() {
        selected.clear();
        LinearLayout grid = findViewById(R.id.seatGrid);
        for (int r = 0; r < grid.getChildCount(); r++) {
            LinearLayout line = (LinearLayout) grid.getChildAt(r);
            for (int i = 0; i < line.getChildCount(); i++) line.getChildAt(i).setSelected(false);
        }
        updateBottomBar();
    }

    private void updateBottomBar() {
        int left = quantity - selected.size();
        tvHint.setText(selected.size() + " of " + quantity + " seat" + (quantity > 1 ? "s" : "") + " picked");
        tvSelected.setText(selected.isEmpty() ? "-" : Seats.label(selected));
        btnConfirm.setEnabled(left == 0);
        btnConfirm.setAlpha(left == 0 ? 1f : 0.5f);
    }
}
