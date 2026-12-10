package com.musicplaylist.analysis;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
@Order(2)
public class GenreDistributionAnalyzer implements PlaylistAnalyzer<GenreDistributionAnalyzer.GenreDistribution> {

    @Override
    public String name() {
        return "genres";
    }

    @Override
    public GenreDistribution analyze(List<Song> songs) {
        Map<Genre, Integer> counts = new EnumMap<>(Genre.class);
        songs.forEach(song -> counts.merge(song.getGenre(), 1, Integer::sum));

        List<GenreShare> shares = counts.entrySet().stream()
                .map(entry -> new GenreShare(entry.getKey(), entry.getValue(),
                        Math.round(entry.getValue() * 1000.0 / songs.size()) / 10.0))
                .sorted(Comparator.comparingInt(GenreShare::count).reversed()
                        .thenComparing(GenreShare::genre))
                .toList();
        Genre dominant = shares.isEmpty() ? null : shares.getFirst().genre();
        return new GenreDistribution(dominant, shares);
    }

    public record GenreDistribution(Genre dominantGenre, List<GenreShare> genres) {
    }

    public record GenreShare(Genre genre, int count, double percentage) {
    }
}
