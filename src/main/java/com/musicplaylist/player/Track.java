package com.musicplaylist.player;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;

/**
 * Immutable copy of a song held by the player, so playback does not depend on JPA entities.
 */
public record Track(Long songId, String title, String artist, Genre genre, int durationSeconds) {

    public static Track of(Song song) {
        return new Track(song.getId(), song.getTitle(), song.getArtist(), song.getGenre(), song.getDurationSeconds());
    }
}
