package iptv_filter.model.builder;

import iptv_filter.dto.FilteredChannelDto;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * GoF Builder that formats filtered IPTV channels into valid UTF-8 M3U playlist text.
 */
public final class M3uPlaylistBuilder {

    private static final String HEADER = "#EXTM3U";
    private final List<FilteredChannelDto> channels = new ArrayList<>();

    public M3uPlaylistBuilder addChannel(FilteredChannelDto channel) {
        channels.add(Objects.requireNonNull(channel, "channel must not be null"));
        return this;
    }

    public M3uPlaylistBuilder addChannels(List<FilteredChannelDto> items) {
        Objects.requireNonNull(items, "items must not be null").forEach(this::addChannel);
        return this;
    }

    public String build() {
        StringBuilder sb = new StringBuilder(HEADER).append('\n');
        for (FilteredChannelDto channel : channels) {
            sb.append(formatExtInf(channel)).append('\n');
            sb.append(channel.streamUrl()).append('\n');
        }
        return sb.toString();
    }

    private String formatExtInf(FilteredChannelDto channel) {
        String tvgName = sanitizeAttribute(channel.tvgName());
        String groupTitle = sanitizeAttribute(channel.groupTitle());
        String displayName = sanitizeDisplayName(channel.channelName());
        return String.format(
                "#EXTINF:-1 tvg-name=\"%s\" group-title=\"%s\",%s",
                tvgName,
                groupTitle,
                displayName
        );
    }

    private String sanitizeAttribute(String value) {
        return value.replace("\"", "'").replace("\r", " ").replace("\n", " ").trim();
    }

    private String sanitizeDisplayName(String value) {
        return value.replace("\r", " ").replace("\n", " ").trim();
    }
}
