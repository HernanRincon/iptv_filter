package iptv_filter.model.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import iptv_filter.dto.IptvUrlConfigDto;
import iptv_filter.model.fetcher.ReferencePlaylistCatalog;
import org.junit.jupiter.api.Test;

class YamlIptvConfigLoaderTest {

    @Test
    void loadsAllConfiguredUrlsAndPathsFromApplicationYml() {
        IptvUrlConfigDto config = new YamlIptvConfigLoader().loadDefault();

        assertEquals("canales_iptv_colombia_latam_deportes-v2.csv", config.csvResource());
        assertEquals("src/main/resources/output_file", config.outputDirectory());
        assertEquals("canales_filtrados.m3u", config.outputFilename());
        assertEquals("canales_disponibles_iptv.csv", config.availableChannelsFilename());
        assertEquals(ReferencePlaylistCatalog.COLOMBIA_M3U, config.colombiaUrl());
        assertEquals(ReferencePlaylistCatalog.LATAM_M3U, config.latamUrl());
        assertEquals(ReferencePlaylistCatalog.SPANISH_M3U, config.spanishUrl());
        assertEquals(ReferencePlaylistCatalog.SPORTS_M3U, config.sportsUrl());
        assertEquals(ReferencePlaylistCatalog.GENERAL_M3U, config.generalUrl());
        assertEquals(ReferencePlaylistCatalog.ENTERTAINMENT_M3U, config.entertainmentUrl());
        assertEquals(ReferencePlaylistCatalog.MOVIES_M3U, config.moviesUrl());
        assertEquals(ReferencePlaylistCatalog.SERIES_M3U, config.seriesUrl());
        assertEquals(ReferencePlaylistCatalog.KIDS_M3U, config.kidsUrl());
        assertEquals(ReferencePlaylistCatalog.ANIMATION_M3U, config.animationUrl());
        assertEquals(ReferencePlaylistCatalog.NEWS_M3U, config.newsUrl());
        assertEquals(ReferencePlaylistCatalog.DOCUMENTARY_M3U, config.documentaryUrl());
    }
}
