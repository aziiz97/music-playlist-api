package com.musicplaylist.analysis;

import com.musicplaylist.analysis.ArtistDiversityAnalyzer.ArtistCount;
import com.musicplaylist.analysis.ArtistDiversityAnalyzer.ArtistDiversity;
import com.musicplaylist.analysis.DurationAnalyzer.DurationStats;
import com.musicplaylist.analysis.GenreDistributionAnalyzer.GenreDistribution;
import com.musicplaylist.analysis.GenreDistributionAnalyzer.GenreShare;
import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.musicplaylist.TestSongs.song;
import static org.assertj.core.api.Assertions.assertThat;

class PlaylistAnalyzersTest {

    private final List<Song> songs = List.of(
            song(1, "Bohemian Rhapsody", "Queen", Genre.ROCK, 354),
            song(2, "Don't Stop Me Now", "Queen", Genre.ROCK, 209),
            song(3, "So What", "Miles Davis", Genre.JAZZ, 562),
            song(4, "Levels", "Avicii", Genre.ELECTRONIC, 202));

    @Test
    void computesDurationStats() {
        DurationStats stats = new DurationAnalyzer().analyze(songs);

        assertThat(stats.totalSeconds()).isEqualTo(1327);
        assertThat(stats.total()).isEqualTo("22m 07s");
        assertThat(stats.averageSeconds()).isEqualTo(331.8);
        assertThat(stats.longest().title()).isEqualTo("So What");
        assertThat(stats.shortest().title()).isEqualTo("Levels");
    }

    @Test
    void formatsLongDurationsWithHours() {
        assertThat(DurationAnalyzer.format(3723)).isEqualTo("1h 02m 03s");
    }

    @Test
    void computesGenreDistribution() {
        GenreDistribution distribution = new GenreDistributionAnalyzer().analyze(songs);

        assertThat(distribution.dominantGenre()).isEqualTo(Genre.ROCK);
        assertThat(distribution.genres()).containsExactly(
                new GenreShare(Genre.ROCK, 2, 50.0),
                new GenreShare(Genre.ELECTRONIC, 1, 25.0),
                new GenreShare(Genre.JAZZ, 1, 25.0));
    }

    @Test
    void computesArtistDiversity() {
        ArtistDiversity diversity = new ArtistDiversityAnalyzer().analyze(songs);

        assertThat(diversity.uniqueArtists()).isEqualTo(3);
        assertThat(diversity.diversityRatio()).isEqualTo(0.75);
        assertThat(diversity.consecutiveRepeats()).isEqualTo(1);
        assertThat(diversity.topArtists().getFirst()).isEqualTo(new ArtistCount("Queen", 2));
    }

    @Test
    void handlesEmptyPlaylist() {
        assertThat(new DurationAnalyzer().analyze(List.of()).longest()).isNull();
        assertThat(new GenreDistributionAnalyzer().analyze(List.of()).genres()).isEmpty();
        assertThat(new ArtistDiversityAnalyzer().analyze(List.of()).diversityRatio()).isZero();
    }
}
