package com.musicplaylist.export;

import com.musicplaylist.domain.Playlist;
import com.musicplaylist.domain.Song;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * XSPF ("spiff"), the XML playlist format: <a href="https://xspf.org/spec">xspf.org/spec</a>.
 */
@Component
public class XspfPlaylistExporter implements PlaylistExporter {

    private static final MediaType APPLICATION_XSPF = new MediaType("application", "xspf+xml", StandardCharsets.UTF_8);

    @Override
    public String format() {
        return "xspf";
    }

    @Override
    public MediaType mediaType() {
        return APPLICATION_XSPF;
    }

    @Override
    public String fileExtension() {
        return "xspf";
    }

    @Override
    public String export(Playlist playlist) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<playlist version=\"1\" xmlns=\"http://xspf.org/ns/0/\">\n");
        element(xml, 1, "title", playlist.getName());
        element(xml, 1, "annotation", playlist.getDescription());
        xml.append("  <trackList>\n");
        for (Song song : playlist.getSongs()) {
            xml.append("    <track>\n");
            element(xml, 3, "title", song.getTitle());
            element(xml, 3, "creator", song.getArtist());
            element(xml, 3, "album", song.getAlbum());
            element(xml, 3, "duration", String.valueOf(song.getDurationSeconds() * 1000L));
            xml.append("    </track>\n");
        }
        xml.append("  </trackList>\n");
        xml.append("</playlist>\n");
        return xml.toString();
    }

    private static void element(StringBuilder xml, int depth, String name, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        xml.append("  ".repeat(depth))
                .append('<').append(name).append('>')
                .append(escape(value))
                .append("</").append(name).append(">\n");
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
