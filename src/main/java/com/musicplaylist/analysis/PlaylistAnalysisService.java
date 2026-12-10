package com.musicplaylist.analysis;

import com.musicplaylist.domain.Playlist;
import com.musicplaylist.domain.Song;
import com.musicplaylist.service.PlaylistService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PlaylistAnalysisService {

    private final PlaylistService playlistService;
    private final List<PlaylistAnalyzer<?>> analyzers;

    public PlaylistAnalysisService(PlaylistService playlistService, List<PlaylistAnalyzer<?>> analyzers) {
        this.playlistService = playlistService;
        this.analyzers = List.copyOf(analyzers);
    }

    public PlaylistAnalysis analyze(Long playlistId) {
        Playlist playlist = playlistService.get(playlistId);
        List<Song> songs = playlist.getSongs();
        Map<String, Object> metrics = new LinkedHashMap<>();
        for (PlaylistAnalyzer<?> analyzer : analyzers) {
            metrics.put(analyzer.name(), analyzer.analyze(songs));
        }
        return new PlaylistAnalysis(playlist.getId(), playlist.getName(), songs.size(), metrics);
    }
}
