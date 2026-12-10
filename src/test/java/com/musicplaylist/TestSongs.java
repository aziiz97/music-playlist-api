package com.musicplaylist;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import org.springframework.test.util.ReflectionTestUtils;

public final class TestSongs {

    private TestSongs() {
    }

    public static Song song(long id, String artist, Genre genre) {
        return song(id, "Song " + id, artist, genre, 200);
    }

    public static Song song(long id, String title, String artist, Genre genre, int durationSeconds) {
        Song song = new Song(title, artist, "Album " + id, genre, durationSeconds);
        ReflectionTestUtils.setField(song, "id", id);
        return song;
    }
}
