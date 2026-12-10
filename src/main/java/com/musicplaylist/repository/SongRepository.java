package com.musicplaylist.repository;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SongRepository extends JpaRepository<Song, Long> {

    Page<Song> findByGenre(Genre genre, Pageable pageable);

    Page<Song> findByArtistKey(String artistKey, Pageable pageable);

    Page<Song> findByGenreAndArtistKey(Genre genre, String artistKey, Pageable pageable);

    /**
     * The first songs of a genre, by id, leaving out {@code excludedIds}.
     */
    @Query("""
            select s from Song s
            where s.genre = :genre and s.id not in :excludedIds
            order by s.id
            """)
    List<Song> findFirstOfGenre(@Param("genre") Genre genre,
                                @Param("excludedIds") Collection<Long> excludedIds,
                                Limit limit);

    /**
     * The first songs of a genre by one of the given artists, by id, leaving out {@code excludedIds}.
     */
    @Query("""
            select s from Song s
            where s.genre = :genre and s.artistKey in :artistKeys and s.id not in :excludedIds
            order by s.id
            """)
    List<Song> findFirstOfGenreByArtists(@Param("genre") Genre genre,
                                         @Param("artistKeys") Collection<String> artistKeys,
                                         @Param("excludedIds") Collection<Long> excludedIds,
                                         Limit limit);

    /**
     * The first songs by one of the given artists whose genre is not one of {@code genres}, by id, leaving
     * out {@code excludedIds}.
     */
    @Query("""
            select s from Song s
            where s.genre not in :genres and s.artistKey in :artistKeys and s.id not in :excludedIds
            order by s.id
            """)
    List<Song> findFirstByArtistsOutsideGenres(@Param("artistKeys") Collection<String> artistKeys,
                                               @Param("genres") Collection<Genre> genres,
                                               @Param("excludedIds") Collection<Long> excludedIds,
                                               Limit limit);
}
