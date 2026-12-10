package iptv_filter.model.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import iptv_filter.Main;
import iptv_filter.dto.ChannelRequestDto;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

class CsvChannelRequestRepositoryTest {

    @Test
    void loadsChannelsFromClasspathResourceCsv() throws IOException {
        CsvChannelRequestRepository repository =
                CsvChannelRequestRepository.fromClasspath(Main.DEFAULT_CSV_RESOURCE);

        List<ChannelRequestDto> requests = repository.loadAll();

        assertTrue(requests.size() >= 65);
        assertEquals("Caracol TV", requests.get(0).channelName());
        assertEquals("Colombia", requests.get(0).countryRegion());
        assertEquals("General / Entretenimiento", requests.get(0).category());
        assertEquals("https://iptv-org.github.io/iptv/countries/co.m3u", requests.get(0).sourcePlaylistUrl());

        ChannelRequestDto senalColombia = requests.stream()
                .filter(item -> item.channelName().equals("Señal Colombia"))
                .findFirst()
                .orElseThrow();
        assertEquals("Cultura / Deportes / Público", senalColombia.category());

        ChannelRequestDto espn = requests.stream()
                .filter(item -> item.channelName().equals("ESPN Colombia / Sur"))
                .findFirst()
                .orElseThrow();
        assertFalse(espn.notes().isBlank());
        assertEquals("Fútbol internacional, Champions, Libertadores", espn.notes());
    }
}
