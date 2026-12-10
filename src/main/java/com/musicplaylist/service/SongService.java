package com.musicplaylist.service;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import com.musicplaylist.exception.ResourceNotFoundException;
import com.musicplaylist.repository.SongRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SongService {

    private final SongRepository songRepository;

    public SongService(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    public Page<Song> search(Genre genre, String artist, Pageable pageable) {
        String artistKey = artist == null || artist.isBlank() ? null : Song.normalizeArtist(artist);
        if (genre != null && artistKey != null) {
            return songRepository.findByGenreAndArtistKey(genre, artistKey, pageable);
        }
        if (genre != null) {
            return songRepository.findByGenre(genre, pageable);
        }
        if (artistKey != null) {
            return songRepository.findByArtistKey(artistKey, pageable);
        }
        return songRepository.findAll(pageable);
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
