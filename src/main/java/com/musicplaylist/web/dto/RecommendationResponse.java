package com.musicplaylist.web.dto;

import com.musicplaylist.recommendation.Recommendation;

public record RecommendationResponse(SongResponse song, double score) {

    public static RecommendationResponse from(Recommendation recommendation) {
        return new RecommendationResponse(SongResponse.from(recommendation.song()), recommendation.score());
    }
}
