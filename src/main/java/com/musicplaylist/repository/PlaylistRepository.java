package com.musicplaylist.repository;

import com.musicplaylist.domain.Playlist;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {

    @EntityGraph(attributePaths = "songs")
    Optional<Playlist> findWithSongsById(Long id);

    @EntityGraph(attributePaths = "songs")
    List<Playlist> findAllByOrderByIdAsc();
}
