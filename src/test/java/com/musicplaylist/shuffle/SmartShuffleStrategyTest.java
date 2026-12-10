package com.musicplaylist.shuffle;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static com.musicplaylist.TestSongs.song;
import static org.assertj.core.api.Assertions.assertThat;

class SmartShuffleStrategyTest {

    private final List<Song> songs = List.of(
            song(1, "Queen", Genre.ROCK),
            song(2, "Queen", Genre.ROCK),
            song(3, "Queen", Genre.ROCK),
            song(4, "Daft Punk", Genre.ELECTRONIC),
            song(5, "Daft Punk", Genre.ELECTRONIC),
            song(6, "Miles Davis", Genre.JAZZ),
            song(7, "Miles Davis", Genre.JAZZ),
            song(8, "Nirvana", Genre.ROCK));

    @ParameterizedTest
    @ValueSource(longs = {0, 1, 2, 3, 4, 5, 42, 1234, 99999})
    void neverPlaysTheSameArtistTwiceInARow(long seed) {
        List<Song> shuffled = new SmartShuffleStrategy(new Random(seed)).shuffle(songs);

        assertThat(shuffled).containsExactlyInAnyOrderElementsOf(songs);
        assertThat(consecutiveSameArtist(shuffled)).isZero();
    }

    @Test
    void ignoresArtistCaseAndSpaces() {
        List<Song> input = List.of(
                song(1, "Queen", Genre.ROCK),
                song(2, " queen ", Genre.ROCK),
                song(3, "Nirvana", Genre.ROCK));

        List<Song> shuffled = new SmartShuffleStrategy(new Random(5)).shuffle(input);

        assertThat(shuffled.get(1).getArtist()).isEqualTo("Nirvana");
    }

    @Test
    void keepsRepetitionsToTheMinimumWhenTheyCannotBeAvoided() {
        List<Song> input = List.of(
                song(1, "Queen", Genre.ROCK),
                song(2, "Queen", Genre.ROCK),
                song(3, "Queen", Genre.ROCK),
                song(4, "Queen", Genre.ROCK),
                song(5, "Nirvana", Genre.ROCK));

        List<Song> shuffled = new SmartShuffleStrategy(new Random(5)).shuffle(input);

        assertThat(shuffled).containsExactlyInAnyOrderElementsOf(input);
        assertThat(consecutiveSameArtist(shuffled)).isEqualTo(2);
    }

    @Test
    void handlesEmptyPlaylist() {
        assertThat(new SmartShuffleStrategy(new Random()).shuffle(List.of())).isEmpty();
    }

    private static long consecutiveSameArtist(List<Song> songs) {
        return IntStream.range(1, songs.size())
                .filter(i -> songs.get(i).artistKey().equals(songs.get(i - 1).artistKey()))
                .count();
    }
}
