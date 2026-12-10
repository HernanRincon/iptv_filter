package iptv_filter.dto;

import java.util.Objects;

/**
 * DTO containing YAML-configured paths and IPTV source URLs.
 */
public record IptvUrlConfigDto(
        String csvResource,
        String outputDirectory,
        String outputFilename,
        String availableChannelsFilename,
        String colombiaUrl,
        String latamUrl,
        String spanishUrl,
        String sportsUrl,
        String generalUrl,
        String entertainmentUrl,
        String moviesUrl,
        String seriesUrl,
        String kidsUrl,
        String animationUrl,
        String newsUrl,
        String documentaryUrl
) {
    public IptvUrlConfigDto {
        Objects.requireNonNull(csvResource);
        Objects.requireNonNull(outputDirectory);
        Objects.requireNonNull(outputFilename);
        Objects.requireNonNull(availableChannelsFilename);
        Objects.requireNonNull(colombiaUrl);
        Objects.requireNonNull(latamUrl);
        Objects.requireNonNull(spanishUrl);
        Objects.requireNonNull(sportsUrl);
        Objects.requireNonNull(generalUrl);
        Objects.requireNonNull(entertainmentUrl);
        Objects.requireNonNull(moviesUrl);
        Objects.requireNonNull(seriesUrl);
        Objects.requireNonNull(kidsUrl);
        Objects.requireNonNull(animationUrl);
        Objects.requireNonNull(newsUrl);
        Objects.requireNonNull(documentaryUrl);
    }
}
