package iptv_filter.dto;

import java.util.Objects;

/**
 * DTO representing a desired channel row read from the input CSV file.
 */
public record ChannelRequestDto(
        String channelName,
        String countryRegion,
        String category,
        String sourcePlaylistUrl,
        String notes
) {
    public ChannelRequestDto {
        Objects.requireNonNull(channelName, "channelName must not be null");
        channelName = channelName.trim();
        if (channelName.isEmpty()) {
            throw new IllegalArgumentException("channelName must not be blank");
        }
        countryRegion = normalizeNullable(countryRegion);
        category = normalizeNullable(category);
        sourcePlaylistUrl = normalizeNullable(sourcePlaylistUrl);
        notes = normalizeNullable(notes);
    }

    private static String normalizeNullable(String value) {
        return value == null ? "" : value.trim();
    }
}
