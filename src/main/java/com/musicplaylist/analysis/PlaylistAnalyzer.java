package com.musicplaylist.analysis;

import com.musicplaylist.domain.Song;

import java.util.List;

/**
 * Computes one metric about a playlist. Every analyzer bean is run by {@link PlaylistAnalysisService}
 * and its result is published under {@link #name()}, so a new metric is just a new class.
 */
public interface PlaylistAnalyzer<T> {

    String name();

    T analyze(List<Song> songs);
}
