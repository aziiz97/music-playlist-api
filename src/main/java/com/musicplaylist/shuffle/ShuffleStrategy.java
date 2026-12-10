package com.musicplaylist.shuffle;

import com.musicplaylist.domain.Song;

import java.util.List;

/**
 * A way of reordering the songs of a playlist. Implementations are Spring beans and are picked
 * at runtime through {@link ShuffleStrategyRegistry}, so adding an algorithm only requires a new class.
 */
public interface ShuffleStrategy {

    ShuffleMode mode();

    /**
     * Returns a new list containing the same songs in a different order. The input is never modified.
     */
    List<Song> shuffle(List<Song> songs);
}
