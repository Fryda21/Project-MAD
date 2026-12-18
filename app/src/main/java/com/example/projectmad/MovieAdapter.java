package com.example.projectmad;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Movie posters in the horizontal lists (and hero carousel) on Home. */
public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.Holder> {

    public interface OnMovieClick {
        void onClick(Movie movie);
    }

    private final List<Movie> items = new ArrayList<>();
    private final int layoutRes;
    private final OnMovieClick listener;

    public MovieAdapter(int layoutRes, OnMovieClick listener) {
        this.layoutRes = layoutRes;
        this.listener = listener;
    }

    public void submit(List<Movie> movies) {
        items.clear();
        items.addAll(movies);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutRes, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Movie m = items.get(position);
        h.initial.setText(m.title.substring(0, 1));
        Posters.show(h.poster, h.initial, m);
        if (h.backdrop != null) {           // hero banner: wide image behind the poster
            h.backdropInitial.setText(h.initial.getText());
            Posters.showWide(h.backdrop, h.backdropInitial, m);
        }
        h.posterTitle.setText(m.title);
        h.age.setText(m.ageRating);
        String badge = m.rating > 0 ? String.format(Locale.US, "Rating %.1f", m.rating)
                : m.isNowShowing() ? "" : m.releaseDate;
        if (h.badge != null) {
            h.badge.setText(badge);
            h.badge.setVisibility(badge.isEmpty() ? View.GONE : View.VISIBLE);
        }
        // coming soon cards already show the date, so keep the line short
        h.meta.setText(m.isNowShowing() || h.badge == null ? m.genre + " • " + m.durationLabel() : m.genre);
        h.itemView.setOnClickListener(v -> listener.onClick(m));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final View poster, backdrop;
        final TextView initial, posterTitle, badge, age, meta, backdropInitial;

        Holder(View v) {
            super(v);
            poster = v.findViewById(R.id.poster);
            initial = v.findViewById(R.id.tvInitial);
            posterTitle = v.findViewById(R.id.tvPosterTitle);
            badge = v.findViewById(R.id.tvBadge);
            age = v.findViewById(R.id.tvAge);
            meta = v.findViewById(R.id.tvMeta);
            backdrop = v.findViewById(R.id.backdrop);
            backdropInitial = v.findViewById(R.id.tvBackdropInitial);
        }
    }
}
