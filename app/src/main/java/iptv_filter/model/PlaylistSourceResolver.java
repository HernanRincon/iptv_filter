package iptv_filter.model;

import iptv_filter.dto.ChannelRequestDto;
import java.util.List;

/**
 * Resolves the ordered list of M3U playlist source URLs to search for a requested channel.
 */
@FunctionalInterface
public interface PlaylistSourceResolver {
    List<String> resolveSources(ChannelRequestDto request);
}
