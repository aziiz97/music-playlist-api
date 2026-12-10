package com.musicplaylist.shuffle;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.LongStream;

import static com.musicplaylist.TestSongs.song;
import static org.assertj.core.api.Assertions.assertThat;

class RandomShuffleStrategyTest {

    private final List<Song> songs = LongStream.rangeClosed(1, 20)
            .mapToObj(id -> song(id, "Artist " + id, Genre.POP))
            .toList();

    @Test
    void keepsTheSameSongs() {
        List<Song> shuffled = new RandomShuffleStrategy(new Random(1)).shuffle(songs);

        assertThat(shuffled).containsExactlyInAnyOrderElementsOf(songs);
    }

    @Test
    void changesTheOrder() {
        List<Song> shuffled = new RandomShuffleStrategy(new Random(1)).shuffle(songs);

        assertThat(shuffled).isNotEqualTo(songs);
    }

    @Test
    void isReproducibleWithTheSameSeed() {
        List<Song> first = new RandomShuffleStrategy(new Random(7)).shuffle(songs);
        List<Song> second = new RandomShuffleStrategy(new Random(7)).shuffle(songs);

        assertThat(first).isEqualTo(second);
    }

    @Test
    void doesNotModifyTheInput() {
        List<Song> input = new ArrayList<>(songs);

        new RandomShuffleStrategy(new Random(3)).shuffle(input);

        assertThat(input).isEqualTo(songs);
    }
}
