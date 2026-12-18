package com.example.projectmad;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.SetOptions;

import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Booking form. Holds every required component:
 * Text input (customer name), Spinner (cinema/studio/date/time),
 * Password (confirm payment), SeekBar (number of tickets, also in the CHOOSE SEATS sheet), CheckBox (snacks), RadioButton (payment), Button (pay).
 */
public class BookingFormActivity extends AppCompatActivity {

    public static final String EXTRA_MOVIE = "movie";
    public static final String EXTRA_STUDIO = "studio";
    public static final String EXTRA_CINEMA = "cinema";
    public static final String EXTRA_DAY = "day";
    public static final String EXTRA_TIME = "time";

    private static final int DAYS = MovieDetailActivity.DAYS;

    private final ArrayList<String> chosenSeats = new ArrayList<>();
    private final List<Date> dates = new ArrayList<>();
    private Movie movie;
    private TextInputLayout tilName, tilPassword;
    private TextInputEditText etName, etPassword;
    private SeekBar seekTickets;
    private TextView tvTickets, tvTicketsPrice;
    private Spinner spCinema, spStudio, spDate, spTime;
    private int qty = 1;
    private TextView tvTotal, tvPaymentError, tvSeatsError;
    private TextView tvSumStudio, tvSumQty, tvSumSubtotal, tvSumAddons, tvSumTotal;
    private CheckBox[] addons;
    private RadioGroup rgPayment;
    private MaterialButton btnPay, btnSeats;
    private ProgressBar progress;
    private CountDownTimer orderTimer;

