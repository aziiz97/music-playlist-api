package com.musicplaylist.web;

import com.musicplaylist.domain.Playlist;
import com.musicplaylist.service.PlaylistService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ExportApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlaylistService playlistService;

    @Test
    void downloadsPlaylistAsM3u() throws Exception {
        Playlist playlist = playlistService.create("Sunday Jazz!", null, List.of(24L, 27L));

        mockMvc.perform(get("/api/playlists/{id}/export", playlist.getId()).param("format", "m3u"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "audio/x-mpegurl;charset=UTF-8"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"sunday-jazz.m3u\""))
                .andExpect(content().string(startsWith("#EXTM3U\n#PLAYLIST:Sunday Jazz!\n#EXTINF:562,Miles Davis - So What\n")));
    }

    @Test
    void downloadsPlaylistAsJsonByDefault() throws Exception {
        Playlist playlist = playlistService.create("Sunday Jazz", null, List.of(24L, 27L));

        mockMvc.perform(get("/api/playlists/{id}/export", playlist.getId()))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"sunday-jazz.json\""))
                .andExpect(jsonPath("$.tracks[*].title", contains("So What", "Take Five")));
    }

    @Test
    void rejectsUnsupportedFormat() throws Exception {
        Playlist playlist = playlistService.create("Sunday Jazz", null, List.of(24L));

        mockMvc.perform(get("/api/playlists/{id}/export", playlist.getId()).param("format", "wav"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail")
                        .value("Unsupported export format 'wav'. Supported formats: [csv, json, m3u, xspf]"));
    }

    @Test
    void listsSupportedFormats() throws Exception {
        mockMvc.perform(get("/api/export-formats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", contains("csv", "json", "m3u", "xspf")));
    }
}
