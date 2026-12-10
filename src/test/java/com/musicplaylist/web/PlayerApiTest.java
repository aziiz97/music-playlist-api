package com.musicplaylist.web;

import com.musicplaylist.domain.Playlist;
import com.musicplaylist.player.MusicPlayer;
import com.musicplaylist.service.PlaylistService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PlayerApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private MusicPlayer player;

    private Playlist playlist;

    @BeforeEach
    void setUp() {
        player.stop();
        playlist = playlistService.create("Evening", null, List.of(1L, 15L, 24L));
    }

    @AfterEach
    void tearDown() {
        player.stop();
    }

    @Test
    void controlsPlayback() throws Exception {
        play("""
                {"playlistId": %d}
                """.formatted(playlist.getId()))
                .andExpect(jsonPath("$.status").value("PLAYING"))
                .andExpect(jsonPath("$.currentTrack.title").value("Bohemian Rhapsody"));

        mockMvc.perform(post("/api/player/next"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentIndex").value(1))
                .andExpect(jsonPath("$.currentTrack.title").value("One More Time"));

        mockMvc.perform(post("/api/player/pause"))
                .andExpect(jsonPath("$.status").value("PAUSED"));

        mockMvc.perform(post("/api/player/resume"))
                .andExpect(jsonPath("$.status").value("PLAYING"));

        mockMvc.perform(post("/api/player/previous"))
                .andExpect(jsonPath("$.currentIndex").value(0));

        mockMvc.perform(post("/api/player/stop"))
                .andExpect(jsonPath("$.status").value("STOPPED"));

        mockMvc.perform(get("/api/player"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("STOPPED"))
                .andExpect(jsonPath("$.playlistId").isEmpty());
    }

    @Test
    void shufflesTheQueueWithoutChangingThePlaylist() throws Exception {
        play("""
                {"playlistId": %d, "shuffle": "genre-balanced"}
                """.formatted(playlist.getId()))
                .andExpect(jsonPath("$.shuffle").value("GENRE_BALANCED"))
                .andExpect(jsonPath("$.queue[*].songId", containsInAnyOrder(1, 15, 24)));

        mockMvc.perform(get("/api/playlists/{id}", playlist.getId()))
                .andExpect(jsonPath("$.songs[*].id", contains(1, 15, 24)));
    }

    @Test
    void rejectsCommandsThatDoNotMatchTheCurrentState() throws Exception {
        mockMvc.perform(post("/api/player/pause"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cannot pause: the player is STOPPED"));
    }

    @Test
    void returnsNotFoundForUnknownPlaylist() throws Exception {
        mockMvc.perform(post("/api/player/play")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"playlistId": 999999}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void refusesToPlayAnEmptyPlaylist() throws Exception {
        Playlist empty = playlistService.create("Empty", null, List.of());

        mockMvc.perform(post("/api/player/play")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"playlistId": %d}
                                """.formatted(empty.getId())))
                .andExpect(status().isConflict());
    }

    private ResultActions play(String body) throws Exception {
        return mockMvc.perform(post("/api/player/play")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }
}
