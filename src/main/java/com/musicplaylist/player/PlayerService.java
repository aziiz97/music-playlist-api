package com.musicplaylist.player;

import com.musicplaylist.domain.Playlist;
import com.musicplaylist.domain.Song;
import com.musicplaylist.service.PlaylistDeletedEvent;
import com.musicplaylist.service.PlaylistService;
import com.musicplaylist.shuffle.ShuffleMode;
import com.musicplaylist.shuffle.ShuffleStrategyRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Service
public class PlayerService {

    private final MusicPlayer player;
    private final PlaylistService playlistService;
    private final ShuffleStrategyRegistry shuffleStrategies;

    public PlayerService(MusicPlayer player, PlaylistService playlistService,
                         ShuffleStrategyRegistry shuffleStrategies) {
        this.player = player;
        this.playlistService = playlistService;
        this.shuffleStrategies = shuffleStrategies;
    }

    /**
     * Loads a playlist in the player and starts playing. When a shuffle mode is given, only the
     * player's queue is shuffled: the saved order of the playlist is left untouched.
     */
    @Transactional(readOnly = true)
    public PlayerState play(Long playlistId, int startIndex, ShuffleMode shuffle) {
        Playlist playlist = playlistService.get(playlistId);
        List<Song> songs = shuffle == null
                ? playlist.getSongs()
                : shuffleStrategies.get(shuffle).shuffle(playlist.getSongs());
        List<Track> tracks = songs.stream().map(Track::of).toList();
        return player.play(playlist.getId(), playlist.getName(), tracks, startIndex, shuffle);
    }

    public PlayerState pause() {
        return player.pause();
    }

    public PlayerState resume() {
        return player.resume();
    }

    public PlayerState next() {
        return player.next();
    }

    public PlayerState previous() {
        return player.previous();
    }

    public PlayerState stop() {
        return player.stop();
    }

    public PlayerState state() {
        return player.state();
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void onPlaylistDeleted(PlaylistDeletedEvent event) {
        player.stopIfPlaying(event.playlistId());
    }
}
