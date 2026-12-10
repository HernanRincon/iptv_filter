package iptv_filter.model.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import iptv_filter.dto.ChannelRequestDto;
import iptv_filter.dto.M3uEntryDto;
import iptv_filter.model.ChannelMatchingStrategy;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ChannelMatchingStrategyTest {

    private final ChannelMatchingStrategy strategy = CompositeChannelMatchingStrategy.defaultStrategy();

    @Test
    void matchesNormalizedNamesAndAliasesWithoutFalsePositives() {
        List<M3uEntryDto> candidates = List.of(
                entry("Senal Colombia (720p) [Geo-blocked]", "https://s.test/senal.m3u8"),
                entry("Red+ (1080p)", "https://s.test/redplus.m3u8"),
                entry("Todo Noticias", "https://s.test/tn.m3u8"),
                entry("Win Sports+", "https://s.test/winsportsplus.m3u8"),
                entry("Canal 11", "https://s.test/canal11.m3u8")
        );

        assertMatch("Señal Colombia", candidates, "https://s.test/senal.m3u8");
        assertMatch("Red+ (Claro)", candidates, "https://s.test/redplus.m3u8");
        assertMatch("TN (Todo Noticias)", candidates, "https://s.test/tn.m3u8");
        assertTrue(strategy.findMatch(request("Win Sports"), candidates).isEmpty());
        assertTrue(strategy.findMatch(request("Canal 1"), candidates).isEmpty());
    }

    private void assertMatch(String name, List<M3uEntryDto> candidates, String expectedUrl) {
        Optional<M3uEntryDto> match = strategy.findMatch(request(name), candidates);
        assertTrue(match.isPresent(), "Expected match for " + name);
        assertEquals(expectedUrl, match.get().streamUrl());
    }

    private ChannelRequestDto request(String name) {
        return new ChannelRequestDto(name, "Colombia", "General", "https://example.com/co.m3u", "");
    }

    private M3uEntryDto entry(String displayName, String url) {
        return new M3uEntryDto(displayName, displayName, "", "", "", url);
    }
}
