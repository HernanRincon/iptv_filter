package iptv_filter.model.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;

import iptv_filter.dto.M3uEntryDto;
import java.util.List;
import org.junit.jupiter.api.Test;

class M3uPlaylistParserTest {

    private final M3uPlaylistParser parser = new M3uPlaylistParser();

    @Test
    void parsesExtInfEntriesAndAttributesIgnoringExtraOptions() {
        String m3u = """
                #EXTM3U
                #EXTINF:-1 tvg-id="Teleantioquia.co" tvg-name="Teleantioquia" group-title="Colombia Regional",Teleantioquia (720p)
                #EXTVLCOPT:http-user-agent=Mozilla/5.0
                https://stream.example.com/teleantioquia.m3u8
                #EXTINF:-1 tvg-name="Caracol TV" group-title="Colombia",Caracol TV
                http://stream.example.com/caracol.m3u8
                #EXTINF:-1 tvg-name="Invalid",Invalid
                rtmp://stream.example.com/invalid
                """;

        List<M3uEntryDto> entries = parser.parse(m3u);

        assertEquals(2, entries.size());
        assertEquals("Teleantioquia (720p)", entries.get(0).displayName());
        assertEquals("Teleantioquia", entries.get(0).tvgName());
        assertEquals("Colombia Regional", entries.get(0).groupTitle());
        assertEquals("https://stream.example.com/teleantioquia.m3u8", entries.get(0).streamUrl());
        assertEquals("http://stream.example.com/caracol.m3u8", entries.get(1).streamUrl());
    }
}
