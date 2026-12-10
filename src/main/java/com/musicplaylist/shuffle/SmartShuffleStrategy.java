package com.musicplaylist.shuffle;

import com.musicplaylist.domain.Song;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;

/**
 * Shuffles while avoiding two consecutive songs by the same artist.
 * <p>
 * Songs are grouped by artist (each group shuffled), then the next song is always taken from the artist
 * with the most remaining songs, excluding the artist just played. Picking the largest group first is what
 * makes the result free of repetitions whenever such an order exists; ties are broken randomly.
 * When it is impossible (e.g. most songs are by the same artist), repetitions are pushed to the end.
 */
@Component
public class SmartShuffleStrategy implements ShuffleStrategy {

    private final RandomGenerator random;

    public SmartShuffleStrategy(RandomGenerator random) {
        this.random = random;
    }

    @Override
    public ShuffleMode mode() {
        return ShuffleMode.SMART;
    }

    @Override
    public List<Song> shuffle(List<Song> songs) {
        List<Song> shuffled = new ArrayList<>(songs);
        Collections.shuffle(shuffled, random);

        Map<String, Deque<Song>> byArtist = new LinkedHashMap<>();
        for (Song song : shuffled) {
            byArtist.computeIfAbsent(song.artistKey(), artist -> new ArrayDeque<>()).add(song);
        }

        List<Song> result = new ArrayList<>(songs.size());
        String previousArtist = null;
        while (!byArtist.isEmpty()) {
            String artist = pickNextArtist(byArtist, previousArtist);
            Deque<Song> remaining = byArtist.get(artist);
            result.add(remaining.poll());
            if (remaining.isEmpty()) {
                byArtist.remove(artist);
            }
            previousArtist = artist;
        }
        return result;
    }

    private String pickNextArtist(Map<String, Deque<Song>> byArtist, String previousArtist) {
        List<String> candidates = new ArrayList<>();
        int max = 0;
        for (Map.Entry<String, Deque<Song>> entry : byArtist.entrySet()) {
            boolean onlyChoiceLeft = byArtist.size() == 1;
            if (entry.getKey().equals(previousArtist) && !onlyChoiceLeft) {
                continue;
            }
            int size = entry.getValue().size();
            if (size > max) {
                max = size;
                candidates.clear();
            }
            if (size == max) {
                candidates.add(entry.getKey());
            }
        }
        return candidates.get(random.nextInt(candidates.size()));
    }
}
