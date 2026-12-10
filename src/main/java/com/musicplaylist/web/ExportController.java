package com.musicplaylist.web;

import com.musicplaylist.export.ExportedPlaylist;
import com.musicplaylist.export.PlaylistExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@Tag(name = "Export")
public class ExportController {

    private final PlaylistExportService exportService;

    public ExportController(PlaylistExportService exportService) {
        this.exportService = exportService;
    }

    @GetMapping("/api/playlists/{id}/export")
    @Operation(summary = "Download a playlist as JSON, M3U, CSV or XSPF")
    public ResponseEntity<String> export(@PathVariable Long id,
                                         @RequestParam(defaultValue = "json") String format) {
        ExportedPlaylist exported = exportService.export(id, format);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(exported.fileName())
                .build();
        return ResponseEntity.ok()
                .contentType(exported.mediaType())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(exported.content());
    }

    @GetMapping("/api/export-formats")
    @Operation(summary = "List the supported export formats")
    public Set<String> formats() {
        return exportService.supportedFormats();
    }
}
