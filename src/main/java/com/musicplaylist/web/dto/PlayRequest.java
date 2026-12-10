package com.musicplaylist.web.dto;

import com.musicplaylist.shuffle.ShuffleMode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * @param startIndex zero-based index of the first track to play, 0 when omitted
 * @param shuffle    optional strategy applied to the player's queue only
 */
public record PlayRequest(
        @NotNull Long playlistId,
        @PositiveOrZero Integer startIndex,
        ShuffleMode shuffle) {

    public int startIndexOrDefault() {
        return startIndex == null ? 0 : startIndex;
    }
}
