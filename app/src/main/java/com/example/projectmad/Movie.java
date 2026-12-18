package com.example.projectmad;

import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

/** One document in the Firestore collection "movies". Serializable so it can be sent through an Intent. */
public class Movie implements Serializable {
    @Exclude public String id;   // = Firestore document id, not stored as a field
    public String title;
    public String genre;
    public int durationMin;      // 0 = not announced yet
    public double rating;        // 0 = no rating yet
    public String ageRating;
    public String director;
    public String synopsis;
    public String status;        // "now" = now showing, "soon" = coming soon
    public String releaseDate;   // e.g. "16 Dec 2026"
    public String color;         // fallback poster colour, e.g. "#3A47D5"
    public String posterUrl;     // official poster image (TMDB)
    public String backdropUrl;   // wide image for banners, may be null
    public int sortOrder;
    public int seedVersion;

    public Movie() {}            // required by document.toObject(Movie.class)

    public Movie(String id, String title, String genre, int durationMin, String ageRating, String director,
                 String status, String releaseDate, String color, String posterUrl, String synopsis) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.durationMin = durationMin;
        this.ageRating = ageRating;
        this.director = director;
        this.status = status;
        this.releaseDate = releaseDate;
        this.color = color;
        this.posterUrl = posterUrl;
        this.synopsis = synopsis;
    }

    @Exclude
    public boolean isNowShowing() {
        return "now".equals(status);
    }

    @Exclude
    public String durationLabel() {
        return durationMin > 0 ? durationMin + " min" : "Duration TBA";
    }
}
