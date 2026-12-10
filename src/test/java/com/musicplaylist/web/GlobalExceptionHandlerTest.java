package com.musicplaylist.web;

import com.musicplaylist.domain.Playlist;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void concurrentModificationIsAConflict() {
        ProblemDetail problem = handler.handleConcurrentModification(
                new ObjectOptimisticLockingFailureException(Playlist.class, 1L));

        assertThat(problem.getStatus()).isEqualTo(409);
        assertThat(problem.getTitle()).isEqualTo("Concurrent modification");
        assertThat(problem.getDetail()).contains("Reload it and try again");
    }
}
