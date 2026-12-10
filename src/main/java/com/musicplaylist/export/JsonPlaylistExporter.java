package com.musicplaylist.export;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Playlist;
import com.musicplaylist.domain.Song;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.IntStream;

@Component
public class JsonPlaylistExporter implements PlaylistExporter {

    private final ObjectMapper objectMapper;

    public JsonPlaylistExporter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String format() {
        return "json";
    }

    @Override
    public MediaType mediaType() {
        return MediaType.APPLICATION_JSON;
    }

    @Override
    public String fileExtension() {
        return "json";
    }

    @Override
    public String export(Playlist playlist) {
        List<Song> songs = playlist.getSongs();
        List<JsonTrack> tracks = IntStream.range(0, songs.size())
                .mapToObj(i -> JsonTrack.of(i + 1, songs.get(i)))
                .toList();
        JsonPlaylist document = new JsonPlaylist(
                playlist.getName(),
                playlist.getDescription(),
                tracks.size(),
                playlist.getTotalDurationSeconds(),
                tracks);
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(document);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not export playlist %d as JSON".formatted(playlist.getId()), e);
        }
    }

    record JsonPlaylist(String name, String description, int trackCount, int totalDurationSeconds,
                        List<JsonTrack> tracks) {
    }

    record JsonTrack(int position, String title, String artist, String album, Genre genre, int durationSeconds) {

        static JsonTrack of(int position, Song song) {
            return new JsonTrack(position, song.getTitle(), song.getArtist(), song.getAlbum(), song.getGenre(),
                    song.getDurationSeconds());
        }
    }
}
