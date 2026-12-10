package com.musicplaylist.web.dto;

import com.musicplaylist.domain.Playlist;

import java.time.Instant;

public record PlaylistSummaryResponse(
        Long id,
        String name,
        String description,
        int songCount,
        int totalDurationSeconds,
        Instant createdAt,
        Instant updatedAt) {

    public static PlaylistSummaryResponse from(Playlist playlist) {
        return new PlaylistSummaryResponse(
                playlist.getId(),
                playlist.getName(),
                playlist.getDescription(),
                playlist.getSongs().size(),
                playlist.getTotalDurationSeconds(),
                playlist.getCreatedAt(),
                playlist.getUpdatedAt());
    }
}
