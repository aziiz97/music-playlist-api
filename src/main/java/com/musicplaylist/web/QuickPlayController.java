package com.musicplaylist.web;

import com.musicplaylist.web.dto.QuickPlayRequest;
import com.musicplaylist.web.dto.QuickPlayResponse;
import com.musicplaylist.workflow.QuickPlayResult;
import com.musicplaylist.workflow.QuickPlayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@Tag(name = "Playlists")
public class QuickPlayController {

    private final QuickPlayService quickPlayService;

    public QuickPlayController(QuickPlayService quickPlayService) {
        this.quickPlayService = quickPlayService;
    }

    @PostMapping("/api/playlists/quick-play")
    @Operation(summary = "Create a playlist from seed songs, add recommendations and start playing it")
    public ResponseEntity<QuickPlayResponse> quickPlay(@Valid @RequestBody QuickPlayRequest request) {
        QuickPlayResult result = quickPlayService.quickPlay(request.toCommand());
        return ResponseEntity.created(URI.create("/api/playlists/" + result.playlist().getId()))
                .body(QuickPlayResponse.from(result));
    }
}
