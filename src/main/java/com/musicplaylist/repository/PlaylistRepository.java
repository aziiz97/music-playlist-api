package com.musicplaylist.repository;

import com.musicplaylist.domain.Playlist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {

    @EntityGraph(attributePaths = "songs")
    Optional<Playlist> findWithSongsById(Long id);

    @Query(value = """
            select new com.musicplaylist.repository.PlaylistSummary(
                p.id, p.name, p.description, count(s), coalesce(sum(s.durationSeconds), 0L), p.createdAt, p.updatedAt)
            from Playlist p
            left join p.songs s
            group by p.id, p.name, p.description, p.createdAt, p.updatedAt
            """,
            countQuery = "select count(p) from Playlist p")
    Page<PlaylistSummary> findSummaries(Pageable pageable);
}
