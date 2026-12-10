package com.musicplaylist.export;

import com.musicplaylist.domain.Playlist;
import com.musicplaylist.service.PlaylistService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class PlaylistExportService {

    private final PlaylistService playlistService;
    private final PlaylistExporterRegistry exporters;

    public PlaylistExportService(PlaylistService playlistService, PlaylistExporterRegistry exporters) {
        this.playlistService = playlistService;
        this.exporters = exporters;
    }

    public ExportedPlaylist export(Long playlistId, String format) {
        PlaylistExporter exporter = exporters.get(format);
        Playlist playlist = playlistService.get(playlistId);
        String fileName = baseName(playlist) + "." + exporter.fileExtension();
        return new ExportedPlaylist(fileName, exporter.mediaType(), exporter.export(playlist));
    }

    public Set<String> supportedFormats() {
        return exporters.supportedFormats();
    }

    private static String baseName(Playlist playlist) {
        String slug = playlist.getName().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+)|(-+$)", "");
        return slug.isEmpty() ? "playlist-" + playlist.getId() : slug;
    }
}
