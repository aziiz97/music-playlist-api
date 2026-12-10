package com.musicplaylist.domain;

import com.musicplaylist.exception.ConflictException;
import com.musicplaylist.exception.InvalidRequestException;
import com.musicplaylist.exception.ResourceNotFoundException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "playlists")
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * Optimistic locking: incremented on every change. When two transactions modify the same playlist at
     * the same time, the one that commits last fails instead of overwriting the other one's changes.
     */
    @Version
    private Long version;

    @ManyToMany
    @JoinTable(
            name = "playlist_songs",
            joinColumns = @JoinColumn(name = "playlist_id"),
            inverseJoinColumns = @JoinColumn(name = "song_id"))
    @OrderColumn(name = "position")
    private List<Song> songs = new ArrayList<>();

    protected Playlist() {
    }

    public Playlist(String name, String description) {
        this.name = name;
        this.description = description;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    public void updateDetails(String name, String description) {
        this.name = name;
        this.description = description;
        touch();
    }

    public boolean contains(Song song) {
        return songs.stream().anyMatch(s -> Objects.equals(s.getId(), song.getId()));
    }

    /**
     * Inserts a song at the given position, or appends it when position is null.
     */
    public void addSong(Song song, Integer position) {
        if (contains(song)) {
            throw new ConflictException("Song %d is already in playlist %d".formatted(song.getId(), id));
        }
        int index = position == null ? songs.size() : position;
        if (index < 0 || index > songs.size()) {
            throw new InvalidRequestException("Position must be between 0 and %d".formatted(songs.size()));
        }
        songs.add(index, song);
        touch();
    }

    public void removeSong(Long songId) {
        boolean removed = songs.removeIf(song -> song.getId().equals(songId));
        if (!removed) {
            throw new ResourceNotFoundException("Song %d is not in playlist %d".formatted(songId, id));
        }
        touch();
    }

    public void moveSong(int from, int to) {
        checkIndex(from, "from");
        checkIndex(to, "to");
        songs.add(to, songs.remove(from));
        touch();
    }

    /**
     * Replaces the whole content of the playlist, keeping the given order.
     */
    public void replaceSongs(List<Song> newSongs) {
        Set<Long> ids = new HashSet<>();
        for (Song song : newSongs) {
            if (!ids.add(song.getId())) {
                throw new ConflictException("Song %d appears more than once".formatted(song.getId()));
            }
        }
        songs.clear();
        songs.addAll(newSongs);
        touch();
    }

    private void checkIndex(int index, String name) {
        if (index < 0 || index >= songs.size()) {
            throw new InvalidRequestException("'%s' must be between 0 and %d".formatted(name, songs.size() - 1));
        }
    }

    private void touch() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public List<Song> getSongs() {
        return Collections.unmodifiableList(songs);
    }

    public int getTotalDurationSeconds() {
        return songs.stream().mapToInt(Song::getDurationSeconds).sum();
    }
}
