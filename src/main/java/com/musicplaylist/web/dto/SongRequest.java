package com.musicplaylist.web.dto;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SongRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 255) String artist,
        @Size(max = 255) String album,
        @NotNull Genre genre,
        @Positive int durationSeconds) {

    public Song toSong() {
        return new Song(title.trim(), artist.trim(), album, genre, durationSeconds);
    }
}
