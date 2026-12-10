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
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.oneOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RecommendationApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlaylistService playlistService;

    @Test
    void recommendsSameArtistAndGenreFirst() throws Exception {
        // Bohemian Rhapsody, Don't Stop Me Now (Queen) and Smells Like Teen Spirit (Nirvana): all rock
        Playlist playlist = playlistService.create("Rock", null, List.of(1L, 2L, 4L));

        mockMvc.perform(get("/api/playlists/{id}/recommendations", playlist.getId()).param("limit", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].song.title",
                        contains("Another One Bites the Dust", "Come as You Are", "Paint It Black")))
                .andExpect(jsonPath("$[*].score", contains(1.0, 1.0, 0.75)));
    }

    @Test
    void neverRecommendsSongsAlreadyInThePlaylistOrIncompatibleGenres() throws Exception {
        Playlist playlist = playlistService.create("Rock", null, List.of(1L, 2L, 4L));

        mockMvc.perform(get("/api/playlists/{id}/recommendations", playlist.getId()).param("limit", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].song.id", everyItem(not(oneOf(1, 2, 4)))))
                .andExpect(jsonPath("$[*].song.genre", everyItem(oneOf("ROCK", "METAL", "BLUES", "POP"))));
    }

    @Test
    void returnsNothingForAnEmptyPlaylist() throws Exception {
        Playlist playlist = playlistService.create("Empty", null, List.of());

        mockMvc.perform(get("/api/playlists/{id}/recommendations", playlist.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", empty()));
    }

    @Test
    void validatesLimit() throws Exception {
        Playlist playlist = playlistService.create("Rock", null, List.of(1L));

        mockMvc.perform(get("/api/playlists/{id}/recommendations", playlist.getId()).param("limit", "0"))
                .andExpect(status().isBadRequest());
    }
}
