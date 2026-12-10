package com.musicplaylist.recommendation;

import com.musicplaylist.domain.Song;
import org.springframework.stereotype.Component;

/**
 * Favours songs by artists the playlist already contains.
 */
@Component
public class ArtistAffinityScorer implements SongScorer {

    @Override
    public double weight() {
        return 0.25;
    }

    @Override
    public double score(PlaylistProfile profile, Song candidate) {
        return profile.artistCounts().containsKey(candidate.artistKey()) ? 1.0 : 0.0;
    }
}
