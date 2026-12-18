package com.example.projectmad;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Home: movies from Firestore (hero, Now Showing, Coming Soon) with search and category filter. */
public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_USER_NAME = "userName";
    private static final String ALL = "All";
    private static final String[] GENRES = {ALL, "Action", "Drama", "Comedy", "Horror", "Sci-Fi", "Animation"};
    private static final int[] GENRE_ICONS = {R.drawable.ic_movie, R.drawable.ic_bolt, R.drawable.ic_heart,
            R.drawable.ic_mood, R.drawable.ic_moon, R.drawable.ic_sparkle, R.drawable.ic_palette};

    private final List<Movie> allMovies = new ArrayList<>();
    private final MovieAdapter heroAdapter = new MovieAdapter(R.layout.item_hero, this::openDetail);
    private final MovieAdapter nowAdapter = new MovieAdapter(R.layout.item_movie, this::openDetail);
    private final MovieAdapter soonAdapter = new MovieAdapter(R.layout.item_movie, this::openDetail);
    private String selectedGenre = ALL;
    private String query = "";

    private FirebaseFirestore db;
    private FirebaseUser user;
    private String userName;
    private ProgressBar progress;
    private TextView tvError, tvEmptyNow, tvEmptySoon;
    private View content;
    private RecyclerView rvHero;
    private LinearLayout heroDots;
    private int heroPage = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable autoSlide = new Runnable() {
        @Override
        public void run() {          // banner moves to the next movie every 4 seconds
            int count = heroAdapter.getItemCount();
            if (count > 1) rvHero.smoothScrollToPosition((heroPage + 1) % count);
            handler.postDelayed(this, 4000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {           // session expired -> back to Login
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);
        db = FirebaseFirestore.getInstance();

        progress = findViewById(R.id.progress);
        tvError = findViewById(R.id.tvError);
        tvEmptyNow = findViewById(R.id.tvEmptyNow);
        tvEmptySoon = findViewById(R.id.tvEmptySoon);
        content = findViewById(R.id.content);

        // Name from the Intent (right after register) or from the Firebase Auth profile
        userName = getIntent().getStringExtra(EXTRA_USER_NAME);
        if (userName == null) userName = user.getDisplayName();
        if (userName == null || userName.isEmpty()) userName = user.getEmail();

        rvHero = setupList(R.id.rvHero, heroAdapter);
        heroDots = findViewById(R.id.heroDots);
        new PagerSnapHelper().attachToRecyclerView(rvHero);
        rvHero.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView rv, int state) {
                if (state != RecyclerView.SCROLL_STATE_IDLE) return;
                int pos = ((LinearLayoutManager) rv.getLayoutManager()).findFirstCompletelyVisibleItemPosition();
                if (pos >= 0) updateDots(pos);
            }
        });
        setupList(R.id.rvNowShowing, nowAdapter);
        setupList(R.id.rvComingSoon, soonAdapter);
        setupChips();
        setupSearch();
        setupCity();
        setupShortcuts();
        setupSearchToggle();
        NavBar.setup(this, R.id.nav_home);
        tvError.setOnClickListener(v -> loadMovies());

        loadMovies();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // name may have changed in Edit Profile
        if (user.getDisplayName() != null && !user.getDisplayName().isEmpty()) userName = user.getDisplayName();
        String firstName = userName == null ? "" : userName.split(" ")[0];
        ((TextView) findViewById(R.id.tvGreeting)).setText("Hello, " + firstName);
        handler.postDelayed(autoSlide, 4000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(autoSlide);
    }

    /** One small dot per banner page; the active one is wider. */
    private void buildDots(int count) {
        heroDots.removeAllViews();
        int size = Math.round(6 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < count; i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMarginStart(size / 2);
            lp.setMarginEnd(size / 2);
            dot.setLayoutParams(lp);
            dot.setBackgroundResource(R.drawable.bg_dot);
            heroDots.addView(dot);
        }
        updateDots(0);
    }

    private void updateDots(int page) {
        heroPage = page;
        int size = Math.round(6 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < heroDots.getChildCount(); i++) {
            View dot = heroDots.getChildAt(i);
            dot.getLayoutParams().width = i == page ? size * 3 : size;
            dot.setAlpha(i == page ? 1f : 0.3f);
            dot.requestLayout();
        }
    }

    private RecyclerView setupList(int id, MovieAdapter adapter) {
        RecyclerView rv = findViewById(id);
        rv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rv.setAdapter(adapter);
        return rv;
    }

    private void setupChips() {
        ChipGroup group = findViewById(R.id.chipGroup);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < GENRES.length; i++) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_chip, group, false);
            chip.setId(View.generateViewId());
            chip.setText(GENRES[i]);
            chip.setChipIconResource(GENRE_ICONS[i]);
            chip.setChipIconVisible(true);
            chip.setChipIconTint(ContextCompat.getColorStateList(this, R.color.chip_text));
            chip.setTag(GENRES[i]);
            group.addView(chip);
            if (GENRES[i].equals(selectedGenre)) chip.setChecked(true);
        }
        group.setOnCheckedStateChangeListener((g, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            selectedGenre = (String) g.findViewById(checkedIds.get(0)).getTag();
            applyFilter();
        });
    }

    private void setupSearch() {
        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString().trim().toLowerCase(Locale.ROOT);
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    /** Location pill: the chosen city decides which cinemas are listed in the schedule. */
    private void setupCity() {
        TextView tvCity = findViewById(R.id.tvCity);
        tvCity.setText(Ui.getCity(this));
        findViewById(R.id.btnCity).setOnClickListener(v -> {
            int current = Arrays.asList(Cinemas.CITIES).indexOf(Ui.getCity(this));
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Choose your city")
                    .setSingleChoiceItems(Cinemas.CITIES, current, (d, which) -> {
                        Ui.setCity(this, Cinemas.CITIES[which]);
                        tvCity.setText(Cinemas.CITIES[which]);
                        d.dismiss();
                    })
                    .show();
        });
    }

    private void setupShortcuts() {
        shortcut(R.id.scCinema, R.drawable.ic_cinema, "Cinema", v -> {
            List<String> names = new ArrayList<>();
            for (int i : Cinemas.inCity(Ui.getCity(this))) names.add(Cinemas.name(i));
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Cinemas in " + Ui.getCity(this))
                    .setItems(names.toArray(new String[0]), null)
                    .setPositiveButton("Close", null)
                    .show();
        });
        shortcut(R.id.scMovies, R.drawable.ic_movie, "Movies", v -> {
            NestedScrollView scroll = findViewById(R.id.scroll);
            scroll.smoothScrollTo(0, findViewById(R.id.tvNowTitle).getTop());
        });
        shortcut(R.id.scSnacks, R.drawable.ic_snack, "Snacks", v -> startActivity(new Intent(this, FoodOrderActivity.class)));
    }

    private void shortcut(int id, int icon, String label, View.OnClickListener click) {
        View item = findViewById(id);
        ((ImageView) item.findViewById(R.id.ivShortcut)).setImageResource(icon);
        ((TextView) item.findViewById(R.id.tvShortcut)).setText(label);
        item.setOnClickListener(click);
    }

    private void setupSearchToggle() {
        View box = findViewById(R.id.searchBox);
        EditText etSearch = findViewById(R.id.etSearch);
        findViewById(R.id.btnSearch).setOnClickListener(v -> {
            boolean show = box.getVisibility() != View.VISIBLE;
            box.setVisibility(show ? View.VISIBLE : View.GONE);
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (show) {
                etSearch.requestFocus();
                imm.showSoftInput(etSearch, InputMethodManager.SHOW_IMPLICIT);
            } else {
                etSearch.setText("");
                imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
            }
        });
    }

    private void loadMovies() {
        progress.setVisibility(View.VISIBLE);
        tvError.setVisibility(View.GONE);
        content.setVisibility(View.GONE);

        db.collection("movies").get().addOnCompleteListener(this, task -> {
            if (!task.isSuccessful() || task.getResult() == null) {
                showError(task.getException());
                return;
            }
            allMovies.clear();
            boolean outdated = false;
            for (QueryDocumentSnapshot doc : task.getResult()) {
                Movie movie = doc.toObject(Movie.class);
                movie.id = doc.getId();
                allMovies.add(movie);
                if (movie.seedVersion < SeedData.VERSION) outdated = true;
            }
            // First run (empty) or an older movie list: write the current list automatically
            if (allMovies.isEmpty() || outdated) {
                seedMovies(allMovies);
                return;
            }
            allMovies.sort((a, b) -> Integer.compare(a.sortOrder, b.sortOrder));
            progress.setVisibility(View.GONE);
            content.setVisibility(View.VISIBLE);

            List<Movie> hero = new ArrayList<>();
            for (Movie m : allMovies) {
                if (m.isNowShowing() && m.backdropUrl != null && hero.size() < 5) hero.add(m);
            }
            heroAdapter.submit(hero);
            buildDots(hero.size());
            applyFilter();
        });
    }

    /** Replace the movie list with SeedData in one batch (old movies are removed), then reload. */
    private void seedMovies(List<Movie> existing) {
        WriteBatch batch = db.batch();
        List<String> keep = new ArrayList<>();
        for (Movie movie : SeedData.movies()) {
            batch.set(db.collection("movies").document(movie.id), movie);
            keep.add(movie.id);
        }
        for (Movie old : existing) {
            if (!keep.contains(old.id)) batch.delete(db.collection("movies").document(old.id));
        }
        batch.commit().addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) loadMovies();
            else showError(task.getException());
        });
    }

    private void showError(Exception e) {
        progress.setVisibility(View.GONE);
        tvError.setVisibility(View.VISIBLE);
        boolean denied = e instanceof FirebaseFirestoreException
                && ((FirebaseFirestoreException) e).getCode() == FirebaseFirestoreException.Code.PERMISSION_DENIED;
        tvError.setText(denied
                ? "Access denied by Firestore Rules.\nPublish the rules from README.md, then tap to try again."
                : "Could not load movies. Check your internet connection.\nTap to try again.");
    }

    private void applyFilter() {
        List<Movie> now = new ArrayList<>();
        List<Movie> soon = new ArrayList<>();
        for (Movie m : allMovies) {
            if (!selectedGenre.equals(ALL) && !selectedGenre.equals(m.genre)) continue;
            if (!query.isEmpty() && !m.title.toLowerCase(Locale.ROOT).contains(query)) continue;
            (m.isNowShowing() ? now : soon).add(m);
        }
        nowAdapter.submit(now);
        soonAdapter.submit(soon);
        tvEmptyNow.setVisibility(now.isEmpty() ? View.VISIBLE : View.GONE);
        tvEmptySoon.setVisibility(soon.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openDetail(Movie movie) {
        Intent intent = new Intent(this, MovieDetailActivity.class);
        intent.putExtra(MovieDetailActivity.EXTRA_MOVIE, movie);
        startActivity(intent);
    }
}
