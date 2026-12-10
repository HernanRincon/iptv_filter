package iptv_filter.model.strategy;

import iptv_filter.dto.ChannelRequestDto;
import iptv_filter.dto.M3uEntryDto;
import iptv_filter.model.ChannelMatchingStrategy;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Chains multiple {@link ChannelMatchingStrategy} instances in priority order.
 */
public final class CompositeChannelMatchingStrategy implements ChannelMatchingStrategy {

    private final List<ChannelMatchingStrategy> strategies;

    public CompositeChannelMatchingStrategy(List<ChannelMatchingStrategy> strategies) {
        this.strategies = List.copyOf(Objects.requireNonNull(strategies, "strategies must not be null"));
    }

    public static CompositeChannelMatchingStrategy defaultStrategy() {
        return new CompositeChannelMatchingStrategy(List.of(
                new ExactChannelMatchingStrategy(),
                new NormalizedChannelMatchingStrategy()
        ));
    }

    @Override
    public Optional<M3uEntryDto> findMatch(ChannelRequestDto request, List<M3uEntryDto> candidates) {
        for (ChannelMatchingStrategy strategy : strategies) {
            Optional<M3uEntryDto> match = strategy.findMatch(request, candidates);
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }
}
