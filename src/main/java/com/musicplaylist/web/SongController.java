package com.musicplaylist.web;

import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Song;
import com.musicplaylist.service.SongService;
import com.musicplaylist.web.dto.SongRequest;
import com.musicplaylist.web.dto.SongResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/songs")
@Tag(name = "Songs", description = "Song catalog")
public class SongController {

    private final SongService songService;

    public SongController(SongService songService) {
        this.songService = songService;
    }

    @GetMapping
    @Operation(summary = "List songs one page at a time, optionally filtered by genre and/or artist")
    public Page<SongResponse> search(@RequestParam(required = false) Genre genre,
                                     @RequestParam(required = false) String artist,
                                     @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return songService.search(genre, artist, pageable).map(SongResponse::from);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a song")
    public SongResponse get(@PathVariable Long id) {
        return SongResponse.from(songService.get(id));
    }

    @PostMapping
    @Operation(summary = "Add a song to the catalog")
    public ResponseEntity<SongResponse> create(@Valid @RequestBody SongRequest request) {
        Song song = songService.create(request.toSong());
        return ResponseEntity.created(URI.create("/api/songs/" + song.getId()))
                .body(SongResponse.from(song));
    }
}
