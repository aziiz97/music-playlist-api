package com.musicplaylist.shuffle;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Random;

import static com.musicplaylist.TestSongs.song;
import static org.assertj.core.api.Assertions.assertThat;

class GenreBalancedShuffleStrategyTest {

    private final List<Song> songs = List.of(
            song(1, "A", Genre.ROCK),
            song(2, "B", Genre.ROCK),
            song(3, "C", Genre.ROCK),
            song(4, "D", Genre.JAZZ),
            song(5, "E", Genre.JAZZ),
            song(6, "F", Genre.JAZZ),
            song(7, "G", Genre.POP),
            song(8, "H", Genre.POP),
            song(9, "I", Genre.POP));

    @ParameterizedTest
    @ValueSource(longs = {0, 1, 2, 3, 42, 2024})
    void interleavesGenresEvenly(long seed) {
        List<Song> shuffled = new GenreBalancedShuffleStrategy(new Random(seed)).shuffle(songs);

        assertThat(shuffled).containsExactlyInAnyOrderElementsOf(songs);
        for (int block = 0; block < 3; block++) {
            List<Genre> genres = shuffled.subList(block * 3, block * 3 + 3).stream()
                    .map(Song::getGenre)
                    .toList();
            assertThat(genres).containsExactlyInAnyOrder(Genre.ROCK, Genre.JAZZ, Genre.POP);
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 1, 2, 3, 42, 2024})
    void spreadsTheDominantGenre(long seed) {
        List<Song> input = List.of(
                song(1, "A", Genre.ROCK),
                song(2, "B", Genre.ROCK),
                song(3, "C", Genre.ROCK),
                song(4, "D", Genre.ROCK),
                song(5, "E", Genre.JAZZ),
                song(6, "F", Genre.JAZZ),
                song(7, "G", Genre.JAZZ),
                song(8, "H", Genre.JAZZ));

        List<Song> shuffled = new GenreBalancedShuffleStrategy(new Random(seed)).shuffle(input);

        for (int i = 1; i < shuffled.size(); i++) {
            assertThat(shuffled.get(i).getGenre()).isNotEqualTo(shuffled.get(i - 1).getGenre());
        }
    }
}
