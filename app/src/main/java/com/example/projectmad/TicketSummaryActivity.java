package com.example.projectmad;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

/** Digital e-ticket. Opened after payment (BookingForm) or from the history (MyTickets). */
public class TicketSummaryActivity extends AppCompatActivity {

    public static final String EXTRA_BOOKING = "booking";
    public static final String EXTRA_FROM_HISTORY = "fromHistory";
    /** Snacks bought together with the ticket: a separate order with its own receipt. */
    public static final String EXTRA_FOOD = "food";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket_summary);

        Booking b = (Booking) getIntent().getSerializableExtra(EXTRA_BOOKING);
        if (b == null) {
            finish();
            return;
        }
        boolean fromHistory = getIntent().getBooleanExtra(EXTRA_FROM_HISTORY, false);
        findViewById(R.id.tvStatus).setVisibility(fromHistory ? View.GONE : View.VISIBLE);

        TextView initial = findViewById(R.id.tvInitial);
        initial.setText(b.movieTitle.substring(0, 1));
        Posters.show(findViewById(R.id.poster), initial, b.movieId, b.movieColor, b.posterUrl);

        setText(R.id.tvMovieTitle, b.movieTitle);
        setText(R.id.tvCode, b.bookingCode);
        setText(R.id.tvDate, b.showDate);
        setText(R.id.tvTime, b.showTime);
        setText(R.id.tvStudio, b.studio);
        setText(R.id.tvSeats, b.seats == null ? "-" : b.seats);
        setText(R.id.tvPaid, "Paid: " + PriceCalculator.rupiah(b.totalPrice));
        ((ImageView) findViewById(R.id.ivQr)).setImageBitmap(mockQr(b.bookingCode));

        LinearLayout rows = findViewById(R.id.rows);
        if (b.isFood()) {
            // Snacks-only order: same receipt, without studio and seats
            setText(R.id.tvToolbarTitle, "Snacks Receipt");
            setText(R.id.tvStatus, "Payment successful, enjoy your snacks!");
            setText(R.id.tvQrHint, "Show this QR code at the snack counter");
            findViewById(R.id.rowStudio).setVisibility(View.GONE);
            addRow(rows, "Pick up at", b.cinema);
            addRow(rows, "Customer", b.customerName);
            addRow(rows, "Items", b.addons);
        } else {
            addRow(rows, "Cinema", b.cinema);
            addRow(rows, "Customer", b.customerName);
            addRow(rows, "Tickets", b.quantity + (b.quantity > 1 ? " tickets" : " ticket"));
            if (b.addons != null && !b.addons.equals("-")) addRow(rows, "Add-ons", b.addons);   // older orders kept snacks on the ticket
        }
        addRow(rows, "Payment", b.paymentMethod);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        Booking food = (Booking) getIntent().getSerializableExtra(EXTRA_FOOD);
        if (food != null) {
            View btnSnacks = findViewById(R.id.btnSnacks);
            btnSnacks.setVisibility(View.VISIBLE);
            btnSnacks.setOnClickListener(v -> {
                Intent intent = new Intent(this, TicketSummaryActivity.class);
                intent.putExtra(EXTRA_BOOKING, food);
                intent.putExtra(EXTRA_FROM_HISTORY, true);
                startActivity(intent);
            });
        }
        findViewById(R.id.btnShare).setOnClickListener(v -> share(b));
        findViewById(R.id.btnMyTickets).setOnClickListener(v -> {
            if (!fromHistory) startActivity(new Intent(this, MyTicketsActivity.class));
            finish();
        });
        findViewById(R.id.btnHome).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void setText(int id, String text) {
        ((TextView) findViewById(id)).setText(text);
    }

    private void addRow(LinearLayout parent, String label, String value) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_ticket_row, parent, false);
        ((TextView) row.findViewById(R.id.tvLabel)).setText(label);
        ((TextView) row.findViewById(R.id.tvValue)).setText(value);
        parent.addView(row);
    }

    /** Implicit Intent: share the ticket to WhatsApp, Telegram, email, etc. */
    private void share(Booking b) {
        String text = b.isFood()
                ? "Cinema Ticket Snacks Order\n\nPick up at: " + b.cinema + "\nItems: " + b.addons
                        + "\nOrder code: " + b.bookingCode
                : "Cinema Ticket E-Ticket\n\n"
                + "Movie: " + b.movieTitle + "\n"
                + "Cinema: " + b.cinema + " (" + b.studio + ")\n"
                + "Schedule: " + b.showDate + ", " + b.showTime + "\n"
                + "Seats: " + b.seats + "\n"
                + "Booking code: " + b.bookingCode;
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "E-Ticket " + b.movieTitle);
        send.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(send, "Share e-ticket via"));
    }

    /**
     * QR-like image made from the booking code (always the same for the same code).
     * shortcut: display only, it cannot be scanned; use the ZXing library if a real QR is needed.
     */
    private static Bitmap mockQr(String code) {
        int n = 25;
        Bitmap bmp = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888);
        Random random = new Random(code.hashCode());
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                bmp.setPixel(x, y, random.nextBoolean() ? Color.BLACK : Color.WHITE);
            }
        }
        drawFinder(bmp, 0, 0);
        drawFinder(bmp, n - 7, 0);
        drawFinder(bmp, 0, n - 7);
        return Bitmap.createScaledBitmap(bmp, n * 12, n * 12, false);
    }

    /** 7x7 corner marker, like a real QR code. */
    private static void drawFinder(Bitmap bmp, int ox, int oy) {
        for (int y = -1; y <= 7; y++) {
            for (int x = -1; x <= 7; x++) {
                int px = ox + x, py = oy + y;
                if (px < 0 || py < 0 || px >= bmp.getWidth() || py >= bmp.getHeight()) continue;
                boolean ring = x == 0 || x == 6 || y == 0 || y == 6;
                boolean core = x >= 2 && x <= 4 && y >= 2 && y <= 4;
                boolean inside = x >= 0 && x <= 6 && y >= 0 && y <= 6;
                bmp.setPixel(px, py, inside && (ring || core) ? Color.BLACK : Color.WHITE);
            }
        }
    }
}
