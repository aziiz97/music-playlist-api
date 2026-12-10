package com.musicplaylist.recommendation;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import com.musicplaylist.repository.SongRepository;
import com.musicplaylist.service.PlaylistService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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
     * Ranks the catalog songs that are not in {@code seed} by how well they fit it.
     * Returns an empty list when there is nothing to base the recommendations on.
     * <p>
     * Only the songs that can get a positive score (compatible genre or known artist) are fetched from the
     * database; they are then scored and ranked in memory.
     */
    public List<Recommendation> recommend(List<Song> seed, int limit) {
        PlaylistProfile profile = PlaylistProfile.of(seed);
        if (profile.isEmpty()) {
            return List.of();
        }
        Set<Long> alreadyIn = seed.stream().map(Song::getId).collect(Collectors.toSet());
        Set<Genre> compatibleGenres = profile.genreShares().keySet().stream()
                .flatMap(genre -> genre.compatibleGenres().stream())
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Genre.class)));

        return songRepository
                .findRecommendationCandidates(alreadyIn, compatibleGenres, profile.artistCounts().keySet())
                .stream()
                .map(song -> new Recommendation(song, score(profile, song)))
                .filter(recommendation -> recommendation.score() > 0)
                .sorted(Comparator.comparingDouble(Recommendation::score).reversed()
                        .thenComparing(recommendation -> recommendation.song().getId()))
                .limit(limit)
                .toList();
    }

    double score(PlaylistProfile profile, Song candidate) {
        double weighted = scorers.stream()
                .mapToDouble(scorer -> scorer.weight() * scorer.score(profile, candidate))
                .sum();
        return Math.round(weighted / totalWeight * 1000) / 1000.0;
    }
}
