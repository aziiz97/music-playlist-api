package com.musicplaylist.shuffle;

import com.musicplaylist.domain.Song;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Uniform Fisher-Yates shuffle.
 */
@Component
public class RandomShuffleStrategy implements ShuffleStrategy {

    private final RandomGenerator random;

    public RandomShuffleStrategy(RandomGenerator random) {
        this.random = random;
    }

    @Override
    public ShuffleMode mode() {
        return ShuffleMode.RANDOM;
    }

    @Override
    public List<Song> shuffle(List<Song> songs) {
        List<Song> result = new ArrayList<>(songs);
        Collections.shuffle(result, random);
        return result;
    }
}
