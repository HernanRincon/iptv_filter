package iptv_filter.model;

import java.io.IOException;

/**
 * Abstraction for retrieving raw M3U playlist content from a source location.
 */
public interface PlaylistFetcher {
    String fetch(String source) throws IOException;
}
