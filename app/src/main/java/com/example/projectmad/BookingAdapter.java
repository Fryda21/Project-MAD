package com.example.projectmad;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/** One ticket card in the "My Tickets" ListView (same pattern as StudentAdapter in the course material). */
public class BookingAdapter extends ArrayAdapter<Booking> {

    public BookingAdapter(Context context, List<Booking> bookings) {
        super(context, 0, bookings);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        }
        Booking b = getItem(position);
        if (b != null) {
            convertView.findViewById(R.id.strip).setBackgroundColor(Ui.parseColor(b.movieColor));
            ((TextView) convertView.findViewById(R.id.tvTitle)).setText(b.movieTitle);
            if (b.isFood()) {
                ((TextView) convertView.findViewById(R.id.tvPlace)).setText("Pick up at " + b.cinema);
                ((TextView) convertView.findViewById(R.id.tvSchedule)).setText(b.addons);
            } else {
                ((TextView) convertView.findViewById(R.id.tvPlace)).setText(b.cinema + " • " + b.studio);
                ((TextView) convertView.findViewById(R.id.tvSchedule)).setText(
                        b.showDate + ", " + b.showTime + " • Seats " + (b.seats == null ? "-" : b.seats));
            }
            ((TextView) convertView.findViewById(R.id.tvTotal)).setText(PriceCalculator.rupiah(b.totalPrice));
            ((TextView) convertView.findViewById(R.id.tvCode)).setText(b.bookingCode);
        }
        return convertView;
    }
}
