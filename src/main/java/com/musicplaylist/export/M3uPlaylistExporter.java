package com.musicplaylist.export;

import com.musicplaylist.domain.Playlist;
import com.musicplaylist.domain.Song;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Extended M3U: an {@code #EXTINF} line (duration and display name) followed by the track location.
 */
@Component
public class M3uPlaylistExporter implements PlaylistExporter {

    private static final MediaType AUDIO_MPEGURL = new MediaType("audio", "x-mpegurl", StandardCharsets.UTF_8);

    @Override
    public String format() {
        return "m3u";
    }

    @Override
    public MediaType mediaType() {
        return AUDIO_MPEGURL;
    }

    @Override
    public String fileExtension() {
        return "m3u";
    }

    @Override
    public String export(Playlist playlist) {
        StringBuilder m3u = new StringBuilder("#EXTM3U\n");
        m3u.append("#PLAYLIST:").append(singleLine(playlist.getName())).append('\n');
        for (Song song : playlist.getSongs()) {
            m3u.append("#EXTINF:").append(song.getDurationSeconds()).append(',')
                    .append(singleLine(song.getArtist())).append(" - ").append(singleLine(song.getTitle()))
                    .append('\n');
            m3u.append(TrackLocations.of(song)).append('\n');
        }
        return m3u.toString();
    }

    private static String singleLine(String value) {
        return value.replaceAll("[\\r\\n]+", " ");
    }
}
