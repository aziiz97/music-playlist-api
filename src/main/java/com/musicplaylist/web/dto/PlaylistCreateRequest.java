package com.musicplaylist.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PlaylistCreateRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 1000) String description,
        List<@NotNull Long> songIds) {
}
