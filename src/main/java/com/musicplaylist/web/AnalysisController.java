package com.musicplaylist.web;

import com.musicplaylist.analysis.PlaylistAnalysis;
import com.musicplaylist.analysis.PlaylistAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Analysis")
public class AnalysisController {

    private final PlaylistAnalysisService analysisService;

    public AnalysisController(PlaylistAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @GetMapping("/api/playlists/{id}/analysis")
    @Operation(summary = "Duration, genre distribution and artist diversity of a playlist")
    public PlaylistAnalysis analyze(@PathVariable Long id) {
        return analysisService.analyze(id);
    }
}
