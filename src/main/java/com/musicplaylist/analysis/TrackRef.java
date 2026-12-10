package com.musicplaylist.analysis;

import com.musicplaylist.domain.Song;

public record TrackRef(Long id, String title, String artist) {

    static TrackRef of(Song song) {
        return new TrackRef(song.getId(), song.getTitle(), song.getArtist());
    }
}
