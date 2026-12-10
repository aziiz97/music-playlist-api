package com.musicplaylist.shuffle;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;

/**
 * Spreads each genre evenly over the whole playlist.
 * <p>
 * Each genre with {@code k} songs gets a random offset {@code o} in [0, 1), and its i-th song is placed
 * at position {@code (i + o) / k} on a [0, 1) line. Sorting all songs by position interleaves the genres
 * proportionally to their size: a genre with half of the songs shows up every other track.
 */
@Component
public class GenreBalancedShuffleStrategy implements ShuffleStrategy {

    private final RandomGenerator random;

    public GenreBalancedShuffleStrategy(RandomGenerator random) {
        this.random = random;
    }

    @Override
    public ShuffleMode mode() {
        return ShuffleMode.GENRE_BALANCED;
    }

    @Override
    public List<Song> shuffle(List<Song> songs) {
        Map<Genre, List<Song>> byGenre = new EnumMap<>(Genre.class);
        for (Song song : songs) {
            byGenre.computeIfAbsent(song.getGenre(), genre -> new ArrayList<>()).add(song);
        }

        List<Slot> slots = new ArrayList<>(songs.size());
        for (List<Song> group : byGenre.values()) {
            Collections.shuffle(group, random);
            double offset = random.nextDouble();
            for (int i = 0; i < group.size(); i++) {
                slots.add(new Slot(group.get(i), (i + offset) / group.size()));
            }
        }

        slots.sort(Comparator.comparingDouble(Slot::position));
        return slots.stream().map(Slot::song).toList();
    }

    private record Slot(Song song, double position) {
    }
}
