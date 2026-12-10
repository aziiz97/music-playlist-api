package com.musicplaylist.recommendation;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Summary of a playlist's content, computed once and shared by all scorers.
 *
 * @param genreShares  share of each genre in the playlist (values sum to 1)
 * @param artistCounts number of songs per artist (normalized artist key)
 */
public record PlaylistProfile(Map<Genre, Double> genreShares, Map<String, Long> artistCounts, int size) {

    public static PlaylistProfile of(List<Song> songs) {
        Map<Genre, Double> genreShares = new EnumMap<>(Genre.class);
        Map<String, Long> artistCounts = new HashMap<>();
        for (Song song : songs) {
            genreShares.merge(song.getGenre(), 1.0, Double::sum);
            artistCounts.merge(song.artistKey(), 1L, Long::sum);
        }
        genreShares.replaceAll((genre, count) -> count / songs.size());
        return new PlaylistProfile(Map.copyOf(genreShares), Map.copyOf(artistCounts), songs.size());
    }

    public boolean isEmpty() {
        return size == 0;
    }
}
