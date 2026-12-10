package iptv_filter.model.fetcher;

import iptv_filter.dto.ChannelRequestDto;
import iptv_filter.dto.IptvUrlConfigDto;
import iptv_filter.model.PlaylistSourceResolver;
import iptv_filter.model.config.YamlIptvConfigLoader;
import java.text.Normalizer;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Resolves M3U source URLs configured in {@code application.yml}.
 *
 * <p>Channels in the {@code Deportes} category use exclusively the configured sports URL,
 * while other channels prioritize CSV/regional/Spanish sources followed by matching category URLs.
 */
public final class ReferencePlaylistSourceResolver implements PlaylistSourceResolver {

    private static final Pattern DIACRITICS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

    private final IptvUrlConfigDto urlConfig;
    private final Optional<String> sourceOverride;

    public ReferencePlaylistSourceResolver() {
        this(new YamlIptvConfigLoader().loadDefault(), Optional.empty());
    }

    public ReferencePlaylistSourceResolver(IptvUrlConfigDto urlConfig, Optional<String> sourceOverride) {
        this.urlConfig = Objects.requireNonNull(urlConfig, "urlConfig must not be null");
        this.sourceOverride = Objects.requireNonNull(sourceOverride, "sourceOverride must not be null");
    }

    @Override
    public List<String> resolveSources(ChannelRequestDto request) {
        if (sourceOverride.isPresent()) {
            return List.of(sourceOverride.get());
        }

        String normalizedCategory = normalize(request.category());
        if (isSportsOnlyCategory(normalizedCategory)) {
            return List.of(urlConfig.sportsUrl());
        }

        Set<String> sources = new LinkedHashSet<>();
        addIfNotBlank(sources, request.sourcePlaylistUrl());
        addRegionalAndLanguageSources(sources, request.countryRegion());
        addCategorySources(sources, normalizedCategory);
        return List.copyOf(sources);
    }

    private boolean isSportsOnlyCategory(String normalizedCategory) {
        return "deportes".equals(normalizedCategory) || "sports".equals(normalizedCategory);
    }

    private void addRegionalAndLanguageSources(Set<String> sources, String countryRegion) {
        String normalizedRegion = normalize(countryRegion);
        if (normalizedRegion.contains("colombia")) {
            addIfNotBlank(sources, urlConfig.colombiaUrl());
        }
        addIfNotBlank(sources, urlConfig.latamUrl());
        addIfNotBlank(sources, urlConfig.spanishUrl());
    }

    private void addCategorySources(Set<String> sources, String normalizedCategory) {
        if (normalizedCategory.contains("deport")) {
            addIfNotBlank(sources, urlConfig.sportsUrl());
        }
        if (normalizedCategory.contains("general")
                || normalizedCategory.contains("regional")
                || normalizedCategory.contains("variedad")) {
            addIfNotBlank(sources, urlConfig.generalUrl());
        }
        if (normalizedCategory.contains("entretenimiento")
                || normalizedCategory.contains("comedia")
                || normalizedCategory.contains("estilo")) {
            addIfNotBlank(sources, urlConfig.entertainmentUrl());
        }
        if (normalizedCategory.contains("cine") || normalizedCategory.contains("pelicul")) {
            addIfNotBlank(sources, urlConfig.moviesUrl());
        }
        if (normalizedCategory.contains("series")) {
            addIfNotBlank(sources, urlConfig.seriesUrl());
        }
        if (normalizedCategory.contains("infantil")
                || normalizedCategory.contains("preescolar")
                || normalizedCategory.contains("juvenil")) {
            addIfNotBlank(sources, urlConfig.kidsUrl());
            addIfNotBlank(sources, urlConfig.animationUrl());
        }
        if (normalizedCategory.contains("animacion")) {
            addIfNotBlank(sources, urlConfig.animationUrl());
            addIfNotBlank(sources, urlConfig.kidsUrl());
        }
        if (normalizedCategory.contains("noticia")) {
            addIfNotBlank(sources, urlConfig.newsUrl());
        }
        if (normalizedCategory.contains("documental")
                || normalizedCategory.contains("cultura")
                || normalizedCategory.contains("naturaleza")) {
            addIfNotBlank(sources, urlConfig.documentaryUrl());
        }
    }

    private void addIfNotBlank(Set<String> sources, String value) {
        if (value != null && !value.isBlank()) {
            sources.add(value.trim());
        }
    }

    private String normalize(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        return DIACRITICS.matcher(decomposed).replaceAll("").toLowerCase(Locale.ROOT).trim();
    }
}
