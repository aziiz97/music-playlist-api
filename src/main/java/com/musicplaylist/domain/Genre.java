package com.musicplaylist.domain;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum Genre {
    ROCK,
    METAL,
    POP,
    ELECTRONIC,
    HIP_HOP,
    RNB,
    JAZZ,
    BLUES,
    CLASSICAL,
    REGGAE;

    private static final double SAME_GENRE = 1.0;
    private static final double RELATED_GENRE = 0.5;

    private static final Map<Genre, Set<Genre>> RELATED = new EnumMap<>(Genre.class);

    static {
        relate(ROCK, METAL);
        relate(ROCK, BLUES);
        relate(ROCK, POP);
        relate(POP, ELECTRONIC);
        relate(POP, RNB);
        relate(HIP_HOP, RNB);
        relate(HIP_HOP, ELECTRONIC);
        relate(HIP_HOP, REGGAE);
        relate(JAZZ, BLUES);
        relate(JAZZ, RNB);
        relate(JAZZ, CLASSICAL);
    }

    private static void relate(Genre a, Genre b) {
        RELATED.computeIfAbsent(a, g -> EnumSet.noneOf(Genre.class)).add(b);
        RELATED.computeIfAbsent(b, g -> EnumSet.noneOf(Genre.class)).add(a);
    }

    /**
     * Returns how well two genres fit together, from 0 (unrelated) to 1 (same genre).
     */
    public double compatibilityWith(Genre other) {
        if (this == other) {
            return SAME_GENRE;
        }
        return RELATED.getOrDefault(this, Set.of()).contains(other) ? RELATED_GENRE : 0.0;
    }

    /**
     * This genre and every genre related to it, i.e. all genres with a compatibility above 0.
     */
    public Set<Genre> compatibleGenres() {
        Set<Genre> genres = EnumSet.of(this);
        genres.addAll(RELATED.getOrDefault(this, Set.of()));
        return genres;
    }
}
