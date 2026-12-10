package com.musicplaylist.export;

import com.musicplaylist.domain.Playlist;
import com.musicplaylist.domain.Song;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * RFC 4180 CSV, one line per track.
 */
@Component
public class CsvPlaylistExporter implements PlaylistExporter {

    private static final MediaType TEXT_CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);
    private static final String HEADER = "position,title,artist,album,genre,durationSeconds";

    @Override
    public String format() {
        return "csv";
    }

    @Override
    public MediaType mediaType() {
        return TEXT_CSV;
    }

    @Override
    public String fileExtension() {
        return "csv";
    }

    @Override
    public String export(Playlist playlist) {
        StringBuilder csv = new StringBuilder(HEADER).append("\r\n");
        List<Song> songs = playlist.getSongs();
        for (int i = 0; i < songs.size(); i++) {
            Song song = songs.get(i);
            csv.append(row(
                    String.valueOf(i + 1),
                    song.getTitle(),
                    song.getArtist(),
                    song.getAlbum(),
                    song.getGenre().name(),
                    String.valueOf(song.getDurationSeconds())));
            csv.append("\r\n");
        }
        return csv.toString();
    }

    private static String row(String... values) {
        return Stream.of(values).map(CsvPlaylistExporter::escape).collect(Collectors.joining(","));
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
