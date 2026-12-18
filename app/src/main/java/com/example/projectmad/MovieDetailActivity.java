package com.example.projectmad;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Movie detail with two tabs, like real cinema apps:
 * Schedule (city, date, studio, cinema + showtime) and Details (synopsis, release info).
 * The chosen studio/cinema/date/time are passed to BookingFormActivity with putExtra.
 */
public class MovieDetailActivity extends AppCompatActivity {

    public static final String EXTRA_MOVIE = "movie";
    static final int DAYS = 5;

    private Movie movie;
    private int studio = 0;
    private int day = 0;
    private LinearLayout priceRow, dateRow, cinemaList;
    private LayoutInflater inflater;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        // Movie data is sent from MainActivity as an Intent extra
        movie = (Movie) getIntent().getSerializableExtra(EXTRA_MOVIE);
        if (movie == null) {
            finish();
            return;
        }
        inflater = LayoutInflater.from(this);

        String initial = movie.title.substring(0, 1);
        setText(R.id.tvInitial, initial);
        setText(R.id.tvBackdropInitial, initial);
        Posters.show(findViewById(R.id.poster), findViewById(R.id.tvInitial), movie);
        Posters.showWide(findViewById(R.id.backdrop), findViewById(R.id.tvBackdropInitial), movie);
        setText(R.id.tvStatus, movie.isNowShowing() ? "NOW SHOWING" : "COMING SOON");
        setText(R.id.tvTitle, movie.title);
        setText(R.id.tvDirector, "Directed by " + movie.director);
        setText(R.id.tvGenre, movie.genre);
        setText(R.id.tvDuration, movie.durationMin > 0 ? movie.durationMin + " min" : "TBA");
        setText(R.id.tvAge, movie.ageRating);
        setText(R.id.tvRating, (movie.isNowShowing() ? "In cinemas since " : "In cinemas from ") + movie.releaseDate);
        setText(R.id.tvSynopsis, movie.synopsis);
        setText(R.id.tvInfo, "Genre: " + movie.genre + "\nDuration: " + movie.durationLabel()
                + "\nAge rating: " + movie.ageRating + "\nDirector: " + movie.director);

