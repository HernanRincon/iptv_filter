package iptv_filter.model.strategy;

import iptv_filter.dto.ChannelRequestDto;
import iptv_filter.dto.M3uEntryDto;
import iptv_filter.model.ChannelMatchingStrategy;
import java.util.List;
import java.util.Optional;

/**
 * Matches channels using case-insensitive exact comparison on display name or tvg-name.
 */
public final class ExactChannelMatchingStrategy implements ChannelMatchingStrategy {

    @Override
    public Optional<M3uEntryDto> findMatch(ChannelRequestDto request, List<M3uEntryDto> candidates) {
        String target = request.channelName().trim();
        for (M3uEntryDto entry : candidates) {
            if (target.equalsIgnoreCase(entry.displayName()) || target.equalsIgnoreCase(entry.tvgName())) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }
}
