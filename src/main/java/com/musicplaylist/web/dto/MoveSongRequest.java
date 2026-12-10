package com.musicplaylist.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record MoveSongRequest(
        @NotNull @PositiveOrZero Integer from,
        @NotNull @PositiveOrZero Integer to) {
}
