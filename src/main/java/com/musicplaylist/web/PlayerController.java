package com.musicplaylist.web;

import com.musicplaylist.player.PlayerService;
import com.musicplaylist.player.PlayerState;
import com.musicplaylist.web.dto.PlayRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/player")
@Tag(name = "Player", description = "Global music player shared by the whole application")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    @Operation(summary = "Current state of the player")
    public PlayerState state() {
        return playerService.state();
    }

    @PostMapping("/play")
    @Operation(summary = "Load a playlist and start playing, optionally with a shuffled queue")
    public PlayerState play(@Valid @RequestBody PlayRequest request) {
        return playerService.play(request.playlistId(), request.startIndexOrDefault(), request.shuffle());
    }

    @PostMapping("/pause")
    @Operation(summary = "Pause playback")
    public PlayerState pause() {
        return playerService.pause();
    }

    @PostMapping("/resume")
    @Operation(summary = "Resume playback")
    public PlayerState resume() {
        return playerService.resume();
    }

    @PostMapping("/next")
    @Operation(summary = "Skip to the next track")
    public PlayerState next() {
        return playerService.next();
    }

    @PostMapping("/previous")
    @Operation(summary = "Go back to the previous track")
    public PlayerState previous() {
        return playerService.previous();
    }

    @PostMapping("/stop")
    @Operation(summary = "Stop playback and unload the playlist")
    public PlayerState stop() {
        return playerService.stop();
    }
}
