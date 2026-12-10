package com.musicplaylist.shuffle;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

public enum ShuffleMode {
    RANDOM,
    SMART,
    GENRE_BALANCED;

    /**
     * Lenient parsing: accepts "smart", "SMART", "genre-balanced", "genre_balanced"...
     */
    @JsonCreator
    public static ShuffleMode fromValue(String value) {
        if (value == null) {
            return null;
        }
        return valueOf(value.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
    }
}