    /** Opens SeatSelectionActivity and receives the chosen seats back. */
    private final ActivityResultLauncher<Intent> seatPicker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
                ArrayList<String> seats = result.getData().getStringArrayListExtra(SeatSelectionActivity.EXTRA_SEATS);
                chosenSeats.clear();
                if (seats != null) chosenSeats.addAll(seats);
                tvSeatsError.setVisibility(View.GONE);
                updateSeatsButton();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_form);

        movie = (Movie) getIntent().getSerializableExtra(EXTRA_MOVIE);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (movie == null || user == null) {
            finish();
            return;
        }

        tilName = findViewById(R.id.tilName);
        etName = findViewById(R.id.etName);
        tilPassword = findViewById(R.id.tilPassword);
        etPassword = findViewById(R.id.etPassword);
        tvTickets = findViewById(R.id.tvTickets);
        tvTicketsPrice = findViewById(R.id.tvTicketsPrice);
        seekTickets = findViewById(R.id.seekTickets);
        // SeekBar 0..9 -> 1..10 tickets; same value as the CHOOSE SEATS sheet
        seekTickets.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                qty = progress + 1;
                if (!chosenSeats.isEmpty() && chosenSeats.size() != qty) clearSeats();
                recalculate();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        spCinema = findViewById(R.id.spCinema);
        spStudio = findViewById(R.id.spStudio);
        spDate = findViewById(R.id.spDate);
        spTime = findViewById(R.id.spTime);
        tvTotal = findViewById(R.id.tvTotal);
        tvPaymentError = findViewById(R.id.tvPaymentError);
        tvSeatsError = findViewById(R.id.tvSeatsError);
        tvSumStudio = findViewById(R.id.tvSumStudio);
        tvSumQty = findViewById(R.id.tvSumQty);
        tvSumSubtotal = findViewById(R.id.tvSumSubtotal);
        tvSumAddons = findViewById(R.id.tvSumAddons);
        tvSumTotal = findViewById(R.id.tvSumTotal);
        addons = new CheckBox[]{findViewById(R.id.cbPopcorn), findViewById(R.id.cbDrink),
                findViewById(R.id.cbNachos), findViewById(R.id.cbHotdog)};
        rgPayment = findViewById(R.id.rgPayment);
        btnPay = findViewById(R.id.btnPay);
        btnSeats = findViewById(R.id.btnSeats);
        progress = findViewById(R.id.progress);
        startOrderTimer();

        // Movie summary
        ((TextView) findViewById(R.id.tvToolbarTitle)).setText("Book Ticket: " + movie.title);
        ((TextView) findViewById(R.id.tvInitial)).setText(movie.title.substring(0, 1));
        Posters.show(findViewById(R.id.poster), findViewById(R.id.tvInitial), movie);
        ((TextView) findViewById(R.id.tvMovieTitle)).setText(movie.title);
        ((TextView) findViewById(R.id.tvMovieMeta)).setText(
                movie.genre + " • " + movie.durationLabel() + " • " + movie.ageRating);
        if (user.getDisplayName() != null) etName.setText(user.getDisplayName());

        // Spinners. Changing the show (cinema/studio/date/time) clears the chosen seats.
        String[] studioLabels = new String[PriceCalculator.STUDIOS.length];
        for (int i = 0; i < studioLabels.length; i++) {
            studioLabels[i] = PriceCalculator.STUDIOS[i] + " (" + PriceCalculator.rupiah(PriceCalculator.STUDIO_PRICES[i]) + ")";
        }
        String[] cinemaNames = new String[Cinemas.ALL.length];
        for (int i = 0; i < cinemaNames.length; i++) cinemaNames[i] = Cinemas.name(i);
        setupSpinner(spCinema, cinemaNames);
        setupSpinner(spStudio, studioLabels);
        setupSpinner(spDate, nextDays());
        setupSpinner(spTime, Cinemas.SHOWTIMES);

        // Choices made on the movie detail screen (Intent extras) preselect the Spinners
        Intent in = getIntent();
        spStudio.setSelection(in.getIntExtra(EXTRA_STUDIO, 0));
        spCinema.setSelection(in.getIntExtra(EXTRA_CINEMA, 0));
        spDate.setSelection(in.getIntExtra(EXTRA_DAY, 0));
        int timeIndex = java.util.Arrays.asList(Cinemas.SHOWTIMES).indexOf(in.getStringExtra(EXTRA_TIME));
        if (timeIndex >= 0) spTime.setSelection(timeIndex);


        // CheckBox add-ons
        for (int i = 0; i < addons.length; i++) {
            addons[i].setText(PriceCalculator.MENU[i] + "  (+" + PriceCalculator.rupiah(PriceCalculator.MENU_PRICES[i]) + ")");
            addons[i].setOnCheckedChangeListener((b, checked) -> recalculate());
        }

        rgPayment.setOnCheckedChangeListener((g, id) -> tvPaymentError.setVisibility(View.GONE));
        btnSeats.setOnClickListener(v -> askSeatCount());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnPay.setOnClickListener(v -> attemptPay());

        updateSeatsButton();
        recalculate();
    }

    private void setupSpinner(Spinner spinner, String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, items);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            private int last = -1;

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (last != -1 && last != position) clearSeats();
                last = position;
                recalculate();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private String[] nextDays() {
        SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy", Locale.US);
        Calendar cal = Calendar.getInstance();
        String[] labels = new String[DAYS];
        for (int i = 0; i < DAYS; i++) {
            dates.add(cal.getTime());
            labels[i] = (i == 0 ? "Today, " : "") + format.format(cal.getTime());
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return labels;
    }

    private int quantity() {
        return qty;
    }

    private String showDate() {
        return new SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).format(dates.get(spDate.getSelectedItemPosition()));
    }

    private String showKey() {
        String dateKey = new SimpleDateFormat("yyyyMMdd", Locale.US).format(dates.get(spDate.getSelectedItemPosition()));
        return Seats.showKey(movie.id, spCinema.getSelectedItemPosition(), spStudio.getSelectedItemPosition(),
                dateKey, (String) spTime.getSelectedItem());
    }

    /** Like real cinema apps: CHOOSE SEATS first asks how many seats (SeekBar 1-10), then opens the seat map. */
    private void askSeatCount() {
        BottomSheetDialog sheet = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.sheet_seat_count, null);
        sheet.setContentView(view);
        ((TextView) view.findViewById(R.id.tvSheetInfo)).setText(movie.title + "\n"
                + PriceCalculator.STUDIOS[spStudio.getSelectedItemPosition()] + "  |  " + showDate() + ", " + spTime.getSelectedItem());
        TextView tvQty = view.findViewById(R.id.tvQty);
        TextView tvQtyPrice = view.findViewById(R.id.tvQtyPrice);
        SeekBar seekQty = view.findViewById(R.id.seekQty);
        long price = PriceCalculator.STUDIO_PRICES[spStudio.getSelectedItemPosition()];
        SeekBar.OnSeekBarChangeListener listener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int n = progress + 1;   // SeekBar 0..9 -> 1..10 seats
                tvQty.setText(n + (n > 1 ? " Seats" : " Seat"));
                tvQtyPrice.setText(PriceCalculator.rupiah(price * n));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        };
        seekQty.setOnSeekBarChangeListener(listener);
        seekQty.setProgress(qty - 1);
        listener.onProgressChanged(seekQty, qty - 1, false);
        view.findViewById(R.id.btnContinue).setOnClickListener(v -> {
            int n = seekQty.getProgress() + 1;
            if (n != chosenSeats.size()) clearSeats();
            seekTickets.setProgress(n - 1);   // keeps the form SeekBar in step with the sheet
            qty = n;
            recalculate();
            sheet.dismiss();
            openSeatPicker();
        });
        sheet.show();
    }

    private void openSeatPicker() {
        Intent intent = new Intent(this, SeatSelectionActivity.class);
        intent.putExtra(SeatSelectionActivity.EXTRA_SHOW_KEY, showKey());
        intent.putExtra(SeatSelectionActivity.EXTRA_QUANTITY, quantity());
        intent.putExtra(SeatSelectionActivity.EXTRA_STUDIO, spStudio.getSelectedItemPosition());
        intent.putStringArrayListExtra(SeatSelectionActivity.EXTRA_SEATS, chosenSeats);
        intent.putExtra(SeatSelectionActivity.EXTRA_SUBTITLE, movie.title + " • "
                + PriceCalculator.STUDIOS[spStudio.getSelectedItemPosition()] + " • "
                + showDate() + ", " + spTime.getSelectedItem());
        seatPicker.launch(intent);
    }

    private void clearSeats() {
        if (chosenSeats.isEmpty()) return;
        chosenSeats.clear();
        updateSeatsButton();
    }

    private void updateSeatsButton() {
        btnSeats.setText(chosenSeats.isEmpty()
                ? "CHOOSE SEATS"
                : "SEATS: " + Seats.label(chosenSeats) + "  (change)");
    }

    /** Called whenever the studio Spinner, the SeekBar or a CheckBox changes. */
    private long recalculate() {
        int studio = spStudio.getSelectedItemPosition();
        int qty = quantity();
        long ticketPrice = PriceCalculator.STUDIO_PRICES[studio];
        long subtotal = ticketPrice * qty;
        long total = PriceCalculator.total(studio, qty, checkedAddons());

        tvSumStudio.setText(PriceCalculator.STUDIOS[studio] + " • " + PriceCalculator.rupiah(ticketPrice));
        tvSumQty.setText("× " + qty);
        tvTickets.setText(qty + (qty > 1 ? " Tickets" : " Ticket"));
        tvTicketsPrice.setText(PriceCalculator.rupiah(subtotal));
        tvSumSubtotal.setText(PriceCalculator.rupiah(subtotal));
        tvSumAddons.setText(PriceCalculator.rupiah(total - subtotal));
        tvSumTotal.setText(PriceCalculator.rupiah(total));
        tvTotal.setText(PriceCalculator.rupiah(total));
        if (chosenSeats.isEmpty()) updateSeatsButton();
        return total;
    }

    private void attemptPay() {
        String name = Ui.text(etName);

        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        tilName.setError(null);
        tilPassword.setError(null);
        boolean valid = true;
        if (chosenSeats.size() != quantity()) {
            tvSeatsError.setText("Please choose your seats");
            tvSeatsError.setVisibility(View.VISIBLE);
            valid = false;
        }
        if (rgPayment.getCheckedRadioButtonId() == -1) {
            tvPaymentError.setVisibility(View.VISIBLE);
            valid = false;
        }
        if (name.length() < 3) {
            tilName.setError("Name must be at least 3 characters");
            valid = false;
        }
        if (password.isEmpty()) {
            tilPassword.setError("Enter your account password to confirm payment");
            valid = false;
        }
        if (!valid) {
            Snackbar.make(btnPay, "Please complete the highlighted fields", Snackbar.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.getEmail() == null) {
            finish();
            return;
        }

        // Re-check the password with Firebase Auth before taking the payment
        Ui.setLoading(btnPay, progress, true);
        user.reauthenticate(EmailAuthProvider.getCredential(user.getEmail(), password))
                .addOnSuccessListener(this, ok -> saveBooking(user.getUid(), name))
                .addOnFailureListener(this, e -> {
                    Ui.setLoading(btnPay, progress, false);
                    tilPassword.setError("Wrong password");
                });
    }

    private void saveBooking(String uid, String name) {
        Booking b = new Booking();
        b.type = "ticket";
        b.userId = uid;
        b.customerName = name;
        b.movieId = movie.id;
        b.movieTitle = movie.title;
        b.movieColor = movie.color;
        b.posterUrl = movie.posterUrl;
        b.cinema = (String) spCinema.getSelectedItem();
        b.studio = PriceCalculator.STUDIOS[spStudio.getSelectedItemPosition()];
        b.showDate = showDate();
        b.showTime = (String) spTime.getSelectedItem();
        b.quantity = quantity();
        b.seats = Seats.label(chosenSeats);
        b.showKey = showKey();
        b.addons = "-";   // snacks get their own order below
        b.paymentMethod = ((RadioButton) findViewById(rgPayment.getCheckedRadioButtonId())).getText().toString();
        b.totalPrice = (long) PriceCalculator.STUDIO_PRICES[spStudio.getSelectedItemPosition()] * quantity();
        b.bookingCode = generateCode("CT-");
        b.createdAt = System.currentTimeMillis();

        // Add-on snacks become a separate food order (own receipt and code), paid in the same checkout
        Booking food = null;
        long snacksTotal = recalculate() - b.totalPrice;
        if (snacksTotal > 0) {
            food = new Booking();
            food.type = "food";
            food.userId = uid;
            food.customerName = name;
            food.movieId = "snacks";
            food.movieTitle = "Snacks Order";
            food.movieColor = "#1E3A5F";
            food.cinema = b.cinema;
            food.showDate = b.showDate;
            food.showTime = b.showTime;   // ready before the movie starts
            food.addons = addonsText();
            food.quantity = food.addons.split(", ").length;
            food.paymentMethod = b.paymentMethod;
            food.totalPrice = snacksTotal;
            food.bookingCode = generateCode("FD-");
            food.createdAt = b.createdAt;
        }
        Booking foodOrder = food;

        // Transaction: fail if someone else took one of these seats, otherwise
        // mark the seats as taken and save the booking together.
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference showRef = db.collection("showtimes").document(b.showKey);
        DocumentReference bookingRef = db.collection("bookings").document();
        DocumentReference foodRef = db.collection("bookings").document();
        List<String> seats = new ArrayList<>(chosenSeats);

        db.runTransaction(tx -> {
            DocumentSnapshot show = tx.get(showRef);
            Object takenValue = show.get("takenSeats");
            List<?> taken = takenValue instanceof List ? (List<?>) takenValue : Collections.emptyList();
            for (String seat : seats) {
                if (taken.contains(seat)) {
                    throw new FirebaseFirestoreException("Seat " + seat + " was just taken",
                            FirebaseFirestoreException.Code.ABORTED);
                }
            }
            tx.set(showRef, Collections.singletonMap("takenSeats", FieldValue.arrayUnion(seats.toArray())),
                    SetOptions.merge());
            tx.set(bookingRef, b);
            if (foodOrder != null) tx.set(foodRef, foodOrder);
            return null;
        }).addOnSuccessListener(this, ignored -> {
            b.id = bookingRef.getId();
            Ui.setLoading(btnPay, progress, false);
            Toast.makeText(this, "Payment successful", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, TicketSummaryActivity.class);
            intent.putExtra(TicketSummaryActivity.EXTRA_BOOKING, b);
            if (foodOrder != null) {
                foodOrder.id = foodRef.getId();
                intent.putExtra(TicketSummaryActivity.EXTRA_FOOD, foodOrder);
            }
            startActivity(intent);
            finish();
        }).addOnFailureListener(this, e -> {
            Ui.setLoading(btnPay, progress, false);
            boolean seatTaken = e instanceof FirebaseFirestoreException
                    && ((FirebaseFirestoreException) e).getCode() == FirebaseFirestoreException.Code.ABORTED;
            if (seatTaken) clearSeats();
            Snackbar.make(btnPay, seatTaken
                    ? e.getMessage() + ". Please choose other seats."
                    : "Could not save the ticket: " + e.getMessage(), Snackbar.LENGTH_LONG).show();
        });
    }

    private boolean[] checkedAddons() {
        boolean[] checked = new boolean[addons.length];
        for (int i = 0; i < addons.length; i++) checked[i] = addons[i].isChecked();
        return checked;
    }

    private String addonsText() {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < addons.length; i++) if (addons[i].isChecked()) list.add(PriceCalculator.MENU[i]);
        return list.isEmpty() ? "-" : TextUtils.join(", ", list);
    }

    /** Unique booking code, e.g. CT-7KQ2XA (no look-alike characters such as O/0, I/1). */
    static String generateCode(String prefix) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(prefix);
        for (int i = 0; i < 6; i++) sb.append(chars.charAt(random.nextInt(chars.length())));
        return sb.toString();
    }

    /** Like real cinema apps, the order is only kept for 10 minutes. */
    private void startOrderTimer() {
        TextView tvTimer = findViewById(R.id.tvTimer);
        orderTimer = new CountDownTimer(10 * 60 * 1000L, 1000) {
            @Override
            public void onTick(long left) {
                long sec = left / 1000;
                tvTimer.setText(String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60));
            }

            @Override
            public void onFinish() {
                tvTimer.setText("00:00");
                if (progress.getVisibility() == View.VISIBLE) return;   // payment already running
                new MaterialAlertDialogBuilder(BookingFormActivity.this)
                        .setTitle("Time is up")
                        .setMessage("Your order time has run out. Please start the booking again.")
                        .setCancelable(false)
                        .setPositiveButton("OK", (d, w) -> finish())
                        .show();
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (orderTimer != null) orderTimer.cancel();
    }
}
