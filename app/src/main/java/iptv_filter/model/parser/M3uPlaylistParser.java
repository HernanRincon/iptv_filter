package iptv_filter.model.parser;

import iptv_filter.dto.M3uEntryDto;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses M3U / M3U8 playlist content into structured {@link M3uEntryDto} items.
 */
public final class M3uPlaylistParser {

    private static final String EXTINF_PREFIX = "#EXTINF:";
    private static final Pattern ATTRIBUTE_PATTERN = Pattern.compile("([a-zA-Z0-9_-]+)=\"([^\"]*)\"");

    public List<M3uEntryDto> parse(String content) {
        if (content == null || content.isBlank()) {
            return List.of();
        }
        List<M3uEntryDto> entries = new ArrayList<>();
        String pendingExtInf = null;

        for (String rawLine : content.split("\\R")) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith(EXTINF_PREFIX)) {
                pendingExtInf = line;
            } else if (pendingExtInf != null && isHttpStreamUrl(line)) {
                entries.add(buildEntry(pendingExtInf, line));
                pendingExtInf = null;
            } else if (!line.startsWith("#")) {
                pendingExtInf = null;
            }
        }
        return List.copyOf(entries);
    }

    private M3uEntryDto buildEntry(String extInfLine, String streamUrl) {
        int commaIndex = findDisplayTitleCommaIndex(extInfLine);
        String metadataPart = commaIndex >= 0 ? extInfLine.substring(0, commaIndex) : extInfLine;
        String displayName = commaIndex >= 0 ? extInfLine.substring(commaIndex + 1).trim() : "";

        String tvgName = extractAttribute(metadataPart, "tvg-name");
        String tvgId = extractAttribute(metadataPart, "tvg-id");
        String tvgLogo = extractAttribute(metadataPart, "tvg-logo");
        String groupTitle = extractAttribute(metadataPart, "group-title");

        return new M3uEntryDto(displayName, tvgName, tvgId, tvgLogo, groupTitle, streamUrl);
    }

    private int findDisplayTitleCommaIndex(String line) {
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                inQuotes = !inQuotes;
            } else if (ch == ',' && !inQuotes) {
                return i;
            }
        }
        return -1;
    }

    private String extractAttribute(String metadata, String attributeName) {
        Matcher matcher = ATTRIBUTE_PATTERN.matcher(metadata);
        while (matcher.find()) {
            if (attributeName.equalsIgnoreCase(matcher.group(1))) {
                return matcher.group(2).trim();
            }
        }
        return "";
    }

    private boolean isHttpStreamUrl(String line) {
        return line.startsWith("http://") || line.startsWith("https://");
    }
}
