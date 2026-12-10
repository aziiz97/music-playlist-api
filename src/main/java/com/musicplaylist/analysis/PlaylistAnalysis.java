package com.musicplaylist.analysis;

import java.util.Map;

public record PlaylistAnalysis(Long playlistId, String playlistName, int songCount, Map<String, Object> metrics) {
}
