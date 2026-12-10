package com.musicplaylist.recommendation;

import com.musicplaylist.domain.Genre;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.musicplaylist.TestSongs.song;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class SongScorersTest {

    private final PlaylistProfile profile = PlaylistProfile.of(List.of(
            song(1, "Queen", Genre.ROCK),
            song(2, "Nirvana", Genre.ROCK),
            song(3, "Miles Davis", Genre.JAZZ),
            song(4, "John Coltrane", Genre.JAZZ)));

    @Test
    void profileComputesGenreSharesAndArtistCounts() {
        assertThat(profile.size()).isEqualTo(4);
        assertThat(profile.genreShares()).containsEntry(Genre.ROCK, 0.5).containsEntry(Genre.JAZZ, 0.5);
        assertThat(profile.artistCounts()).containsEntry("queen", 1L).hasSize(4);
    }

    @Test
    void genreScoreBlendsCompatibilityWithEveryGenreOfThePlaylist() {
        GenreCompatibilityScorer scorer = new GenreCompatibilityScorer();

        assertThat(scorer.score(profile, song(10, "X", Genre.ROCK))).isCloseTo(0.5, within(1e-9));
        assertThat(scorer.score(profile, song(11, "X", Genre.METAL))).isCloseTo(0.25, within(1e-9));
        assertThat(scorer.score(profile, song(12, "X", Genre.BLUES))).isCloseTo(0.5, within(1e-9));
        assertThat(scorer.score(profile, song(13, "X", Genre.REGGAE))).isZero();
    }

    @Test
    void artistScoreFavoursKnownArtists() {
        ArtistAffinityScorer scorer = new ArtistAffinityScorer();

        assertThat(scorer.score(profile, song(10, "QUEEN", Genre.POP))).isEqualTo(1.0);
        assertThat(scorer.score(profile, song(11, "Daft Punk", Genre.POP))).isZero();
    }
}
