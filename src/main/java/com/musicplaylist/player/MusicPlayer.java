package com.musicplaylist.player;

import com.musicplaylist.exception.ConflictException;
import com.musicplaylist.exception.InvalidRequestException;
import com.musicplaylist.shuffle.ShuffleMode;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * The single music player of the application.
 * <p>
 * It is a Spring singleton bean rather than a hand-written {@code getInstance()} singleton: the container
 * guarantees one instance while keeping it injectable and testable. All state lives in this class and is
 * only read or written while holding {@link #lock}, so every operation is atomic (no lost update when two
 * requests call {@code next()} at the same time) and callers only ever see consistent, immutable
 * {@link PlayerState} snapshots.
 */
@Component
public class MusicPlayer {

    private final ReentrantLock lock = new ReentrantLock();

    private PlayerState state = PlayerState.stopped();

    public PlayerState play(Long playlistId, String playlistName, List<Track> tracks, int startIndex,
                            ShuffleMode shuffle) {
        if (tracks.isEmpty()) {
            throw new ConflictException("Cannot play an empty playlist");
        }
        if (startIndex < 0 || startIndex >= tracks.size()) {
            throw new InvalidRequestException("Start index must be between 0 and %d".formatted(tracks.size() - 1));
        }
        List<Track> queue = List.copyOf(tracks);
        return update(() -> new PlayerState(PlaybackStatus.PLAYING, playlistId, playlistName, shuffle,
                startIndex, queue.get(startIndex), queue));
    }

    public PlayerState pause() {
        return update(() -> {
            if (state.status() != PlaybackStatus.PLAYING) {
                throw new ConflictException("Cannot pause: the player is " + state.status());
            }
            return withStatus(PlaybackStatus.PAUSED);
        });
    }

    public PlayerState resume() {
        return update(() -> {
            if (state.status() != PlaybackStatus.PAUSED) {
                throw new ConflictException("Cannot resume: the player is " + state.status());
            }
            return withStatus(PlaybackStatus.PLAYING);
        });
    }

    public PlayerState next() {
        return update(() -> {
            requireLoaded();
            if (state.currentIndex() >= state.queue().size() - 1) {
                throw new ConflictException("Already at the last track");
            }
            return moveTo(state.currentIndex() + 1);
        });
    }

    /**
     * Goes back one track; on the first track, restarts it.
     */
    public PlayerState previous() {
        return update(() -> {
            requireLoaded();
            return moveTo(Math.max(0, state.currentIndex() - 1));
        });
    }

    public PlayerState stop() {
        return update(PlayerState::stopped);
    }

    /**
     * Stops playback only if the given playlist is the one loaded, e.g. after it was deleted.
     */
    public PlayerState stopIfPlaying(Long playlistId) {
        return update(() -> Objects.equals(state.playlistId(), playlistId) ? PlayerState.stopped() : state);
    }

    public PlayerState state() {
        lock.lock();
        try {
            return state;
        } finally {
            lock.unlock();
        }
    }

    private PlayerState update(Supplier<PlayerState> transition) {
        lock.lock();
        try {
            state = transition.get();
            return state;
        } finally {
            lock.unlock();
        }
    }

    private void requireLoaded() {
        if (state.status() == PlaybackStatus.STOPPED) {
            throw new ConflictException("No playlist is loaded");
        }
    }

    private PlayerState moveTo(int index) {
        return new PlayerState(PlaybackStatus.PLAYING, state.playlistId(), state.playlistName(), state.shuffle(),
                index, state.queue().get(index), state.queue());
    }

    private PlayerState withStatus(PlaybackStatus status) {
        return new PlayerState(status, state.playlistId(), state.playlistName(), state.shuffle(),
                state.currentIndex(), state.currentTrack(), state.queue());
    }
}
