package iptv_filter.dto;

import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

/**
 * DTO encapsulating runtime configuration for filtering IPTV channels.
 */
public record FilterConfigDto(
        String csvSource,
        boolean fromClasspath,
        Path outputPath,
        Path availableChannelsOutputPath,
        Optional<String> localM3uOverride
) {
    public FilterConfigDto {
        Objects.requireNonNull(csvSource, "csvSource must not be null");
        Objects.requireNonNull(outputPath, "outputPath must not be null");
        Objects.requireNonNull(availableChannelsOutputPath, "availableChannelsOutputPath must not be null");
        Objects.requireNonNull(localM3uOverride, "localM3uOverride must not be null");
    }

    public FilterConfigDto(
            String csvSource,
            boolean fromClasspath,
            Path outputPath,
            Optional<String> localM3uOverride
    ) {
        this(
                csvSource,
                fromClasspath,
                outputPath,
                defaultSiblingCsvPath(outputPath),
                localM3uOverride
        );
    }

    private static Path defaultSiblingCsvPath(Path outputPath) {
        Path parent = outputPath.getParent();
        return parent != null
                ? parent.resolve("canales_disponibles_iptv.csv")
                : Path.of("canales_disponibles_iptv.csv");
    }
}
