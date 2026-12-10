package iptv_filter.model.fetcher;

import iptv_filter.model.PlaylistFetcher;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Fetches M3U playlists from the local filesystem (path or file:// URI).
 */
public final class FilePlaylistFetcher implements PlaylistFetcher {

    @Override
    public String fetch(String source) throws IOException {
        Path path = source.startsWith("file://")
                ? Path.of(URI.create(source))
                : Path.of(source);
        return Files.readString(path, StandardCharsets.UTF_8);
    }
}
