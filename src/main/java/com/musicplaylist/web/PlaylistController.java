package com.musicplaylist.web;

import com.musicplaylist.domain.Playlist;
import com.musicplaylist.service.PlaylistService;
import com.musicplaylist.shuffle.ShuffleMode;
import com.musicplaylist.web.dto.AddSongRequest;
import com.musicplaylist.web.dto.MoveSongRequest;
import com.musicplaylist.web.dto.PlaylistCreateRequest;
import com.musicplaylist.web.dto.PlaylistResponse;
import com.musicplaylist.web.dto.PlaylistSummaryResponse;
import com.musicplaylist.web.dto.PlaylistUpdateRequest;
import com.musicplaylist.web.dto.ReplaceSongsRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/playlists")
@Tag(name = "Playlists", description = "Playlist management")
public class PlaylistController {

    private final PlaylistService playlistService;

    public PlaylistController(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }

    @PostMapping
    @Operation(summary = "Create a playlist, optionally with an initial list of songs")
    public ResponseEntity<PlaylistResponse> create(@Valid @RequestBody PlaylistCreateRequest request) {
        Playlist playlist = playlistService.create(request.name(), request.description(), request.songIds());
        return ResponseEntity.created(URI.create("/api/playlists/" + playlist.getId()))
                .body(PlaylistResponse.from(playlist));
    }

    @GetMapping
    @Operation(summary = "List playlists, one page at a time (sortable by id, name, createdAt, updatedAt)")
    public Page<PlaylistSummaryResponse> findAll(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return playlistService.findSummaries(pageable).map(PlaylistSummaryResponse::from);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a playlist with its songs")
    public PlaylistResponse get(@PathVariable Long id) {
        return PlaylistResponse.from(playlistService.get(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update the name and description of a playlist")
    public PlaylistResponse update(@PathVariable Long id, @Valid @RequestBody PlaylistUpdateRequest request) {
        return PlaylistResponse.from(playlistService.update(id, request.name(), request.description()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a playlist")
    public void delete(@PathVariable Long id) {
        playlistService.delete(id);
    }

    @PostMapping("/{id}/songs")
    @Operation(summary = "Add a song to a playlist, at the end or at a given position")
    public PlaylistResponse addSong(@PathVariable Long id, @Valid @RequestBody AddSongRequest request) {
        return PlaylistResponse.from(playlistService.addSong(id, request.songId(), request.position()));
    }

    @PutMapping("/{id}/songs")
    @Operation(summary = "Replace the songs of a playlist (content and order)")
    public PlaylistResponse replaceSongs(@PathVariable Long id, @Valid @RequestBody ReplaceSongsRequest request) {
        return PlaylistResponse.from(playlistService.replaceSongs(id, request.songIds()));
    }

    @DeleteMapping("/{id}/songs/{songId}")
    @Operation(summary = "Remove a song from a playlist")
    public PlaylistResponse removeSong(@PathVariable Long id, @PathVariable Long songId) {
        return PlaylistResponse.from(playlistService.removeSong(id, songId));
    }

    @PatchMapping("/{id}/songs/move")
    @Operation(summary = "Move a song from one position to another")
    public PlaylistResponse moveSong(@PathVariable Long id, @Valid @RequestBody MoveSongRequest request) {
        return PlaylistResponse.from(playlistService.moveSong(id, request.from(), request.to()));
    }

    @PostMapping("/{id}/shuffle")
    @Operation(summary = "Shuffle a playlist with the chosen strategy and save the new order")
    public PlaylistResponse shuffle(@PathVariable Long id,
                                    @RequestParam(defaultValue = "RANDOM") ShuffleMode strategy) {
        return PlaylistResponse.from(playlistService.shuffle(id, strategy));
    }
}
