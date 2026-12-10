package com.musicplaylist.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.hasKey;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PlaylistApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createsAndReadsPlaylist() throws Exception {
        long id = createPlaylist("""
                {"name": "Classics", "description": "All time favourites", "songIds": [1, 10, 24]}
                """);

        mockMvc.perform(get("/api/playlists/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Classics"))
                .andExpect(jsonPath("$.songCount").value(3))
                .andExpect(jsonPath("$.totalDurationSeconds").value(354 + 294 + 562))
                .andExpect(jsonPath("$.songs[*].id", contains(1, 10, 24)));
    }

    @Test
    void listsPlaylistSummariesPageByPage() throws Exception {
        long id = createPlaylist("""
                {"name": "Listed", "songIds": [1, 2]}
                """);
        createPlaylist("""
                {"name": "Empty one"}
                """);

        mockMvc.perform(get("/api/playlists").param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.id == %d)].name".formatted(id)).value("Listed"))
                .andExpect(jsonPath("$.content[?(@.id == %d)].songCount".formatted(id)).value(2))
                .andExpect(jsonPath("$.content[?(@.id == %d)].totalDurationSeconds".formatted(id)).value(354 + 209))
                .andExpect(jsonPath("$.content[?(@.name == 'Empty one')].songCount").value(0));

        mockMvc.perform(get("/api/playlists").param("size", "1").param("sort", "name,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.page.size").value(1))
                .andExpect(jsonPath("$.page.totalElements").value(greaterThanOrEqualTo(2)));
    }

    @Test
    void rejectsSortOnUnknownPlaylistProperty() throws Exception {
        mockMvc.perform(get("/api/playlists").param("sort", "songCount"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail")
                        .value("Cannot sort playlists by 'songCount'. Allowed: [id, name, createdAt, updatedAt]"));
    }

    @Test
    void paginatesTheCatalog() throws Exception {
        mockMvc.perform(get("/api/songs").param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id", contains(6, 7, 8, 9, 10)))
                .andExpect(jsonPath("$.page.number").value(1))
                .andExpect(jsonPath("$.page.totalElements").value(33))
                .andExpect(jsonPath("$.page.totalPages").value(7));
    }

    @Test
    void rejectsSortOnUnknownSongProperty() throws Exception {
        mockMvc.perform(get("/api/songs").param("sort", "loudness"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Unknown property 'loudness'"));
    }

    @Test
    void updatesPlaylistDetails() throws Exception {
        long id = createPlaylist("""
                {"name": "Old name"}
                """);

        mockMvc.perform(put("/api/playlists/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "New name", "description": "Updated"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New name"))
                .andExpect(jsonPath("$.description").value("Updated"));
    }

    @Test
    void addsMovesAndRemovesSongs() throws Exception {
        long id = createPlaylist("""
                {"name": "Mix", "songIds": [1, 2]}
                """);

        mockMvc.perform(post("/api/playlists/{id}/songs", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"songId": 15, "position": 1}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.songs[*].id", contains(1, 15, 2)));

        mockMvc.perform(patch("/api/playlists/{id}/songs/move", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"from": 2, "to": 0}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.songs[*].id", contains(2, 1, 15)));

        mockMvc.perform(delete("/api/playlists/{id}/songs/{songId}", id, 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.songs[*].id", contains(2, 15)));
    }

    @Test
    void replacesSongs() throws Exception {
        long id = createPlaylist("""
                {"name": "Mix", "songIds": [1, 2]}
                """);

        mockMvc.perform(put("/api/playlists/{id}/songs", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"songIds": [24, 25, 1]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.songs[*].id", contains(24, 25, 1)));
    }

    @Test
    void rejectsSongAlreadyInPlaylist() throws Exception {
        long id = createPlaylist("""
                {"name": "Mix", "songIds": [1]}
                """);

        mockMvc.perform(post("/api/playlists/{id}/songs", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"songId": 1}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Song 1 is already in playlist %d".formatted(id)));
    }

    @Test
    void shufflesPlaylistWithChosenStrategy() throws Exception {
        long id = createPlaylist("""
                {"name": "Shuffle me", "songIds": [1, 2, 3, 15, 16, 24]}
                """);

        mockMvc.perform(post("/api/playlists/{id}/shuffle", id).param("strategy", "smart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.songs[*].id", containsInAnyOrder(1, 2, 3, 15, 16, 24)));
    }

    @Test
    void rejectsUnknownShuffleStrategy() throws Exception {
        long id = createPlaylist("""
                {"name": "Shuffle me", "songIds": [1, 2]}
                """);

        mockMvc.perform(post("/api/playlists/{id}/shuffle", id).param("strategy", "loud"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(
                        "Invalid value 'loud' for 'strategy'. Allowed values: [RANDOM, SMART, GENRE_BALANCED]"));
    }

    @Test
    void deletesPlaylist() throws Exception {
        long id = createPlaylist("""
                {"name": "To delete"}
                """);

        mockMvc.perform(delete("/api/playlists/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/playlists/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsNotFoundForUnknownPlaylist() throws Exception {
        mockMvc.perform(get("/api/playlists/{id}", 999_999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"))
                .andExpect(jsonPath("$.detail").value("Playlist 999999 not found"));
    }

    @Test
    void returnsNotFoundForUnknownSong() throws Exception {
        mockMvc.perform(post("/api/playlists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Broken", "songIds": [1, 999]}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Song 999 not found"));
    }

    @Test
    void validatesRequestBody() throws Exception {
        mockMvc.perform(post("/api/playlists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "  "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasKey("name")));
    }

    @Test
    void filtersSongsByGenreAndArtist() throws Exception {
        mockMvc.perform(get("/api/songs").param("genre", "JAZZ").param("artist", "miles davis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].title", contains("So What", "Blue in Green")));
    }

    @Test
    void filtersSongsByArtistIgnoringCaseAndSurroundingSpaces() throws Exception {
        mockMvc.perform(get("/api/songs").param("artist", "  DAFT punk "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].title", contains("One More Time", "Around the World", "Get Lucky")));
    }

    @Test
    void addsSongToCatalog() throws Exception {
        mockMvc.perform(post("/api/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Clair de Lune", "artist": "Claude Debussy", "album": "Suite bergamasque",
                                 "genre": "CLASSICAL", "durationSeconds": 300}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber());
    }

    private long createPlaylist(String body) throws Exception {
        String response = mockMvc.perform(post("/api/playlists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(response);
        return json.get("id").asLong();
    }
}
