package com.musicplaylist.recommendation;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import com.musicplaylist.service.SongService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The service only scores a few candidates fetched per genre. These tests check that it always returns
 * exactly what scoring every song of the catalog would.
 */
@SpringBootTest
@Transactional
class RecommendationServiceTest {

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private SongService songService;

    static Stream<Arguments> seeds() {
        return Stream.of(
                Arguments.of(List.of(1L, 2L, 4L), 3),
                Arguments.of(List.of(1L), 2),
                Arguments.of(List.of(10L), 2),
                Arguments.of(List.of(6L, 24L), 3),
                Arguments.of(List.of(15L, 19L), 4),
                Arguments.of(List.of(24L, 28L, 33L), 5),
                Arguments.of(List.of(31L), 3),
                Arguments.of(List.of(7L, 8L), 1),
                Arguments.of(List.of(1L, 2L, 4L), 50));
    }

    @ParameterizedTest(name = "seed {0}, limit {1}")
    @MethodSource("seeds")
    void returnsTheSameResultAsScoringTheWholeCatalog(List<Long> seedIds, int limit) {
        List<Song> seed = songService.getAllInOrder(seedIds);

        assertThat(recommendationService.recommend(seed, limit)).isEqualTo(scoreWholeCatalog(seed, limit));
    }

    @Test
    void staysExactWhenGenresHaveManyMoreSongsThanRequested() {
        for (int i = 1; i <= 40; i++) {
            songService.create(new Song("Rock filler " + i, "Band " + i, null, Genre.ROCK, 200));
        }
        for (int i = 1; i <= 5; i++) {
            songService.create(new Song("Queen rarity " + i, "Queen", null, Genre.ROCK, 200));
            songService.create(new Song("Queen goes jazz " + i, "Queen", null, Genre.JAZZ, 200));
            songService.create(new Song("Queen goes reggae " + i, "Queen", null, Genre.REGGAE, 200));
        }
        // Bohemian Rhapsody (Queen, rock) and So What (Miles Davis, jazz)
        List<Song> seed = songService.getAllInOrder(List.of(1L, 24L));

        for (int limit : new int[] {1, 3, 8, 20, 50}) {
            assertThat(recommendationService.recommend(seed, limit))
                    .as("limit %d", limit)
                    .isEqualTo(scoreWholeCatalog(seed, limit));
        }
    }

    @Test
    void returnsNothingWhenNoRecommendationIsAsked() {
        assertThat(recommendationService.recommend(songService.getAllInOrder(List.of(1L)), 0)).isEmpty();
    }

    /**
     * Reference implementation: scores every song of the (small) test catalog.
     */
    private List<Recommendation> scoreWholeCatalog(List<Song> seed, int limit) {
        PlaylistProfile profile = PlaylistProfile.of(seed);
        Set<Long> seedIds = seed.stream().map(Song::getId).collect(Collectors.toSet());
        return songService.search(null, null, PageRequest.of(0, 1000)).stream()
                .filter(song -> !seedIds.contains(song.getId()))
                .map(song -> new Recommendation(song, recommendationService.score(profile, song)))
                .filter(recommendation -> recommendation.score() > 0)
                .sorted(Comparator.comparingDouble(Recommendation::score).reversed()
                        .thenComparing(recommendation -> recommendation.song().getId()))
                .limit(limit)
                .toList();
    }
}
