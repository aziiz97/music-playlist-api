package com.musicplaylist.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.util.Locale;

@Entity
@Table(name = "songs", indexes = {
        @Index(name = "idx_songs_genre", columnList = "genre, id"),
        @Index(name = "idx_songs_artist_key", columnList = "artist_key")})
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String artist;

    /**
     * The artist name normalized by {@link #normalizeArtist(String)}. It is stored so that searching by
     * artist regardless of case can use an index, which a {@code lower(artist)} condition could not.
     */
    @Column(name = "artist_key", nullable = false)
    private String artistKey;

    private String album;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Genre genre;

    @Column(nullable = false)
    private int durationSeconds;

    protected Song() {
    }

    public Song(String title, String artist, String album, Genre genre, int durationSeconds) {
        this.title = title;
        this.artist = artist;
        this.artistKey = normalizeArtist(artist);
        this.album = album;
        this.genre = genre;
        this.durationSeconds = durationSeconds;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getAlbum() {
        return album;
    }

    public Genre getGenre() {
        return genre;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    /**
     * Normalized artist name, used to compare artists regardless of case or surrounding spaces.
     */
    public String artistKey() {
        return artistKey;
    }

    public static String normalizeArtist(String artist) {
        return artist.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Song other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Song{id=%d, title='%s', artist='%s', genre=%s}".formatted(id, title, artist, genre);
    }
}
