package com.musicplaylist.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException playlist(Long id) {
        return new ResourceNotFoundException("Playlist %d not found".formatted(id));
    }

    public static ResourceNotFoundException song(Long id) {
        return new ResourceNotFoundException("Song %d not found".formatted(id));
    }
}
