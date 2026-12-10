package com.musicplaylist.web;

import com.musicplaylist.recommendation.RecommendationService;
import com.musicplaylist.web.dto.RecommendationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/api/playlists/{id}/recommendations")
    @Operation(summary = "Suggest catalog songs that fit the playlist, best match first")
    public List<RecommendationResponse> recommend(@PathVariable Long id,
                                                  @RequestParam(defaultValue = "5") @Min(1) @Max(50) int limit) {
        return recommendationService.recommendForPlaylist(id, limit).stream()
                .map(RecommendationResponse::from)
                .toList();
    }
}
