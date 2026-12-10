package com.musicplaylist.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ReplaceSongsRequest(@NotNull List<@NotNull Long> songIds) {
}
