package com.musicplaylist.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * @param position zero-based position where the song is inserted; appended at the end when omitted
 */
public record AddSongRequest(
        @NotNull Long songId,
        @PositiveOrZero Integer position) {
}
