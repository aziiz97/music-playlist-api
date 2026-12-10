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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AnalysisApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlaylistService playlistService;

    @Test
    void returnsAllMetrics() throws Exception {
        Playlist playlist = playlistService.create("Mix", null, List.of(1L, 2L, 24L, 18L));

        mockMvc.perform(get("/api/playlists/{id}/analysis", playlist.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.songCount").value(4))
                .andExpect(jsonPath("$.metrics.duration.totalSeconds").value(1327))
                .andExpect(jsonPath("$.metrics.genres.dominantGenre").value("ROCK"))
                .andExpect(jsonPath("$.metrics.artists.uniqueArtists").value(3))
                .andExpect(jsonPath("$.metrics.artists.consecutiveRepeats").value(1));
    }

    @Test
    void exposesMetricsInAStableOrder() throws Exception {
        Playlist playlist = playlistService.create("Mix", null, List.of(1L));

        String json = mockMvc.perform(get("/api/playlists/{id}/analysis", playlist.getId()))
                .andReturn().getResponse().getContentAsString();

        assertThat(json.indexOf("\"duration\""))
                .isLessThan(json.indexOf("\"genres\""))
                .isLessThan(json.indexOf("\"artists\""));
        assertThat(json.indexOf("\"genres\"")).isLessThan(json.indexOf("\"artists\""));
    }
}
