package com.musicplaylist.service;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import com.musicplaylist.exception.ResourceNotFoundException;
import com.musicplaylist.repository.SongRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SongService {

    private static final Sort BY_ID = Sort.by("id");

    private final SongRepository songRepository;

    public SongService(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    public List<Song> search(Genre genre, String artist) {
        boolean hasArtist = artist != null && !artist.isBlank();
        if (genre != null && hasArtist) {
            return songRepository.findByGenreAndArtistIgnoreCase(genre, artist.trim(), BY_ID);
        }
        if (genre != null) {
            return songRepository.findByGenre(genre, BY_ID);
        }
        if (hasArtist) {
            return songRepository.findByArtistIgnoreCase(artist.trim(), BY_ID);
        }
        return songRepository.findAll(BY_ID);
    }

    public Song get(Long id) {
        return songRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.song(id));
    }

    /**
     * Loads the songs with the given ids, in the same order as the ids.
     */
    public List<Song> getAllInOrder(List<Long> ids) {
        Map<Long, Song> found = songRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Song::getId, Function.identity()));
        return ids.stream()
                .map(id -> {
                    Song song = found.get(id);
                    if (song == null) {
                        throw ResourceNotFoundException.song(id);
                    }
                    return song;
                })
                .toList();
    }

    @Transactional
    public Song create(Song song) {
        return songRepository.save(song);
    }
}
