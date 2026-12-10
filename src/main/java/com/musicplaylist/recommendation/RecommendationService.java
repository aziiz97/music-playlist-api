package com.musicplaylist.recommendation;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import com.musicplaylist.repository.SongRepository;
import com.musicplaylist.service.PlaylistService;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Recommends catalog songs for a playlist, in two steps:
 * <ol>
 *   <li>retrieval: a few small queries fetch a set of candidates that is sure to contain the best songs;</li>
 *   <li>ranking: every {@link SongScorer} scores the candidates and the best ones are kept.</li>
 * </ol>
 */
@Service
@Transactional(readOnly = true)
public class RecommendationService {

    private final PlaylistService playlistService;
    private final SongRepository songRepository;
    private final List<SongScorer> scorers;
    private final double totalWeight;

    public RecommendationService(PlaylistService playlistService,
                                 SongRepository songRepository,
                                 List<SongScorer> scorers) {
        this.playlistService = playlistService;
        this.songRepository = songRepository;
        this.scorers = List.copyOf(scorers);
        this.totalWeight = scorers.stream().mapToDouble(SongScorer::weight).sum();
        if (totalWeight <= 0) {
            throw new IllegalStateException("Song scorers must have a positive total weight");
        }
    }

    public List<Recommendation> recommendForPlaylist(Long playlistId, int limit) {
        return recommend(playlistService.get(playlistId).getSongs(), limit);
    }

    /**
     * Ranks the catalog songs that are not in {@code seed} by how well they fit it, best first.
     * Returns an empty list when there is nothing to base the recommendations on.
     */
    public List<Recommendation> recommend(List<Song> seed, int limit) {
        PlaylistProfile profile = PlaylistProfile.of(seed);
        if (profile.isEmpty() || limit <= 0) {
            return List.of();
        }
        Set<Long> excludedIds = seed.stream().map(Song::getId).collect(Collectors.toSet());

        return findCandidates(profile, excludedIds, limit).stream()
                .map(song -> new Recommendation(song, score(profile, song)))
                .filter(recommendation -> recommendation.score() > 0)
                .sorted(Comparator.comparingDouble(Recommendation::score).reversed()
                        .thenComparing(recommendation -> recommendation.song().getId()))
                .limit(limit)
                .toList();
    }

    /**
     * Fetches at most {@code (2 × compatible genres + 1) × limit} songs, whatever the size of the catalog,
     * among which are the best {@code limit} recommendations.
     * <p>
     * With the current scorers, the score of a song only depends on its genre and on whether its artist is
     * already in the playlist, and ties are broken by id. Within a genre, songs by the playlist's artists
     * come first, then the others, each group by id. So the first {@code limit} songs by the playlist's
     * artists plus the first {@code limit} songs of the genre always include the genre's best
     * {@code limit} songs. Songs of the other genres only score through their artist, so the first
     * {@code limit} of those by the playlist's artists complete the set. Every query reads at most
     * {@code limit} rows through an index.
     * <p>
     * A new scorer that can favour other songs (popularity...) comes with its own retrieval query.
     */
    private Collection<Song> findCandidates(PlaylistProfile profile, Set<Long> excludedIds, int limit) {
        Set<String> artistKeys = profile.artistCounts().keySet();
        Set<Genre> compatibleGenres = profile.genreShares().keySet().stream()
                .flatMap(genre -> genre.compatibleGenres().stream())
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Genre.class)));
        Limit max = Limit.of(limit);

        Map<Long, Song> candidates = new LinkedHashMap<>();
        for (Genre genre : compatibleGenres) {
            addAll(candidates, songRepository.findFirstOfGenreByArtists(genre, artistKeys, excludedIds, max));
            addAll(candidates, songRepository.findFirstOfGenre(genre, excludedIds, max));
        }
        addAll(candidates,
                songRepository.findFirstByArtistsOutsideGenres(artistKeys, compatibleGenres, excludedIds, max));
        return candidates.values();
    }

    private static void addAll(Map<Long, Song> candidates, List<Song> songs) {
        songs.forEach(song -> candidates.putIfAbsent(song.getId(), song));
    }

    double score(PlaylistProfile profile, Song candidate) {
        double weighted = scorers.stream()
                .mapToDouble(scorer -> scorer.weight() * scorer.score(profile, candidate))
                .sum();
        return Math.round(weighted / totalWeight * 1000) / 1000.0;
    }
}
