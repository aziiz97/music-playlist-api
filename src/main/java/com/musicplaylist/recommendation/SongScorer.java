package com.musicplaylist.recommendation;

import com.musicplaylist.domain.Song;

/**
 * One criterion used to rank candidate songs. The final score is the weighted average of all scorers,
 * so a new criterion can be added as a new bean without touching the engine.
 */
public interface SongScorer {

    double weight();

    /**
     * @return a score between 0 (no match) and 1 (perfect match)
     */
    double score(PlaylistProfile profile, Song candidate);
}
