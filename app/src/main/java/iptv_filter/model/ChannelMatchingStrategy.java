package iptv_filter.model;

import iptv_filter.dto.ChannelRequestDto;
import iptv_filter.dto.M3uEntryDto;
import java.util.List;
import java.util.Optional;

/**
 * GoF Strategy interface for matching a requested channel against parsed M3U entries.
 */
public interface ChannelMatchingStrategy {
    Optional<M3uEntryDto> findMatch(ChannelRequestDto request, List<M3uEntryDto> candidates);
}
