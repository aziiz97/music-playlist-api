package com.musicplaylist.web.dto;

import com.musicplaylist.repository.PlaylistSummary;

import java.time.Instant;

public record PlaylistSummaryResponse(
        Long id,
        String name,
        String description,
        long songCount,
        long totalDurationSeconds,
        Instant createdAt,
        Instant updatedAt) {

    public static PlaylistSummaryResponse from(PlaylistSummary summary) {
        return new PlaylistSummaryResponse(
                summary.id(),
                summary.name(),
                summary.description(),
                summary.songCount(),
                summary.totalDurationSeconds(),
                summary.createdAt(),
                summary.updatedAt());
    }
}
