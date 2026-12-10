package com.musicplaylist.analysis;

import com.musicplaylist.domain.Song;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
@Order(1)
public class DurationAnalyzer implements PlaylistAnalyzer<DurationAnalyzer.DurationStats> {

    @Override
    public String name() {
        return "duration";
    }

    @Override
    public DurationStats analyze(List<Song> songs) {
        int total = songs.stream().mapToInt(Song::getDurationSeconds).sum();
        double average = songs.isEmpty() ? 0 : Math.round(total * 10.0 / songs.size()) / 10.0;
        TrackRef longest = songs.stream()
                .max(Comparator.comparingInt(Song::getDurationSeconds))
                .map(TrackRef::of)
                .orElse(null);
        TrackRef shortest = songs.stream()
                .min(Comparator.comparingInt(Song::getDurationSeconds))
                .map(TrackRef::of)
                .orElse(null);
        return new DurationStats(total, format(total), average, longest, shortest);
    }

    static String format(int totalSeconds) {
        int hours = totalSeconds / 3600;
        int minutes = totalSeconds % 3600 / 60;
        int seconds = totalSeconds % 60;
        return hours > 0
                ? "%dh %02dm %02ds".formatted(hours, minutes, seconds)
                : "%dm %02ds".formatted(minutes, seconds);
    }

    public record DurationStats(int totalSeconds, String total, double averageSeconds,
                                TrackRef longest, TrackRef shortest) {
    }
}
