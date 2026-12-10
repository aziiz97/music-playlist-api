package com.musicplaylist.web.dto;

import com.musicplaylist.domain.Playlist;

import java.time.Instant;
import java.util.List;

public record PlaylistResponse(
        Long id,
        String name,
        String description,
        int songCount,
        int totalDurationSeconds,
        Instant createdAt,
        Instant updatedAt,
        List<SongResponse> songs) {

    public static PlaylistResponse from(Playlist playlist) {
        return new PlaylistResponse(
                playlist.getId(),
                playlist.getName(),
                playlist.getDescription(),
                playlist.getSongs().size(),
                playlist.getTotalDurationSeconds(),
                playlist.getCreatedAt(),
                playlist.getUpdatedAt(),
                playlist.getSongs().stream().map(SongResponse::from).toList());
    }
}
