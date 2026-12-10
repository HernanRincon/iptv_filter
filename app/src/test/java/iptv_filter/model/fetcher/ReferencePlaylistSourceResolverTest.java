package iptv_filter.model.fetcher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import iptv_filter.dto.ChannelRequestDto;
import iptv_filter.model.config.YamlIptvConfigLoader;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ReferencePlaylistSourceResolverTest {

    @Test
    void usesOnlySportsUrlForSportsCategory() {
        ReferencePlaylistSourceResolver resolver = new ReferencePlaylistSourceResolver();

        List<String> sportsSources = resolver.resolveSources(new ChannelRequestDto(
                "Win Sports",
                "Colombia",
                "Deportes",
                "https://iptv-org.github.io/iptv/regions/latam.m3u",
                ""
        ));

        assertEquals(List.of(ReferencePlaylistCatalog.SPORTS_M3U), sportsSources);
    }

    @Test
    void usesPreviousReferenceUrlsForNonSportsCategories() {
        ReferencePlaylistSourceResolver resolver = new ReferencePlaylistSourceResolver();

        List<String> kidsSources = resolver.resolveSources(new ChannelRequestDto(
                "Discovery Kids",
                "Latam",
                "Infantil / Preescolar",
                "https://iptv-org.github.io/iptv/regions/latam.m3u",
                ""
        ));

        assertEquals(ReferencePlaylistCatalog.LATAM_M3U, kidsSources.get(0));
        assertTrue(kidsSources.contains(ReferencePlaylistCatalog.SPANISH_M3U));
        assertTrue(kidsSources.contains(ReferencePlaylistCatalog.KIDS_M3U));
        assertTrue(kidsSources.contains(ReferencePlaylistCatalog.ANIMATION_M3U));
    }

    @Test
    void respectsExplicitSourceOverride() {
        ReferencePlaylistSourceResolver resolver = new ReferencePlaylistSourceResolver(
                new YamlIptvConfigLoader().loadDefault(),
                Optional.of("/tmp/local.m3u")
        );

        List<String> sources = resolver.resolveSources(new ChannelRequestDto(
                "Win Sports",
                "Colombia",
                "Deportes",
                ReferencePlaylistCatalog.SPORTS_M3U,
                ""
        ));

        assertEquals(List.of("/tmp/local.m3u"), sources);
    }
}
