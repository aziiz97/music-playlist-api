package com.musicplaylist.service;

import com.musicplaylist.domain.Playlist;
import com.musicplaylist.exception.ResourceNotFoundException;
import com.musicplaylist.repository.PlaylistRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final SongService songService;
    private final ApplicationEventPublisher events;

    public PlaylistService(PlaylistRepository playlistRepository,
                           SongService songService,
                           ApplicationEventPublisher events) {
        this.playlistRepository = playlistRepository;
        this.songService = songService;
        this.events = events;
    }

    public Playlist create(String name, String description, List<Long> songIds) {
        Playlist playlist = new Playlist(name, description);
        if (songIds != null && !songIds.isEmpty()) {
            playlist.replaceSongs(songService.getAllInOrder(songIds));
        }
        return playlistRepository.save(playlist);
    }

    @Transactional(readOnly = true)
    public List<Playlist> findAll() {
        return playlistRepository.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public Playlist get(Long id) {
        return playlistRepository.findWithSongsById(id)
                .orElseThrow(() -> ResourceNotFoundException.playlist(id));
    }

    public Playlist update(Long id, String name, String description) {
        Playlist playlist = get(id);
        playlist.updateDetails(name, description);
        return playlist;
    }

    public void delete(Long id) {
        if (!playlistRepository.existsById(id)) {
            throw ResourceNotFoundException.playlist(id);
        }
        playlistRepository.deleteById(id);
        events.publishEvent(new PlaylistDeletedEvent(id));
    }

    public Playlist addSong(Long playlistId, Long songId, Integer position) {
        Playlist playlist = get(playlistId);
        playlist.addSong(songService.get(songId), position);
        return playlist;
    }

    public Playlist addSongs(Long playlistId, List<Long> songIds) {
        Playlist playlist = get(playlistId);
        songService.getAllInOrder(songIds).forEach(song -> playlist.addSong(song, null));
        return playlist;
    }

    public Playlist removeSong(Long playlistId, Long songId) {
        Playlist playlist = get(playlistId);
        playlist.removeSong(songId);
        return playlist;
    }

    public Playlist moveSong(Long playlistId, int from, int to) {
        Playlist playlist = get(playlistId);
        playlist.moveSong(from, to);
        return playlist;
    }

    public Playlist replaceSongs(Long playlistId, List<Long> songIds) {
        Playlist playlist = get(playlistId);
        playlist.replaceSongs(songService.getAllInOrder(songIds));
        return playlist;
    }
}
