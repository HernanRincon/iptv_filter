package iptv_filter.model.fetcher;

import iptv_filter.model.PlaylistFetcher;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * GoF Proxy that caches fetched playlists by source URL/path to avoid duplicate downloads.
 */
public final class CachingPlaylistFetcher implements PlaylistFetcher {

    private final PlaylistFetcher delegate;
    private final Map<String, String> cache = new ConcurrentHashMap<>();

    public CachingPlaylistFetcher(PlaylistFetcher delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }

    @Override
    public String fetch(String source) throws IOException {
        String cached = cache.get(source);
        if (cached != null) {
            return cached;
        }
        String loaded = delegate.fetch(source);
        cache.put(source, loaded);
        return loaded;
    }
}
