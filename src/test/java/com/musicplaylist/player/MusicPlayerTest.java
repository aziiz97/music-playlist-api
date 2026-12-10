package com.musicplaylist.player;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.exception.ConflictException;
import com.musicplaylist.exception.InvalidRequestException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MusicPlayerTest {

    private final MusicPlayer player = new MusicPlayer();

    @Test
    void startsStopped() {
        PlayerState state = player.state();

        assertThat(state.status()).isEqualTo(PlaybackStatus.STOPPED);
        assertThat(state.currentTrack()).isNull();
        assertThat(state.queue()).isEmpty();
    }

    @Test
    void playsFromTheGivenIndex() {
        PlayerState state = player.play(1L, "Mix", tracks(3), 1, null);

        assertThat(state.status()).isEqualTo(PlaybackStatus.PLAYING);
        assertThat(state.playlistName()).isEqualTo("Mix");
        assertThat(state.currentIndex()).isEqualTo(1);
        assertThat(state.currentTrack().songId()).isEqualTo(2L);
    }

    @Test
    void pausesAndResumes() {
        player.play(1L, "Mix", tracks(3), 0, null);

        assertThat(player.pause().status()).isEqualTo(PlaybackStatus.PAUSED);
        assertThat(player.resume().status()).isEqualTo(PlaybackStatus.PLAYING);
    }

    @Test
    void rejectsInvalidTransitions() {
        assertThatThrownBy(player::pause).isInstanceOf(ConflictException.class);
        assertThatThrownBy(player::next).isInstanceOf(ConflictException.class);

        player.play(1L, "Mix", tracks(3), 0, null);

        assertThatThrownBy(player::resume).isInstanceOf(ConflictException.class);
    }

    @Test
    void movesThroughTheQueue() {
        player.play(1L, "Mix", tracks(3), 0, null);

        player.next();
        PlayerState last = player.next();

        assertThat(last.currentTrack().songId()).isEqualTo(3L);
        assertThatThrownBy(player::next)
                .isInstanceOf(ConflictException.class)
                .hasMessage("Already at the last track");
        assertThat(player.previous().currentIndex()).isEqualTo(1);
    }

    @Test
    void previousOnFirstTrackRestartsIt() {
        player.play(1L, "Mix", tracks(3), 0, null);

        assertThat(player.previous().currentIndex()).isZero();
    }

    @Test
    void skippingWhilePausedResumesPlayback() {
        player.play(1L, "Mix", tracks(3), 0, null);
        player.pause();

        assertThat(player.next().status()).isEqualTo(PlaybackStatus.PLAYING);
    }

    @Test
    void rejectsEmptyPlaylistAndInvalidStartIndex() {
        assertThatThrownBy(() -> player.play(1L, "Empty", List.of(), 0, null))
                .isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> player.play(1L, "Mix", tracks(3), 3, null))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void stopsOnlyWhenTheGivenPlaylistIsLoaded() {
        player.play(1L, "Mix", tracks(3), 0, null);

        assertThat(player.stopIfPlaying(2L).status()).isEqualTo(PlaybackStatus.PLAYING);
        assertThat(player.stopIfPlaying(1L).status()).isEqualTo(PlaybackStatus.STOPPED);
    }

    @Test
    void exposesImmutableSnapshots() {
        List<Track> tracks = new ArrayList<>(tracks(3));
        PlayerState state = player.play(1L, "Mix", tracks, 0, null);
        tracks.clear();

        assertThat(state.queue()).hasSize(3);
        assertThatThrownBy(() -> state.queue().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void doesNotLoseConcurrentSkips() throws Exception {
        int threads = 8;
        int skipsPerThread = 250;
        player.play(1L, "Long mix", tracks(threads * skipsPerThread + 1), 0, null);

        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> results = new ArrayList<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {
            for (int t = 0; t < threads; t++) {
                results.add(executor.submit(() -> {
                    start.await();
                    for (int i = 0; i < skipsPerThread; i++) {
                        player.next();
                    }
                    return null;
                }));
            }
            start.countDown();
            for (Future<?> result : results) {
                result.get();
            }
        }

        PlayerState state = player.state();
        assertThat(state.currentIndex()).isEqualTo(threads * skipsPerThread);
        assertThat(state.currentTrack()).isEqualTo(state.queue().get(state.currentIndex()));
    }

    private static List<Track> tracks(int count) {
        return LongStream.rangeClosed(1, count)
                .mapToObj(id -> new Track(id, "Song " + id, "Artist " + id, Genre.POP, 180))
                .toList();
    }
}
