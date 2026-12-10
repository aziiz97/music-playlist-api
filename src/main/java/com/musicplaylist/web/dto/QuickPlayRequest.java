package com.musicplaylist.web.dto;

import com.musicplaylist.shuffle.ShuffleMode;
import com.musicplaylist.workflow.QuickPlayCommand;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * @param recommendations number of recommended songs to add after the seeds, 5 when omitted
 * @param shuffle         optional strategy used to reorder the final playlist
 */
public record QuickPlayRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 1000) String description,
        @NotEmpty List<@NotNull Long> seedSongIds,
        @Min(0) @Max(20) Integer recommendations,
        ShuffleMode shuffle) {

    private static final int DEFAULT_RECOMMENDATIONS = 5;

    public QuickPlayCommand toCommand() {
        int count = recommendations == null ? DEFAULT_RECOMMENDATIONS : recommendations;
        return new QuickPlayCommand(name, description, seedSongIds, count, shuffle);
    }
}
