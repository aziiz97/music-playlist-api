package com.musicplaylist.export;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.musicplaylist.domain.Genre;
import com.musicplaylist.domain.Playlist;
import com.musicplaylist.exception.InvalidRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static com.musicplaylist.TestSongs.song;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlaylistExportersTest {

    private Playlist playlist;

    @BeforeEach
    void setUp() {
        playlist = new Playlist("Road trip", "Rock & jazz <live>");
        playlist.replaceSongs(List.of(
                song(1, "Bohemian Rhapsody", "Queen", Genre.ROCK, 354),
                song(2, "Hello, \"World\"", "AC/DC", Genre.ROCK, 200)));
    }

    @Test
    void exportsM3u() {
        String m3u = new M3uPlaylistExporter().export(playlist);

        assertThat(m3u).isEqualTo("""
                #EXTM3U
                #PLAYLIST:Road trip
                #EXTINF:354,Queen - Bohemian Rhapsody
                Queen/Album 1/Bohemian Rhapsody.mp3
                #EXTINF:200,AC/DC - Hello, "World"
                AC_DC/Album 2/Hello, _World_.mp3
                """);
    }

    @Test
    void exportsCsvWithEscaping() {
        String csv = new CsvPlaylistExporter().export(playlist);

        assertThat(csv.split("\r\n")).containsExactly(
                "position,title,artist,album,genre,durationSeconds",
                "1,Bohemian Rhapsody,Queen,Album 1,ROCK,354",
                "2,\"Hello, \"\"World\"\"\",AC/DC,Album 2,ROCK,200");
    }

    @Test
    void exportsWellFormedXspf() throws Exception {
        String xspf = new XspfPlaylistExporter().export(playlist);

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        Document document = factory.newDocumentBuilder()
                .parse(new ByteArrayInputStream(xspf.getBytes(StandardCharsets.UTF_8)));

        assertThat(document.getDocumentElement().getNamespaceURI()).isEqualTo("http://xspf.org/ns/0/");
        assertThat(document.getElementsByTagName("annotation").item(0).getTextContent())
                .isEqualTo("Rock & jazz <live>");
        assertThat(document.getElementsByTagName("track").getLength()).isEqualTo(2);
        assertThat(document.getElementsByTagName("duration").item(0).getTextContent()).isEqualTo("354000");
    }

    @Test
    void exportsJson() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        String json = new JsonPlaylistExporter(objectMapper).export(playlist);

        JsonNode root = objectMapper.readTree(json);
        assertThat(root.get("name").asText()).isEqualTo("Road trip");
        assertThat(root.get("trackCount").asInt()).isEqualTo(2);
        assertThat(root.get("totalDurationSeconds").asInt()).isEqualTo(554);
        assertThat(root.get("tracks").get(1).get("position").asInt()).isEqualTo(2);
        assertThat(root.get("tracks").get(1).get("title").asText()).isEqualTo("Hello, \"World\"");
    }

    @Test
    void registryResolvesFormatsIgnoringCase() {
        PlaylistExporterRegistry registry = registry();

        assertThat(registry.get("M3U")).isInstanceOf(M3uPlaylistExporter.class);
        assertThat(registry.supportedFormats()).containsExactly("csv", "json", "m3u", "xspf");
    }

    @Test
    void registryRejectsUnknownFormat() {
        assertThatThrownBy(() -> registry().get("mp3"))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessage("Unsupported export format 'mp3'. Supported formats: [csv, json, m3u, xspf]");
    }

    private static PlaylistExporterRegistry registry() {
        return new PlaylistExporterRegistry(List.of(
                new JsonPlaylistExporter(new ObjectMapper()),
                new M3uPlaylistExporter(),
                new CsvPlaylistExporter(),
                new XspfPlaylistExporter()));
    }
}
