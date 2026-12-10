package com.musicplaylist.domain;

import com.musicplaylist.exception.ConflictException;
import com.musicplaylist.exception.InvalidRequestException;
import com.musicplaylist.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.musicplaylist.TestSongs.song;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlaylistTest {

    private final Song first = song(1, "Queen", Genre.ROCK);
    private final Song second = song(2, "Daft Punk", Genre.ELECTRONIC);
    private final Song third = song(3, "Miles Davis", Genre.JAZZ);

    private Playlist playlist;

    @BeforeEach
    void setUp() {
        playlist = new Playlist("Road trip", null);
        playlist.replaceSongs(List.of(first, second));
    }

    @Test
    void appendsSongWhenNoPositionIsGiven() {
        playlist.addSong(third, null);

        assertThat(playlist.getSongs()).containsExactly(first, second, third);
    }

    @Test
    void insertsSongAtGivenPosition() {
        playlist.addSong(third, 0);

        assertThat(playlist.getSongs()).containsExactly(third, first, second);
    }

    @Test
    void rejectsDuplicateSong() {
        assertThatThrownBy(() -> playlist.addSong(song(1, "Queen", Genre.ROCK), null))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void rejectsPositionOutOfBounds() {
        assertThatThrownBy(() -> playlist.addSong(third, 3))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void removesSong() {
        playlist.removeSong(1L);

        assertThat(playlist.getSongs()).containsExactly(second);
    }

    @Test
    void failsToRemoveSongThatIsNotInPlaylist() {
        assertThatThrownBy(() -> playlist.removeSong(42L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void movesSong() {
        playlist.addSong(third, null);

        playlist.moveSong(2, 0);

        assertThat(playlist.getSongs()).containsExactly(third, first, second);
    }

    @Test
    void rejectsReplacementWithDuplicates() {
        assertThatThrownBy(() -> playlist.replaceSongs(List.of(first, third, first)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void computesTotalDuration() {
        assertThat(playlist.getTotalDurationSeconds()).isEqualTo(400);
    }

    @Test
    void exposesReadOnlySongs() {
        assertThatThrownBy(() -> playlist.getSongs().add(third))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
