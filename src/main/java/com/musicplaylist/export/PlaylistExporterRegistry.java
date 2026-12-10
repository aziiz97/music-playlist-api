package com.musicplaylist.export;

import com.musicplaylist.exception.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Component
public class PlaylistExporterRegistry {

    private final Map<String, PlaylistExporter> exporters = new TreeMap<>();

    public PlaylistExporterRegistry(List<PlaylistExporter> exporters) {
        for (PlaylistExporter exporter : exporters) {
            String format = normalize(exporter.format());
            if (this.exporters.put(format, exporter) != null) {
                throw new IllegalStateException("Two exporters registered for format " + format);
            }
        }
    }

    public PlaylistExporter get(String format) {
        PlaylistExporter exporter = format == null ? null : exporters.get(normalize(format));
        if (exporter == null) {
            throw new InvalidRequestException("Unsupported export format '%s'. Supported formats: %s"
                    .formatted(format, supportedFormats()));
        }
        return exporter;
    }

    public Set<String> supportedFormats() {
        return exporters.keySet();
    }

    private static String normalize(String format) {
        return format.trim().toLowerCase(Locale.ROOT);
    }
}
