# Music Playlist API

REST API for a music streaming platform: playlist management, shuffling strategies, recommendations,
export to standard formats, playlist analysis and a global music player.

## Tech stack

- Java 21, Spring Boot 3.5 (Web, Validation, Data JPA)
- H2 in-memory database, seeded with a catalog of 33 songs (`src/main/resources/data.sql`)
- springdoc-openapi (Swagger UI)
- JUnit 5, AssertJ, MockMvc

## Running

```bash
mvn spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:musicdb`, user `sa`, no password)

Tests:

```bash
mvn test
```

## API

| Feature | Endpoint |
|---|---|
| Song catalog | `GET /api/songs?genre=&artist=&page=&size=&sort=`, `GET /api/songs/{id}`, `POST /api/songs` |
| Playlists | `POST /api/playlists`, `GET /api/playlists?page=&size=&sort=`, `GET /api/playlists/{id}`, `PUT /api/playlists/{id}`, `DELETE /api/playlists/{id}` |
| Playlist content | `POST /api/playlists/{id}/songs`, `PUT /api/playlists/{id}/songs`, `DELETE /api/playlists/{id}/songs/{songId}` |
| Ordering | `PATCH /api/playlists/{id}/songs/move` |
| Shuffling | `POST /api/playlists/{id}/shuffle?strategy=RANDOM\|SMART\|GENRE_BALANCED` |
| Recommendations | `GET /api/playlists/{id}/recommendations?limit=5` |
| Export | `GET /api/playlists/{id}/export?format=json\|m3u\|csv\|xspf`, `GET /api/export-formats` |
| Analysis | `GET /api/playlists/{id}/analysis` |
| Player | `GET /api/player`, `POST /api/player/play\|pause\|resume\|next\|previous\|stop` |
| Create + recommend + play | `POST /api/playlists/quick-play` |

The two list endpoints are paginated (`page` starts at 0, `size` defaults to 20 and is capped at 100,
`sort=name,desc`) and return `{"content": [...], "page": {"size", "number", "totalElements", "totalPages"}}`.
Sorting on an unknown property is rejected with a `400`.

Errors are returned as RFC 9457 problem details (`application/problem+json`):
`400` invalid input, `404` unknown playlist or song, `409` request conflicting with the current state
(song already in the playlist, pausing a stopped player, playlist modified by another request at the same
time...).

### Example

```bash
# Create a playlist from two seed songs, add 3 recommendations, shuffle it and start playing
curl -X POST localhost:8080/api/playlists/quick-play -H 'Content-Type: application/json' \
  -d '{"name": "Friday night", "seedSongIds": [15, 10], "recommendations": 3, "shuffle": "SMART"}'

# What is playing?
curl localhost:8080/api/player
curl -X POST localhost:8080/api/player/next

# Reorder the playlist so genres alternate, then download it as M3U
curl -X POST 'localhost:8080/api/playlists/1/shuffle?strategy=genre-balanced'
curl -OJ 'localhost:8080/api/playlists/1/export?format=m3u'

# Some numbers about it
curl localhost:8080/api/playlists/1/analysis
```

## Design

```
com.musicplaylist
├── domain          Song, Playlist (aggregate holding the ordered songs and its rules), Genre
├── repository      Spring Data repositories
├── service         SongService, PlaylistService
├── shuffle         ShuffleStrategy + one class per algorithm + registry
├── recommendation  SongScorer + scorers + RecommendationService
├── export          PlaylistExporter + one class per format + registry
├── analysis        PlaylistAnalyzer + one class per metric
├── player          MusicPlayer (global state) + PlayerService
├── workflow        QuickPlayService (multi-step operation)
└── web             controllers, DTOs, exception handler
```

### Algorithms selectable at runtime (Strategy)

Each shuffle algorithm implements `ShuffleStrategy` and is a Spring bean. `ShuffleStrategyRegistry`
collects them and returns the one matching the `strategy` request parameter, so the caller picks the
algorithm per request and adding one only means adding a class.

- **RANDOM**: Fisher-Yates shuffle.
- **SMART**: no two consecutive songs by the same artist. Songs are grouped by artist and the next song
  always comes from the artist with the most remaining songs, other than the one just played. Taking the
  biggest group first guarantees no repetition whenever that is possible; otherwise the unavoidable
  repetitions end up at the end of the playlist.
