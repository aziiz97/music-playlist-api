package com.musicplaylist.repository;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SongRepository extends JpaRepository<Song, Long> {

    List<Song> findByGenre(Genre genre, Sort sort);

    List<Song> findByArtistIgnoreCase(String artist, Sort sort);

    List<Song> findByGenreAndArtistIgnoreCase(Genre genre, String artist, Sort sort);
}
