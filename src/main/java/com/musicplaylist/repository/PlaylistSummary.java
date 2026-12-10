package com.musicplaylist.repository;

import java.time.Instant;

/**
 * Read-only view of a playlist with aggregated figures, computed by the database without loading the songs.
 */
public record PlaylistSummary(
        Long id,
        String name,
        String description,
        Long songCount,
        Long totalDurationSeconds,
        Instant createdAt,
        Instant updatedAt) {
}
