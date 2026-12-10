package iptv_filter.model.config;

import iptv_filter.dto.IptvUrlConfigDto;
import iptv_filter.model.fetcher.ReferencePlaylistCatalog;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Loads IPTV configuration from {@code application.yml} in classpath resources.
 */
public final class YamlIptvConfigLoader {

    public static final String DEFAULT_YAML_RESOURCE = "/application.yml";

    private final SimpleYamlConfigParser parser = new SimpleYamlConfigParser();

    public IptvUrlConfigDto loadDefault() {
        return loadFromClasspath(DEFAULT_YAML_RESOURCE);
    }

    public IptvUrlConfigDto loadFromClasspath(String resourceName) {
        String normalized = resourceName.startsWith("/") ? resourceName : "/" + resourceName;
        try (InputStream stream = YamlIptvConfigLoader.class.getResourceAsStream(normalized)) {
            if (stream == null) {
                return fromMap(Map.of());
            }
            String content = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            return fromMap(parser.parse(content));
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo leer la configuración YAML: " + normalized, ex);
        }
    }

    private IptvUrlConfigDto fromMap(Map<String, String> values) {
        return new IptvUrlConfigDto(
                values.getOrDefault("iptv.csv.resource", "canales_iptv_colombia_latam_deportes-v2.csv"),
                values.getOrDefault("iptv.output.directory", "src/main/resources/output_file"),
                values.getOrDefault("iptv.output.filename", "canales_filtrados.m3u"),
                values.getOrDefault("iptv.output.available-channels-filename", "canales_disponibles_iptv.csv"),
                values.getOrDefault("iptv.urls.regions.colombia", ReferencePlaylistCatalog.COLOMBIA_M3U),
                values.getOrDefault("iptv.urls.regions.latam", ReferencePlaylistCatalog.LATAM_M3U),
                values.getOrDefault("iptv.urls.languages.spanish", ReferencePlaylistCatalog.SPANISH_M3U),
                values.getOrDefault("iptv.urls.categories.sports", ReferencePlaylistCatalog.SPORTS_M3U),
                values.getOrDefault("iptv.urls.categories.general", ReferencePlaylistCatalog.GENERAL_M3U),
                values.getOrDefault("iptv.urls.categories.entertainment", ReferencePlaylistCatalog.ENTERTAINMENT_M3U),
                values.getOrDefault("iptv.urls.categories.movies", ReferencePlaylistCatalog.MOVIES_M3U),
                values.getOrDefault("iptv.urls.categories.series", ReferencePlaylistCatalog.SERIES_M3U),
                values.getOrDefault("iptv.urls.categories.kids", ReferencePlaylistCatalog.KIDS_M3U),
                values.getOrDefault("iptv.urls.categories.animation", ReferencePlaylistCatalog.ANIMATION_M3U),
                values.getOrDefault("iptv.urls.categories.news", ReferencePlaylistCatalog.NEWS_M3U),
                values.getOrDefault("iptv.urls.categories.documentary", ReferencePlaylistCatalog.DOCUMENTARY_M3U)
        );
    }
}
