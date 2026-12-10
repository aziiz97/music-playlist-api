package com.musicplaylist.export;

import org.springframework.http.MediaType;

public record ExportedPlaylist(String fileName, MediaType mediaType, String content) {
}
