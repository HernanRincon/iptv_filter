package iptv_filter.model.writer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import iptv_filter.dto.FilteredChannelDto;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class Utf8M3uPlaylistWriterTest {

    @TempDir
    Path tempDir;

    @Test
    void writesExactUtf8M3uFormat() throws IOException {
        Path output = tempDir.resolve("nested/playlist.m3u");
        Utf8M3uPlaylistWriter writer = new Utf8M3uPlaylistWriter();

        List<FilteredChannelDto> channels = List.of(
                new FilteredChannelDto(
                        "Teleantioquia",
                        "Teleantioquia",
                        "Colombia Regional",
                        "https://enlace-del-stream-teleantioquia.m3u8"
                ),
                new FilteredChannelDto(
                        "Señal Colombia",
                        "Señal Colombia",
                        "Cultura / Deportes",
                        "https://enlace-del-stream-senal.m3u8"
                )
        );

        writer.write(output, channels);

        String content = Files.readString(output, StandardCharsets.UTF_8);
        String expected = """
                #EXTM3U
                #EXTINF:-1 tvg-name="Teleantioquia" group-title="Colombia Regional",Teleantioquia
                https://enlace-del-stream-teleantioquia.m3u8
                #EXTINF:-1 tvg-name="Señal Colombia" group-title="Cultura / Deportes",Señal Colombia
                https://enlace-del-stream-senal.m3u8
                """;
        assertEquals(expected, content);
    }
}
