package com.musicplaylist.workflow;

import com.musicplaylist.shuffle.ShuffleMode;

import java.util.List;

public record QuickPlayCommand(
        String name,
        String description,
        List<Long> seedSongIds,
        int recommendationCount,
        ShuffleMode shuffle) {
}
