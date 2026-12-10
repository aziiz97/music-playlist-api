package com.musicplaylist.recommendation;

import com.musicplaylist.domain.Song;
import org.springframework.stereotype.Component;

/**
 * How well the candidate's genre fits the genres of the playlist, weighted by how present each genre is.
 */
@Component
public class GenreCompatibilityScorer implements SongScorer {

    @Override
    public double weight() {
        return 0.75;
    }

    @Override
    public double score(PlaylistProfile profile, Song candidate) {
        return profile.genreShares().entrySet().stream()
                .mapToDouble(entry -> entry.getValue() * entry.getKey().compatibilityWith(candidate.getGenre()))
                .sum();
    }
}
