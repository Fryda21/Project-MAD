package com.example.projectmad;

import android.annotation.SuppressLint;
import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

/**
 * Shows a movie poster, in this order:
 * 1. a local photo res/drawable/poster_&lt;movieId&gt; (works offline),
 * 2. the poster URL from Firestore, loaded with Glide,
 * 3. a colour gradient with the title's initial.
 */
public final class Posters {
    private Posters() {}

    @SuppressLint("DiscouragedApi")   // looking up by name lets new posters work without code changes
    private static int localResource(View anyView, String movieId) {
        if (movieId == null) return 0;
        return anyView.getResources().getIdentifier(
                "poster_" + movieId, "drawable", anyView.getContext().getPackageName());
    }

    /** posterFrame must contain an ImageView with id ivPoster; initial is the big faded letter. */
    public static void show(View posterFrame, View initial, String movieId, String color, String posterUrl) {
        Ui.applyPoster(posterFrame, color);
        ImageView image = posterFrame.findViewById(R.id.ivPoster);
        int res = localResource(posterFrame, movieId);
        boolean hasUrl = posterUrl != null && !posterUrl.isEmpty();

        if (res != 0) {
            Glide.with(image).load(res).centerCrop().into(image);
        } else if (hasUrl) {
            Glide.with(image).load(posterUrl).centerCrop().into(image);
        } else {
            Glide.with(image).clear(image);
        }
        boolean photo = res != 0 || hasUrl;
        image.setVisibility(photo ? View.VISIBLE : View.GONE);
        initial.setVisibility(photo ? View.GONE : View.VISIBLE);
    }

    public static void show(View posterFrame, View initial, Movie movie) {
        show(posterFrame, initial, movie.id, movie.color, movie.posterUrl);
    }

    /** Wide banner: the landscape backdrop when the movie has one, otherwise the poster. */
    public static void showWide(View frame, View initial, Movie movie) {
        if (movie.backdropUrl == null || movie.backdropUrl.isEmpty()) {
            show(frame, initial, movie);
            return;
        }
        Ui.applyPoster(frame, movie.color);
        ImageView image = frame.findViewById(R.id.ivPoster);
        Glide.with(image).load(movie.backdropUrl).centerCrop().into(image);
        image.setVisibility(View.VISIBLE);
        initial.setVisibility(View.GONE);
    }
}
