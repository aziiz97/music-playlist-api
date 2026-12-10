package com.musicplaylist.player;

import com.musicplaylist.shuffle.ShuffleMode;

import java.util.List;

/**
 * Immutable snapshot of the player, safe to hand out to any thread.
 *
 * @param currentIndex zero-based index of the current track in the queue, -1 when nothing is loaded
 * @param shuffle      strategy used to build the queue, null when the playlist order is kept
 */
public record PlayerState(
        PlaybackStatus status,
        Long playlistId,
        String playlistName,
        ShuffleMode shuffle,
        int currentIndex,
        Track currentTrack,
        List<Track> queue) {

    static PlayerState stopped() {
        return new PlayerState(PlaybackStatus.STOPPED, null, null, null, -1, null, List.of());
    }
}
