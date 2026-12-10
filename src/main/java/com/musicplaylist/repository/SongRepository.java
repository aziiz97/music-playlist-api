package com.musicplaylist.repository;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SongRepository extends JpaRepository<Song, Long> {

    Page<Song> findByGenre(Genre genre, Pageable pageable);

    Page<Song> findByArtistIgnoreCase(String artist, Pageable pageable);

    Page<Song> findByGenreAndArtistIgnoreCase(Genre genre, String artist, Pageable pageable);

    /**
     * Songs that can be recommended for a playlist: not already in it, and either of a compatible genre
     * or by an artist it already contains. The filtering is done by the database, so the catalog is never
     * loaded in memory as a whole.
     */
    @Query("""
            select s from Song s
            where s.id not in :excludedIds
              and (s.genre in :genres or lower(trim(s.artist)) in :artistKeys)
            """)
    List<Song> findRecommendationCandidates(@Param("excludedIds") Collection<Long> excludedIds,
                                            @Param("genres") Collection<Genre> genres,
                                            @Param("artistKeys") Collection<String> artistKeys);
}
