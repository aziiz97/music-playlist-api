package com.musicplaylist.export;

import com.musicplaylist.domain.Playlist;
import org.springframework.http.MediaType;

/**
 * Serializes a playlist to a given file format. Each implementation is a Spring bean picked by
 * {@link PlaylistExporterRegistry}, so supporting a new format only requires a new class.
 */
public interface PlaylistExporter {

    /**
     * Format name used in the API, e.g. {@code "m3u"}.
     */
    String format();

    MediaType mediaType();

    String fileExtension();

    String export(Playlist playlist);
}
