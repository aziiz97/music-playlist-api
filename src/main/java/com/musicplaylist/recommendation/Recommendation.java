package com.musicplaylist.recommendation;

import com.musicplaylist.domain.Song;

public record Recommendation(Song song, double score) {
}
