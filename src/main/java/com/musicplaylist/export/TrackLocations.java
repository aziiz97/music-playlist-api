package com.musicplaylist.export;

import com.musicplaylist.domain.Song;

/**
 * Songs have no physical file, so exports that need a location use a conventional
 * {@code Artist/Album/Title.mp3} relative path.
 */
final class TrackLocations {

    private TrackLocations() {
    }

    static String of(Song song) {
        String album = song.getAlbum() == null || song.getAlbum().isBlank() ? "Unknown Album" : song.getAlbum();
        return sanitize(song.getArtist()) + "/" + sanitize(album) + "/" + sanitize(song.getTitle()) + ".mp3";
    }

    private static String sanitize(String value) {
        return value.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
    }
}
