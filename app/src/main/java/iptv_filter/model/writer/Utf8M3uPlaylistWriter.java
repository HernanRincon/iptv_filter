package iptv_filter.model.writer;

import iptv_filter.dto.FilteredChannelDto;
import iptv_filter.model.PlaylistWriter;
import iptv_filter.model.builder.M3uPlaylistBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Writes filtered IPTV channels into a UTF-8 plain-text .m3u / .m3u8 file.
 */
public final class Utf8M3uPlaylistWriter implements PlaylistWriter {

    @Override
    public void write(Path outputPath, List<FilteredChannelDto> channels) throws IOException {
        Objects.requireNonNull(outputPath, "outputPath must not be null");
        Objects.requireNonNull(channels, "channels must not be null");

        Path parent = outputPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        String content = new M3uPlaylistBuilder()
                .addChannels(channels)
                .build();

        Files.writeString(outputPath, content, StandardCharsets.UTF_8);
    }
}
