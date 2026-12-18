package com.example.projectmad;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Snacks page: buy food and drinks without a movie ticket.
 * Saved in the same Firestore "bookings" collection with type = "food",
 * so the existing Firestore Rules (own orders only) already cover it.
 */
public class FoodOrderActivity extends AppCompatActivity {

    private static final int MAX_PER_ITEM = 10;

    private final int[] quantities = new int[PriceCalculator.MENU.length];
    private final TextView[] qtyViews = new TextView[PriceCalculator.MENU.length];
    private Spinner spCinema;
    private RadioGroup rgPayment;
    private TextView tvItems, tvTotal, tvMenuError, tvPaymentError;
    private MaterialButton btnPay;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_order);

        spCinema = findViewById(R.id.spCinema);
        rgPayment = findViewById(R.id.rgPayment);
        tvItems = findViewById(R.id.tvItems);
        tvTotal = findViewById(R.id.tvTotal);
        tvMenuError = findViewById(R.id.tvMenuError);
        tvPaymentError = findViewById(R.id.tvPaymentError);
        btnPay = findViewById(R.id.btnPay);
        progress = findViewById(R.id.progress);

        // Pick-up cinema, starting with the first cinema in the city chosen on Home
        String[] names = new String[Cinemas.ALL.length];
        for (int i = 0; i < names.length; i++) names[i] = Cinemas.name(i);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, names);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spCinema.setAdapter(adapter);
        spCinema.setSelection(Cinemas.inCity(Ui.getCity(this)).get(0));

        buildMenu();
        rgPayment.setOnCheckedChangeListener((g, id) -> tvPaymentError.setVisibility(View.GONE));
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnPay.setOnClickListener(v -> attemptPay());
        updateTotal();
    }

    private void buildMenu() {
        LinearLayout list = findViewById(R.id.menuList);
        for (int i = 0; i < PriceCalculator.MENU.length; i++) {
            View card = getLayoutInflater().inflate(R.layout.item_food, list, false);
            Glide.with(this).load(PriceCalculator.MENU_PHOTOS[i]).placeholder(R.drawable.ic_snack)
                    .into((ImageView) card.findViewById(R.id.ivFood));
            ((TextView) card.findViewById(R.id.tvFoodName)).setText(PriceCalculator.MENU[i]);
            ((TextView) card.findViewById(R.id.tvFoodPrice)).setText(PriceCalculator.rupiah(PriceCalculator.MENU_PRICES[i]));
            qtyViews[i] = card.findViewById(R.id.tvFoodQty);
            int index = i;
            card.findViewById(R.id.btnMinus).setOnClickListener(v -> change(index, -1));
            card.findViewById(R.id.btnPlus).setOnClickListener(v -> change(index, +1));
            list.addView(card);
        }
    }

    private void change(int index, int delta) {
        quantities[index] = Math.max(0, Math.min(MAX_PER_ITEM, quantities[index] + delta));
        qtyViews[index].setText(String.valueOf(quantities[index]));
        tvMenuError.setVisibility(View.GONE);
        updateTotal();
    }

    private int itemCount() {
        int count = 0;
        for (int q : quantities) count += q;
        return count;
    }

    private void updateTotal() {
        int count = itemCount();
        tvItems.setText(count + (count == 1 ? " item" : " items"));
        tvTotal.setText(PriceCalculator.rupiah(PriceCalculator.foodTotal(quantities)));
    }

    private void attemptPay() {
        boolean valid = true;
        if (itemCount() == 0) {
            tvMenuError.setVisibility(View.VISIBLE);
            valid = false;
        }
        if (rgPayment.getCheckedRadioButtonId() == -1) {
            tvPaymentError.setVisibility(View.VISIBLE);
            valid = false;
        }
        if (!valid) {
            Snackbar.make(btnPay, "Please complete the highlighted fields", Snackbar.LENGTH_SHORT).show();
            return;
        }
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        Booking b = new Booking();
        b.type = "food";
        b.userId = user.getUid();
        b.customerName = user.getDisplayName() == null || user.getDisplayName().isEmpty()
                ? user.getEmail() : user.getDisplayName();
        b.movieId = "snacks";
        b.movieTitle = "Snacks Order";
        b.movieColor = "#1E3A5F";
        b.cinema = (String) spCinema.getSelectedItem();
        Date now = new Date();
        b.showDate = new SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).format(now);
        b.showTime = new SimpleDateFormat("HH:mm", Locale.US).format(now);
        b.quantity = itemCount();
        b.addons = itemsText();
        b.paymentMethod = ((RadioButton) findViewById(rgPayment.getCheckedRadioButtonId())).getText().toString();
        b.totalPrice = PriceCalculator.foodTotal(quantities);
        b.bookingCode = BookingFormActivity.generateCode("FD-");
        b.createdAt = now.getTime();

        Ui.setLoading(btnPay, progress, true);
        DocumentReference ref = FirebaseFirestore.getInstance().collection("bookings").document();
        ref.set(b).addOnSuccessListener(this, ignored -> {
            b.id = ref.getId();
            Ui.setLoading(btnPay, progress, false);
            Toast.makeText(this, "Payment successful", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, TicketSummaryActivity.class);
            intent.putExtra(TicketSummaryActivity.EXTRA_BOOKING, b);
            startActivity(intent);
            finish();
        }).addOnFailureListener(this, e -> {
            Ui.setLoading(btnPay, progress, false);
            Snackbar.make(btnPay, "Could not save the order: " + e.getMessage(), Snackbar.LENGTH_LONG).show();
        });
    }

    /** "2x Popcorn & Soda Combo, 1x Nachos & Cheese" */
    private String itemsText() {
        List<String> parts = new ArrayList<>();
        for (int i = 0; i < quantities.length; i++) {
            if (quantities[i] > 0) parts.add(quantities[i] + "x " + PriceCalculator.MENU[i]);
        }
        return TextUtils.join(", ", parts);
    }
}
