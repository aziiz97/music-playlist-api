package com.musicplaylist.workflow;

import com.musicplaylist.domain.Playlist;
import com.musicplaylist.domain.Song;
import com.musicplaylist.player.PlayerState;

import java.util.List;

public record QuickPlayResult(Playlist playlist, List<Song> recommendedSongs, PlayerState player) {
}
