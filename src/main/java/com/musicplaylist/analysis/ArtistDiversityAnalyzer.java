package com.musicplaylist.analysis;

import com.musicplaylist.domain.Song;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Order(3)
public class ArtistDiversityAnalyzer implements PlaylistAnalyzer<ArtistDiversityAnalyzer.ArtistDiversity> {

    private static final int TOP_ARTISTS = 3;

    @Override
    public String name() {
        return "artists";
    }

    @Override
    public ArtistDiversity analyze(List<Song> songs) {
        Map<String, ArtistCount> byArtist = new LinkedHashMap<>();
        for (Song song : songs) {
            byArtist.merge(song.artistKey(), new ArtistCount(song.getArtist().trim(), 1),
                    (current, added) -> new ArtistCount(current.artist(), current.count() + 1));
        }

        int consecutiveRepeats = 0;
        for (int i = 1; i < songs.size(); i++) {
            if (songs.get(i).artistKey().equals(songs.get(i - 1).artistKey())) {
                consecutiveRepeats++;
            }
        }

        double ratio = songs.isEmpty() ? 0 : Math.round(byArtist.size() * 100.0 / songs.size()) / 100.0;
        List<ArtistCount> top = byArtist.values().stream()
                .sorted(Comparator.comparingInt(ArtistCount::count).reversed())
                .limit(TOP_ARTISTS)
                .toList();
        return new ArtistDiversity(byArtist.size(), ratio, consecutiveRepeats, top);
    }

    /**
     * @param diversityRatio     distinct artists divided by number of songs (1.0 = every song by a different artist)
     * @param consecutiveRepeats number of times a song follows another song by the same artist
     */
    public record ArtistDiversity(int uniqueArtists, double diversityRatio, int consecutiveRepeats,
                                  List<ArtistCount> topArtists) {
    }

    public record ArtistCount(String artist, int count) {
    }
}
