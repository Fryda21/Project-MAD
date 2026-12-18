package com.example.projectmad;

import java.util.ArrayList;
import java.util.List;

/**
 * Movies in Indonesian cinemas around December 2026 (details and images from themoviedb.org).
 * Written to Firestore when the "movies" collection is empty or holds an older seed version.
 */
public final class SeedData {
    /** Raise this after changing the list so existing Firestore data is replaced. */
    public static final int VERSION = 3;

    private static final String POSTER = "https://image.tmdb.org/t/p/w500/";
    private static final String BACKDROP = "https://image.tmdb.org/t/p/w780/";

    private SeedData() {}

    public static List<Movie> movies() {
        List<Movie> list = new ArrayList<>();
        // ---- Now showing (the first five with a backdrop appear in the Home banner) ----
        add(list, "avengers_doomsday", "Avengers: Doomsday", "Action", 165, "13+",
                "Anthony & Joe Russo", "now", "16 Dec 2026", "#2B3A67",
                "jzPwsojjFStf5lR5Nm07w2hH56G.jpg", "tXNt66khUBZcusc22INKCeGRr4l.jpg",
                "Earth's mightiest heroes reunite against Doctor Doom, a threat powerful enough "
                        + "to tear the multiverse apart.");
        add(list, "dune_part_three", "Dune: Part Three", "Sci-Fi", 150, "13+",
                "Denis Villeneuve", "now", "16 Dec 2026", "#B9772E",
                "hGdHYUgj0gr5qYRBxjKgfp69OOn.jpg", "Ab0xvjvnZIbqKUItfX08jf1qH17.jpg",
                "Years after his rise to power, Paul Atreides rules as emperor and must face "
                        + "the consequences of the holy war fought in his name.");
        add(list, "mdpl_3726", "3726 MDPL", "Drama", 94, "13+",
                "Fajar Bustomi", "now", "3 Dec 2026", "#3E7C59",
                "jIreaa4RpdfLvABR1yjLN5nCD6m.jpg", "5Hi7bdFmHpUzBoE652Eq1URs7ht.jpg",
                "A love story between Rangga and Andini that unfolds on the trail to the summit "
                        + "of Mount Rinjani.");
        add(list, "violent_night_2", "Violent Night 2", "Action", 110, "17+",
                "Tommy Wirkola", "now", "2 Dec 2026", "#8E1B1B",
                "t0zYMWVgI04TaPfKRmsDWzHkwJ2.jpg", "1YOXsFT9UUZxs1R5j6RGjueI3G6.jpg",
                "Santa has lost his magic, yet with Mrs. Claus at his side he must defend a "
                        + "shopping mall and win back his belief in goodness.");
        add(list, "your_name", "Your Name. (4K Remaster)", "Animation", 106, "13+",
                "Makoto Shinkai", "now", "2 Dec 2026", "#4A6FA5",
                "vfJFJPepRKapMd5G2ro7klIRysq.jpg", "mMtUybQ6hL24FXo0F3Z4j2KG7kZ.jpg",
                "Two teenagers who have never met start waking up in each other's bodies, "
                        + "and search for each other across time and distance.");
        add(list, "behemoth", "Behemoth!", "Drama", 127, "17+",
                "Tony Gilroy", "now", "4 Dec 2026", "#1F3B4D",
                "bcyGYWfcXr0GnXewaE5gkvYy1iQ.jpg", "b3YTMlknqSqJVV7I45kIQNVzErs.jpg",
                "A celebrated cellist comes home to Los Angeles after twenty years on tour, and "
                        + "his devotion to music leads him on a life-changing journey.");
        add(list, "hajatan_setan", "Hajatan Setan", "Horror", 99, "17+",
                "Bambang Drias & Eko Kristianto", "now", "3 Dec 2026", "#5B1A1A",
                "dCVBqPxyV4eUsUEn1JsBxBebBBz.jpg", "kOtozhUgLfjPeCTit6X4hMVzaq4.jpg",
                "An Indonesian horror thriller in which a family celebration turns into a "
                        + "terrifying night.");
        add(list, "yang_datang_dan_yang_pergi", "Yang Datang dan Yang Pergi", "Drama", 112, "13+",
                "Nurman Hakim & Nan Achnas", "now", "3 Dec 2026", "#7A5C3E",
                "5ibn4YQ0Y8LDM5WpoWIKb7IvAQa.jpg", "1OEljFAJ37x9PzP3tA3JZWOo07i.jpg",
                "A young woman inherits her family's guesthouse, where an old flame and new "
                        + "guests bring love and betrayal into her family's life.");
        add(list, "desember_jani", "Desember Jani", "Drama", 101, "SU",
                "Ariani Darmawan", "now", "10 Dec 2026", "#3D6E8C",
                "rmF3JezLg5ZpFmvOXy50gTwGaWE.jpg", null,
                "Over four days in December, thirteen-year-old Jani must choose between staying "
                        + "silent and confronting the mother who drove her sister away.");
        add(list, "sara", "Sara", "Drama", 99, "17+",
                "Ismail Basbeth", "now", "10 Dec 2026", "#6B4C7A",
                "ucI5ChEvFEXPtm3RYoGeoVqJFDm.jpg", null,
                "A transgender woman returns to her remote village for her father's funeral and "
                        + "finds herself a stranger to her community and to her ailing mother.");
        add(list, "pok_ame_ame", "Pok Ame Ame", "Horror", 81, "13+",
                "OK Mahadi & Dodo Brasco", "now", "10 Dec 2026", "#3B3B3B",
                "un7cFzfieXNwSk2ZV04o0w24HHR.jpg", null,
                "When her late mother appears at home and her brother disappears, a young woman "
                        + "enters a cursed house from a local legend.");
        add(list, "ratu_petaka", "Ratu Petaka", "Horror", 0, "17+",
                "Gandhi Fernando", "now", "3 Dec 2026", "#7A1F4B",
                "kjun3G2yhA6JniSROeXPriPWWR9.jpg", null,
                "Five beauty pageant finalists who covered up a rival's death are hunted by a "
                        + "mysterious revenge after they win their crowns.");
        add(list, "asterix_nubia", "Asterix & Obelix: The Kingdom of Nubia", "Animation", 86, "SU",
                "Alexandre Heboyan", "now", "4 Dec 2026", "#D4A017",
                "mxDsm7jKW1G7LNTtvp1C0ID9gN5.jpg", null,
                "The two famous Gauls leave their village for a new adventure in the faraway "
                        + "kingdom of Nubia.");
        add(list, "dune_part_two", "Dune: Part Two (Re-release)", "Sci-Fi", 167, "13+",
                "Denis Villeneuve", "now", "Limited run", "#A0522D",
                "uOYAbN3F5n3ne8TzWjzVEvQ7XGX.jpg", null,
                "Paul Atreides joins Chani and the Fremen to take revenge on the conspirators "
                        + "who destroyed his family. Back on the big screen for one week.");
        // ---- Coming soon ----
        add(list, "angry_birds_3", "The Angry Birds Movie 3", "Animation", 96, "SU",
                "John Rice", "soon", "23 Dec 2026", "#C0392B",
                "xyml31x5gu23tOMIFJ43XO4aTD6.jpg", null,
                "Red and the flock are back for a new, chaotic adventure with their old rivals, the pigs.");
        add(list, "five_cm_revolusi_hati", "5 cm: Revolusi Hati", "Drama", 121, "13+",
                "Emil Heradi", "soon", "24 Dec 2026", "#2E86AB",
                "84APhzDJT8v1AkPyufxOe8KEat2.jpg", null,
                "A story of friendship, dreams and the journey to the top of a mountain.");
        add(list, "filosofi_teras", "Filosofi Teras", "Drama", 112, "13+",
                "Affandi Abdul Rachman", "soon", "24 Dec 2026", "#5C7A4A",
                "mKBIwr6I4BP8vye3pklxwKBWu4J.jpg", null,
                "A young breadwinner fights to pay off the debt on her late father's house and "
                        + "must learn to accept what she cannot control.");
        add(list, "datang_akan_pergi", "Datang Akan Pergi", "Horror", 99, "13+",
                "Upi", "soon", "24 Dec 2026", "#2D2D4A",
                "oBGuuC1MeAuqlwkIh7YOE6Aghqn.jpg", null,
                "Four school friends gather to say goodbye, not knowing it may be the last time "
                        + "they are ever together.");
        add(list, "jumanji_open_world", "Jumanji: Open World", "Comedy", 121, "13+",
                "Jake Kasdan", "soon", "25 Dec 2026", "#2F6B3A",
                "eo1lbyYVkOcgAf3AsgKcLb5hOS1.jpg", null,
                "The players are pulled back into Jumanji for a brand-new game, bigger and wilder than before.");
        add(list, "werwulf", "Werwulf", "Horror", 121, "17+",
                "Robert Eggers", "soon", "25 Dec 2026", "#3A3226",
                "imnkSt4PSQpxIuyiRpJCiLk3SZz.jpg", null,
                "In medieval England, a mute peasant cursed to turn into a wolf at every full moon "
                        + "is forced to join a royal wolf hunt.");
        add(list, "mr_irrelevant", "Mr. Irrelevant", "Drama", 125, "13+",
                "Jonathan Levine", "soon", "25 Dec 2026", "#1E4D8C",
                "v9xESDLVKXw9CqzbzA7MNWs1ROT.jpg", null,
                "The true story of John Tuggle, the last pick of the 1983 NFL draft, who beats the "
                        + "odds while facing a personal battle.");
        add(list, "beneran_horor", "Beneran Horor", "Comedy", 0, "13+",
                "Anto Tanjung", "soon", "31 Dec 2026", "#4B3869",
                "pmwg8DtQyTph5491CaGjuS90ovl.jpg", null,
                "An Indonesian horror comedy to close the year.");
        add(list, "elsinore", "Elsinore", "Drama", 111, "17+",
                "Simon Stone", "soon", "29 Jan 2027", "#26323F",
                "kohUtEueIVyDXC30MaOdi36aAwn.jpg", null,
                "Based on a true story: a gifted actor faces his own mortality with courage and humour.");
        return list;
    }

    private static void add(List<Movie> list, String id, String title, String genre, int durationMin,
                            String age, String director, String status, String release, String color,
                            String poster, String backdrop, String synopsis) {
        Movie m = new Movie(id, title, genre, durationMin, age, director, status, release, color,
                POSTER + poster, synopsis);
        m.backdropUrl = backdrop == null ? null : BACKDROP + backdrop;
        m.sortOrder = list.size();
        m.seedVersion = VERSION;
        list.add(m);
    }
}
