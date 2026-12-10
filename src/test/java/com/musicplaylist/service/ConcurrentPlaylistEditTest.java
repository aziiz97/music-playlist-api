package com.musicplaylist.service;

import com.musicplaylist.domain.Song;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Not transactional: each edit must really commit for the conflict to happen.
 */
@SpringBootTest
class ConcurrentPlaylistEditTest {

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private Long playlistId;

    @AfterEach
    void deletePlaylist() {
        if (playlistId != null) {
            playlistService.delete(playlistId);
        }
    }

    @Test
    void theLastOfTwoConcurrentEditsIsRejectedInsteadOfBreakingThePlaylist() throws Exception {
        playlistId = playlistService.create("Concurrent edits", null, List.of(1L, 2L)).getId();
        CountDownLatch firstEditMade = new CountDownLatch(1);
        CountDownLatch secondEditCommitted = new CountDownLatch(1);

        // First request: loads the playlist and adds song 3, but only commits after the second request
        CompletableFuture<Void> firstEdit = CompletableFuture.runAsync(() ->
                transactionTemplate.executeWithoutResult(status -> {
                    playlistService.addSong(playlistId, 3L, null);
                    firstEditMade.countDown();
                    await(secondEditCommitted);
                }));

        // Second request: starts from the same state, adds song 4 and commits first
        await(firstEditMade);
        playlistService.addSong(playlistId, 4L, null);
        secondEditCommitted.countDown();

        assertThatThrownBy(() -> firstEdit.get(10, TimeUnit.SECONDS))
                .hasCauseInstanceOf(OptimisticLockingFailureException.class);
        assertThat(playlistService.get(playlistId).getSongs())
                .extracting(Song::getId)
                .containsExactly(1L, 2L, 4L);
    }

    private static void await(CountDownLatch latch) {
        try {
            assertThat(latch.await(10, TimeUnit.SECONDS)).isTrue();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