        setupTabs();
        priceRow = findViewById(R.id.priceRow);
        dateRow = findViewById(R.id.dateRow);
        cinemaList = findViewById(R.id.cinemaList);
        buildStudios();
        buildDates();
        buildCities();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        MaterialButton btnBook = findViewById(R.id.btnBook);
        if (movie.isNowShowing()) {
            // Without a showtime picked, the form opens with the chosen studio and date
            btnBook.setOnClickListener(v -> openBooking(-1, null));
        } else {
            btnBook.setEnabled(false);
            btnBook.setText("Coming Soon");
        }
        updateFromPrice();
    }

    private void setupTabs() {
        TabLayout tabs = findViewById(R.id.tabs);
        View schedule = findViewById(R.id.panelSchedule);
        View details = findViewById(R.id.panelDetails);
        tabs.addTab(tabs.newTab().setText("Schedule"));
        tabs.addTab(tabs.newTab().setText("Details"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                schedule.setVisibility(tab.getPosition() == 0 ? View.VISIBLE : View.GONE);
                details.setVisibility(tab.getPosition() == 1 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    /** Studio cards are clickable; the selected one is highlighted and sent to the booking form. */
    private void buildStudios() {
        int gap = Math.round(10 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < PriceCalculator.STUDIOS.length; i++) {
            View box = inflater.inflate(R.layout.item_price, priceRow, false);
            ((TextView) box.findViewById(R.id.tvStudio)).setText(PriceCalculator.STUDIOS[i]);
            ((TextView) box.findViewById(R.id.tvPrice)).setText(PriceCalculator.rupiah(PriceCalculator.STUDIO_PRICES[i]));
            if (i > 0) ((LinearLayout.LayoutParams) box.getLayoutParams()).setMarginStart(gap);
            int index = i;
            box.setOnClickListener(v -> {
                studio = index;
                selectOnly(priceRow, index);
                updateFromPrice();
            });
            priceRow.addView(box);
        }
        selectOnly(priceRow, studio);
    }

    private void buildDates() {
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.US);
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMM", Locale.US);
        for (int i = 0; i < DAYS; i++) {
            View item = inflater.inflate(R.layout.item_date, dateRow, false);
            ((TextView) item.findViewById(R.id.tvDay)).setText(i == 0 ? "Today" : dayFormat.format(cal.getTime()));
            ((TextView) item.findViewById(R.id.tvDate)).setText(String.valueOf(cal.get(Calendar.DAY_OF_MONTH)));
            ((TextView) item.findViewById(R.id.tvMonth)).setText(monthFormat.format(cal.getTime()));
            int index = i;
            item.setOnClickListener(v -> {
                day = index;
                selectOnly(dateRow, index);
                buildCinemas();      // past showtimes depend on the day
            });
            dateRow.addView(item);
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        selectOnly(dateRow, day);
    }

    private void buildCities() {
        ChipGroup group = findViewById(R.id.cityGroup);
        String current = Ui.getCity(this);
        for (String city : Cinemas.CITIES) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_chip, group, false);
            chip.setId(View.generateViewId());
            chip.setText(city);
            chip.setTag(city);
            group.addView(chip);
            if (city.equals(current)) chip.setChecked(true);
        }
        group.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) return;
            Ui.setCity(this, (String) g.findViewById(ids.get(0)).getTag());
            buildCinemas();
        });
        buildCinemas();
    }

    /** Expandable cinema cards for the chosen city, each with its showtimes. */
    private void buildCinemas() {
        cinemaList.removeAllViews();
        String city = Ui.getCity(this);
        TextView tvNoSchedule = findViewById(R.id.tvNoSchedule);
        if (!movie.isNowShowing()) {
            setText(R.id.tvCinemasTitle, "Cinemas in " + city);
            tvNoSchedule.setText("Showtimes open when the movie is released (" + movie.releaseDate + ").");
            tvNoSchedule.setVisibility(View.VISIBLE);
            return;
        }
        List<Integer> cinemas = Cinemas.inCity(city);
        setText(R.id.tvCinemasTitle, cinemas.size() + " cinemas in " + city);
        Calendar now = Calendar.getInstance();
        for (int c = 0; c < cinemas.size(); c++) {
            int cinema = cinemas.get(c);
            View card = inflater.inflate(R.layout.item_cinema, cinemaList, false);
            ((TextView) card.findViewById(R.id.tvCinema)).setText(Cinemas.name(cinema));
            LinearLayout times = card.findViewById(R.id.timesRow);
            int open = 0;
            for (String time : Cinemas.SHOWTIMES) {
                TextView tv = (TextView) inflater.inflate(R.layout.item_time, times, false);
                tv.setText(time);
                if (Cinemas.isPast(day, time, now)) {
                    tv.setEnabled(false);
                } else {
                    open++;
                    tv.setOnClickListener(v -> openBooking(cinema, time));
                }
                times.addView(tv);
            }
            ((TextView) card.findViewById(R.id.tvCinemaInfo)).setText(
                    PriceCalculator.STUDIOS[studio] + "  |  " + open + " showtimes left");
            View expand = card.findViewById(R.id.ivExpand);
            times.setVisibility(c == 0 ? View.VISIBLE : View.GONE);
            expand.setRotation(c == 0 ? 180 : 0);
            card.findViewById(R.id.header).setOnClickListener(v -> {
                boolean show = times.getVisibility() != View.VISIBLE;
                times.setVisibility(show ? View.VISIBLE : View.GONE);
                expand.animate().rotation(show ? 180 : 0).setDuration(150).start();
            });
            cinemaList.addView(card);
        }
    }

    private void selectOnly(ViewGroup parent, int index) {
        for (int i = 0; i < parent.getChildCount(); i++) parent.getChildAt(i).setSelected(i == index);
    }

    private void updateFromPrice() {
        setText(R.id.tvFromPrice, PriceCalculator.rupiah(PriceCalculator.STUDIO_PRICES[studio]));
        if (cinemaList.getChildCount() > 0) buildCinemas();   // refresh studio label on the cards
    }

    /** cinema = -1 / time = null when the user taps BOOK TICKET without picking a showtime. */
    private void openBooking(int cinema, String time) {
        Intent intent = new Intent(this, BookingFormActivity.class);
        intent.putExtra(BookingFormActivity.EXTRA_MOVIE, movie);
        intent.putExtra(BookingFormActivity.EXTRA_STUDIO, studio);
        intent.putExtra(BookingFormActivity.EXTRA_DAY, day);
        if (cinema >= 0) intent.putExtra(BookingFormActivity.EXTRA_CINEMA, cinema);
        else intent.putExtra(BookingFormActivity.EXTRA_CINEMA, Cinemas.inCity(Ui.getCity(this)).get(0));
        if (time != null) intent.putExtra(BookingFormActivity.EXTRA_TIME, time);
        startActivity(intent);
    }

    private void setText(int id, String text) {
        ((TextView) findViewById(id)).setText(text);
    }
}
