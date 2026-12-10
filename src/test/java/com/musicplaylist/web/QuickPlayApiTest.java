package com.musicplaylist.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.musicplaylist.player.MusicPlayer;
import com.musicplaylist.player.PlaybackStatus;
import com.musicplaylist.repository.PlaylistRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Not transactional on purpose: checks the real commit / rollback behaviour of the workflow
 * and the player reacting to a committed deletion. Each test deletes what it creates.
 */
@SpringBootTest
@AutoConfigureMockMvc
class QuickPlayApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MusicPlayer player;

    @Autowired
    private PlaylistRepository playlistRepository;

    private final List<Long> createdPlaylists = new ArrayList<>();

    @BeforeEach
    void setUp() {
        player.stop();
    }

    @AfterEach
    void tearDown() {
        player.stop();
        createdPlaylists.stream().filter(playlistRepository::existsById).forEach(playlistRepository::deleteById);
    }

    @Test
    void createsCompletesAndPlaysPlaylist() throws Exception {
        String response = mockMvc.perform(post("/api/playlists/quick-play")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Rock night", "seedSongIds": [1, 4], "recommendations": 3}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.recommendedSongs", hasSize(3)))
                .andExpect(jsonPath("$.playlist.songCount").value(5))
                .andExpect(jsonPath("$.playlist.songs[0].id").value(1))
                .andExpect(jsonPath("$.playlist.songs[1].id").value(4))
                .andExpect(jsonPath("$.player.status").value("PLAYING"))
                .andExpect(jsonPath("$.player.currentTrack.title").value("Bohemian Rhapsody"))
                .andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(response);
        long playlistId = json.at("/playlist/id").asLong();
        createdPlaylists.add(playlistId);

        assertThat(json.at("/player/playlistId").asLong()).isEqualTo(playlistId);
        assertThat(playlistRepository.existsById(playlistId)).isTrue();
    }

    @Test
    void savesNothingAndKeepsThePlayerUntouchedWhenAStepFails() throws Exception {
        long before = playlistRepository.count();

        mockMvc.perform(post("/api/playlists/quick-play")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Broken", "seedSongIds": [1, 999999]}
                                """))
                .andExpect(status().isNotFound());

        assertThat(playlistRepository.count()).isEqualTo(before);
        assertThat(player.state().status()).isEqualTo(PlaybackStatus.STOPPED);
    }

    @Test
    void shufflesTheFinalPlaylistWhenAsked() throws Exception {
        String response = mockMvc.perform(post("/api/playlists/quick-play")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Mixed", "seedSongIds": [1, 2, 3], "recommendations": 3, "shuffle": "SMART"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.playlist.songs", hasSize(6)))
                .andReturn().getResponse().getContentAsString();
        createdPlaylists.add(objectMapper.readTree(response).at("/playlist/id").asLong());
    }

    @Test
    void stopsThePlayerWhenThePlayingPlaylistIsDeleted() throws Exception {
        String response = mockMvc.perform(post("/api/playlists/quick-play")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Short-lived", "seedSongIds": [24], "recommendations": 0}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.player.queue[*].songId", contains(24)))
                .andReturn().getResponse().getContentAsString();
        long playlistId = objectMapper.readTree(response).at("/playlist/id").asLong();
        createdPlaylists.add(playlistId);

        mockMvc.perform(delete("/api/playlists/{id}", playlistId))
                .andExpect(status().isNoContent());

        assertThat(player.state().status()).isEqualTo(PlaybackStatus.STOPPED);
    }

    @Test
    void validatesRequest() throws Exception {
        mockMvc.perform(post("/api/playlists/quick-play")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "No seeds", "seedSongIds": [], "recommendations": 50}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.seedSongIds").exists())
                .andExpect(jsonPath("$.errors.recommendations").exists());
    }
}
