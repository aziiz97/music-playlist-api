package com.musicplaylist.web.dto;

import com.musicplaylist.player.PlayerState;
import com.musicplaylist.workflow.QuickPlayResult;

import java.util.List;

public record QuickPlayResponse(PlaylistResponse playlist, List<SongResponse> recommendedSongs, PlayerState player) {

    public static QuickPlayResponse from(QuickPlayResult result) {
        return new QuickPlayResponse(
                PlaylistResponse.from(result.playlist()),
                result.recommendedSongs().stream().map(SongResponse::from).toList(),
                result.player());
    }
}
