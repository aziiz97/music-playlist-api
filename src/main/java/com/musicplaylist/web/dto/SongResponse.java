package com.musicplaylist.web.dto;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;

public record SongResponse(
        Long id,
        String title,
        String artist,
        String album,
        Genre genre,
        int durationSeconds) {

    public static SongResponse from(Song song) {
        return new SongResponse(
                song.getId(),
                song.getTitle(),
                song.getArtist(),
                song.getAlbum(),
                song.getGenre(),
                song.getDurationSeconds());
    }
}