- **GENRE_BALANCED**: each genre is spread evenly over the playlist. The i-th of the k songs of a genre is
  placed at position `(i + offset) / k` with a random offset per genre, then songs are sorted by position.
  A genre that makes up half of the playlist ends up every other track.

The random generator is injected, so tests use a seeded one and are reproducible.

### Recommendations

Recommendations are computed in two steps, retrieval then ranking.

**Retrieval** (database). The catalog is never loaded as a whole: a few small queries fetch candidates
that are sure to include the best songs (songs already in the playlist are left out):

- for each genre compatible with the playlist, its first `limit` songs and its first `limit` songs by the
  playlist's artists;
- the first `limit` songs by the playlist's artists in the other genres.

Why this is enough: with the scorers below, a song's score only depends on its genre and on whether its
artist is in the playlist, and ties are broken by id. At most `(2 × compatible genres + 1) × limit` rows
are read, through indexes, whatever the size of the catalog, and the result is exactly the one scoring
the whole catalog would give (`RecommendationServiceTest` checks it).

**Ranking** (Java). Each `SongScorer` gives the candidates a score between 0 and 1, and the final score is
their weighted average:

- `GenreCompatibilityScorer` (weight 0.75): compatibility of the candidate's genre with each genre of the
  playlist (1 for the same genre, 0.5 for related genres such as rock/metal or jazz/blues), weighted by
  that genre's share of the playlist.
- `ArtistAffinityScorer` (weight 0.25): 1 if the playlist already contains the artist.

A new criterion (popularity, release year...) is a new `SongScorer` bean, with a retrieval query for the
songs it favours (e.g. the most popular songs of each compatible genre).

### Export and analysis

Same idea: one `PlaylistExporter` per format (JSON, M3U, CSV, XSPF) found by name through
`PlaylistExporterRegistry`, and one `PlaylistAnalyzer` per metric (duration, genre distribution, artist
diversity). The analysis endpoint runs every analyzer and returns each result under the analyzer's name.

### Data access

- No endpoint loads a whole table: lists are paginated and filtering happens in SQL.
- Indexes on `songs(genre, id)` and `songs(artist_key)`. `artist_key` is the artist name trimmed and in
  lower case, stored when the song is created: a `lower(artist) = ?` condition could not use an index and
  would scan the whole table.
- The playlist list is a projection: the song count and total duration are computed by the database
  (`count` / `sum` with `group by`), so no song entity is loaded. Fetching the songs with a join and
  paginating at the same time would make Hibernate paginate in memory.
- A single playlist is loaded together with its songs through an `@EntityGraph` (one query, no N+1).
  `open-in-view` is disabled, so lazy loading cannot happen silently from the web layer.
- Concurrent edits: `Playlist` has a `@Version` column (optimistic locking). When two requests modify the
  same playlist at the same time, the one that commits last gets a `409` and can retry, instead of
  overwriting the other one's changes or both writing a song at the same position.

### Global music player

`MusicPlayer` is the single player of the application. It is a Spring singleton bean rather than a
classic `getInstance()` singleton: the container guarantees one instance while keeping it injectable and
easy to test.

Thread safety:

- the whole state is one immutable `PlayerState` record;
- every operation reads and replaces it while holding a `ReentrantLock`, so read-check-write sequences
  such as `next()` are atomic (a test runs 2,000 concurrent skips from 8 threads and checks none is lost);
- callers only receive immutable snapshots, never the mutable internals.

The player keeps its own copy of the tracks, so editing a playlist does not affect what is playing.
Deleting the playlist that is playing stops the player, through an event handled after the deletion
is committed.

### Multi-step operation

`POST /api/playlists/quick-play` creates the playlist, adds recommendations, optionally shuffles it and
starts playing. The database steps run in a single transaction, so an unknown song or any other failure
leaves nothing behind. Playback is started only after the commit, so the player never plays a playlist
that does not exist.

## Possible improvements

- Persist the player state and support one player per user once authentication exists
- Precompute song similarities (or use a search engine) if the catalog grows to millions of songs
- Real audio locations in the catalog instead of generated paths in M3U exports
- PostgreSQL with Flyway migrations, and Testcontainers for the integration tests
